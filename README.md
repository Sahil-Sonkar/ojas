# Ojas

Personalized diet and workout plans from **deha prakriti** and **InBody** body composition.

Ojas starts from your present constitution — Vata, Pitta, or Kapha — and how you actually live. After a questionnaire confirms prakriti and lifestyle, it formulates a custom diet chart. You then add InBody metrics so a workout chart can be built from body composition. The two together are one plan.

## Run the MVP

Two processes: Spring Boot API on port 8080, Next.js UI on port 3000.

```bash
# terminal 1 — Java API
mvn -f server/pom.xml spring-boot:run

# terminal 2 — web UI
npm install
npm run dev
```

Open [http://localhost:3000](http://localhost:3000). Start the questionnaire, or click **View a sample plan**.

Scoring, diet, InBody parse, workout, and the combined plan run in **Spring Boot**. The UI only collects answers and displays charts. State is stored per session in H2 (`server/data/ojas`).

## How it works

1. Questionnaire confirms present prakriti (Vata, Pitta, Kapha, or dual) and lifestyle.
2. Diet chart is generated only after that confirmation.
3. InBody metrics (paste, `.txt`/`.csv`, or manual) unlock the workout chart.
4. The plan composer merges both into a week, with conflict flags.

## What deha prakriti means here

| Prakriti | Role in the plan |
| --- | --- |
| **Vata** | Warm, regular meals; gentle consistent training |
| **Pitta** | Cooling, punctual meals; moderate intensity, avoid overheating |
| **Kapha** | Light, spiced meals; morning, frequent training |

## MVP vs later

Shipped: Spring Boot APIs, H2 persistence, session token, gated web flow.

Not in this MVP: magic-link email, Postgres, object storage, PDF OCR, LLM phrasing.

Architecture: [docs/system-design.md](docs/system-design.md).

## License

[MIT](LICENSE)
