import type { CombinedPlan } from "@/domain/plan/types";
import type { DietPlan } from "@/domain/diet/types";
import type { InBodyMetrics, InBodyReport } from "@/domain/inbody/types";
import type { LifestyleProfile, PrakritiResult, Question, QuestionGroup } from "@/domain/prakriti/types";
import type { WorkoutPlan } from "@/domain/workout/types";
import { api, clearToken, getToken, setToken } from "./api";

export type PlanState =
  | "registered"
  | "assessing"
  | "prakriti_confirmed"
  | "diet_ready"
  | "inbody_parsed"
  | "plan_active";

export type OjasRecord = {
  name: string;
  questionnaireVersion: string;
  answers: Record<string, string>;
  prakriti: PrakritiResult | null;
  lifestyle: LifestyleProfile | null;
  diet: DietPlan | null;
  inbody: InBodyReport | null;
  workout: WorkoutPlan | null;
  combined: CombinedPlan | null;
  state?: PlanState;
};

export type QuestionnairePayload = {
  version: string;
  groups: { id: QuestionGroup; title: string; sanskrit: string; blurb: string }[];
  questions: Question[];
};

export const emptyRecord = (): OjasRecord => ({
  name: "",
  questionnaireVersion: "",
  answers: {},
  prakriti: null,
  lifestyle: null,
  diet: null,
  inbody: null,
  workout: null,
  combined: null,
  state: "registered",
});

export function deriveState(record: OjasRecord): PlanState {
  if (record.state) return record.state;
  if (record.combined && record.workout && record.diet) return "plan_active";
  if (record.inbody?.status === "parsed" && record.workout) return "inbody_parsed";
  if (record.diet && record.prakriti) return "diet_ready";
  if (record.prakriti) return "prakriti_confirmed";
  if (Object.keys(record.answers).length) return "assessing";
  return "registered";
}

const EMPTY = emptyRecord();
let snapshot = EMPTY;
let bootstrapped = false;
const listeners = new Set<() => void>();

function emit() {
  listeners.forEach((listener) => listener());
}

function persist(next: OjasRecord) {
  snapshot = next;
  emit();
}

export function subscribe(listener: () => void) {
  listeners.add(listener);
  return () => listeners.delete(listener);
}

export function getRecord() {
  return snapshot;
}

export function getBootstrapped() {
  return bootstrapped;
}

export function getClientRecord() {
  return snapshot;
}

export function getServerRecord() {
  return EMPTY;
}

async function asSession<T extends { token: string; me: OjasRecord }>(path: string): Promise<OjasRecord> {
  const body = await api<T>(path, { method: "POST", body: JSON.stringify({}) });
  setToken(body.token);
  persist(body.me);
  return body.me;
}

export async function ensureSession(): Promise<OjasRecord> {
  if (typeof window === "undefined") return snapshot;
  try {
    if (!getToken()) {
      await asSession("/api/auth/session");
    } else {
      try {
        const me = await api<OjasRecord>("/api/me");
        persist(me);
      } catch {
        clearToken();
        await asSession("/api/auth/session");
      }
    }
  } finally {
    bootstrapped = true;
    emit();
  }
  return snapshot;
}

export async function fetchQuestionnaire(): Promise<QuestionnairePayload> {
  return api<QuestionnairePayload>("/api/questionnaire");
}

export async function setName(name: string) {
  persist({ ...snapshot, name });
  const me = await api<OjasRecord>("/api/me", { method: "PUT", body: JSON.stringify({ name }) });
  persist(me);
}

export async function setAnswer(id: string, value: string) {
  persist({
    ...snapshot,
    answers: { ...snapshot.answers, [id]: value },
    prakriti: null,
    lifestyle: null,
    diet: null,
    workout: null,
    combined: null,
    state: "assessing",
  });
  const me = await api<OjasRecord>("/api/assessments/current", {
    method: "PUT",
    body: JSON.stringify({ answers: { [id]: value } }),
  });
  persist(me);
}

export async function submitAssessment(): Promise<string | null> {
  try {
    const me = await api<OjasRecord>("/api/assessments/current/submit", { method: "POST" });
    persist(me);
    return null;
  } catch (error) {
    return error instanceof Error ? error.message : "Could not confirm prakriti.";
  }
}

export async function parseInBody(rawText: string, sourceName: string): Promise<InBodyReport> {
  return api<InBodyReport>("/api/inbody/parse", {
    method: "POST",
    body: JSON.stringify({ rawText, sourceName }),
  });
}

export async function saveInBody(metrics: InBodyMetrics, sourceName: string): Promise<string | null> {
  try {
    const me = await api<OjasRecord>("/api/inbody", {
      method: "POST",
      body: JSON.stringify({ sourceName, metrics }),
    });
    persist(me);
    return null;
  } catch (error) {
    return error instanceof Error ? error.message : "Could not save InBody.";
  }
}

export async function resetAll() {
  clearToken();
  persist(emptyRecord());
  await ensureSession();
}

export async function loadDemo() {
  return asSession("/api/auth/demo");
}

export async function sampleInBodyText(): Promise<string> {
  const body = await api<{ text: string }>("/api/inbody/sample");
  return body.text;
}

export { bootstrapped };
