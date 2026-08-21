# Ojas system design

Web-first modular monolith. Confirm **deha prakriti** and lifestyle, then generate a diet chart. Parse an **InBody** report, then generate a workout chart. Compose both into one daily plan.

This document is the source of truth for implementation. A visual companion lives in the Cursor canvas `ojas-system-design`.

## Goals

- Determine present deha prakriti (Vata, Pitta, Kapha, or dual) from a questionnaire, not from a client self-label.
- Generate a diet chart only after prakriti and lifestyle are confirmed.
- Generate a workout chart only after an InBody report is parsed.
- Combine both into a plan the client can follow day to day.

## Non-goals (v1)

- Native mobile apps
- Wearable live-sync
- Practitioner marketplace
- Diagnosing disease or replacing a clinician
- Microservices

## Client journey

```text
Register
  → Questionnaire (prakriti + lifestyle)
  → Prakriti confirmed (Vata / Pitta / Kapha / dual)
  → Diet chart
  → Upload InBody
  → Workout chart
  → Combined plan
  → Reassess (new questionnaire or new InBody)
```

### States

| State | Client can |
| --- | --- |
| `registered` | Start the questionnaire |
| `assessing` | Answer and save a draft |
| `prakriti_confirmed` | View constitution; diet generation runs |
| `diet_ready` | View diet chart; upload InBody |
| `inbody_parsed` | Workout generation runs |
| `plan_active` | View combined daily plan |
| `reassess` | Replace assessment or InBody; prior plans archived |

**Gates:** no diet until `prakriti_confirmed`. No workout until `inbody_parsed` with acceptable confidence. Combined plan only when both charts exist.

## Architecture

One Next.js app owns UI and API. Domain logic lives in pure TypeScript modules so scoring and generation can be tested without HTTP.

```text
Web client
    → API / BFF
        → Assessment   → Prakriti engine → Diet engine ─┐
        → File ingest  → InBody parser  → Workout engine ┼→ Plan composer
        → Plans        ─────────────────────────────────┘
    → Postgres (records, answers, plans, audit)
    → Object storage (InBody originals)
    → LLM (phrasing only)
```

Auth sits on every route except starting a magic link. It is omitted from the diagram for clarity.

### Stack

| Layer | Choice | Why |
| --- | --- | --- |
| Client + API | Next.js App Router, TypeScript | Form-heavy web flow, upload, and API in one deployable |
| Domain | `src/domain/*` pure modules | Deterministic engines, unit-testable |
| Database | Postgres | Relational client → assessment → plans; JSONB for answers |
| Files | S3-compatible private bucket | InBody PDFs off the database; signed URLs |
| Auth | Email magic link | Account required before health data is stored |
| Jobs | pg-boss (Postgres-backed queue) | Parse and generation are async; no Redis at v1 |

### LLM boundary

Prakriti is **never** assigned by an LLM.

Diet and workout **structure** (meal slots, food groups, session types, rest days) is produced by engines from prakriti, lifestyle, and InBody metrics.

The LLM may only turn that structure into readable meals, cues, and coaching copy. InBody originals are not sent to the LLM — only the typed metrics object.

## Domain engines

### Prakriti engine

Each questionnaire item maps to Vata, Pitta, and Kapha weights. Sums are normalized to 100. Dominant prakriti is the highest score. Dual prakriti is assigned when the runner-up is within 10 points of the leader.

Question text and weights live in a **versioned questionnaire**. Every assessment stores `questionnaire_version` so old answers remain scorable.

Groups:

- Body — frame, skin, hair, appetite, digestion, sleep, climate
- Mind — temperament, stress response, focus
- Lifestyle — wake/sleep, meal timing, work, activity, cooking
- Constraints — allergies, diet type, cuisine, injuries

Present prakriti here means the constitution as it shows *now* (closer to vikriti in classical terms). We keep the product language “deha prakriti at present” and store scores, not only a label.

### Diet engine

**Inputs:** prakriti result, lifestyle profile, constraints.
**Output:** repeating daily/weekly chart — meal times, items, favor/avoid, hydration.
**Blocked until:** `prakriti_confirmed`.

| Prakriti | Diet emphasis |
| --- | --- |
| Vata | Warm, regular, grounding; stable meal times |
| Pitta | Cooling, moderate spice; meals not skipped |
| Kapha | Light, stimulating; smaller evening meals |

Dual prakriti mixes the two emphases, with the dominant type winning conflicts.

### InBody parser

Accept **PDF** first, then image and CSV. Pipeline:

1. Store original in private object storage
2. Extract text (PDF text layer, OCR if needed)
3. Map known labels to `InBodyMetrics`
4. Attach `confidence` (0–1)

Below threshold: do not generate a workout; mark the report `needs_review`.

Metrics used: weight, BMI, PBF, BFM, SMM, segmental lean, TBW, visceral fat, BMR, InBody score.

### Workout engine

**Inputs:** `InBodyMetrics` + prakriti result.
**Output:** weekly split, session length, rest days, modality.
**Blocked until:** `inbody_parsed`.

| Prakriti | Training bias |
| --- | --- |
| Vata | Gentle, consistent; mobility + light strength |
| Pitta | Moderate intensity; strength + tempo; avoid overheating |
| Kapha | Vigorous, frequent; conditioning + strength |

InBody shifts the *volume and goal* (fat loss vs muscle gain vs recomp). Prakriti shifts the *style and recovery*.

### Plan composer

Merges diet meal times with workout sessions into one calendar. Flags conflicts (example: fasted high-intensity work for a Vata-dominant client). Regenerates when either source plan changes.

## Data model

Health fields do not live on `User`.

| Entity | Role |
| --- | --- |
| `User` | Identity only (`id`, `email`, `locale`) |
| `Questionnaire` | Versioned items and weights |
| `Assessment` | Draft or submitted answers; submitted rows are immutable |
| `PrakritiResult` | `vata`, `pitta`, `kapha`, `dominant`, `dual` |
| `LifestyleProfile` | Schedule, diet type, constraints extracted from the assessment |
| `InBodyReport` | `file_id`, `metrics`, `confidence`, `status` |
| `DietPlan` | Days, meals, favor, avoid |
| `WorkoutPlan` | Week, sessions, rest days |
| `CombinedPlan` | Calendar entries, conflict flags |
| `AuditEvent` | Who read or changed PHI-like data |

One **active** assessment and one **active** InBody report per user. Reassessment archives the previous plans rather than mutating them.

## API (v1)

All routes except `POST /auth/magic-link` require a session.

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/auth/magic-link` | Start session |
| `GET` | `/me` | User + plan state |
| `GET` | `/questionnaire` | Active questionnaire version |
| `PUT` | `/assessments/current` | Save draft answers |
| `POST` | `/assessments/current/submit` | Score prakriti, lock assessment |
| `GET` | `/prakriti` | Confirmed scores |
| `GET` | `/plans/diet` | Diet chart (`404` until ready) |
| `POST` | `/inbody` | Upload file, enqueue parse |
| `GET` | `/inbody/current` | Parse status + metrics |
| `GET` | `/plans/workout` | Workout chart (`404` until ready) |
| `GET` | `/plans/combined` | Daily schedule (`404` until both exist) |

Generation is async: submit and upload return quickly; the client polls `/me` (or the specific plan route) until status advances.

## Privacy

Questionnaire answers, InBody files, and plans are treated as sensitive.

- Authenticated access only after account creation
- Private bucket; short-lived signed URLs; no public InBody objects
- Original reports never sent to the LLM
- Encryption at rest (database and bucket)
- Audit log for reads and writes of assessment, InBody, and plans

## Repo layout (target)

```text
src/
  app/                 # Next.js routes (UI + API)
  domain/
    prakriti/          # scoring
    diet/              # diet structure
    inbody/            # parse + metrics types
    workout/           # workout structure
    plan/              # composer
  db/                  # schema, queries
  jobs/                # parse + generate workers
```

## Implementation order

0. Auth, questionnaire UI, prakriti engine, result screen
1. Diet engine + diet chart view
2. InBody upload, parser, workout engine + chart view
3. Plan composer, combined calendar, regeneration

## Open questions

- Practitioner review in the loop vs fully automated charts
- Region and cuisine packs for meal planning
- Whether a practitioner dashboard is in v1
- Which InBody print layouts to support first (270 / 570 / 770 differ)
