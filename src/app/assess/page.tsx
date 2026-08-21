"use client";

import { useRouter } from "next/navigation";
import { useEffect, useMemo, useState } from "react";
import { AppShell } from "@/components/AppShell";
import type { Question, QuestionGroup } from "@/domain/prakriti/types";
import { fetchQuestionnaire, setAnswer, submitAssessment, type QuestionnairePayload } from "@/lib/store";
import { useOjas } from "@/lib/useOjas";

const ORDER: QuestionGroup[] = ["darshana", "kriya", "prashna", "lifestyle", "constraints"];

export default function AssessPage() {
  const router = useRouter();
  const { record } = useOjas();
  const [catalog, setCatalog] = useState<QuestionnairePayload | null>(null);
  const [step, setStep] = useState(0);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    void fetchQuestionnaire().then(setCatalog).catch((err: Error) => setError(err.message));
  }, []);

  const group = ORDER[step];
  const meta = catalog?.groups.find((item) => item.id === group);
  const questions = useMemo(
    () => (catalog?.questions.filter((q) => q.group === group) ?? []) as Question[],
    [catalog, group],
  );

  const groupComplete = questions.every((q) =>
    q.kind === "text" && q.optional ? true : Boolean(record.answers[q.id]?.trim()),
  );

  if (!catalog || !meta) {
    return (
      <AppShell title="Parīkṣā" lede="Loading the Aṣṭāṅga Hṛdaya questionnaire from the API.">
        <p className="text-sm text-muted">{error ?? "Loading…"}</p>
      </AppShell>
    );
  }

  return (
    <AppShell title={meta.title} lede={meta.blurb}>
      <p className="mb-2 font-serif text-lg text-primary">{meta.sanskrit}</p>
      <p className="mb-6 text-sm text-muted">
        Step {step + 1} of {ORDER.length}
        {step === 0
          ? " — Answer lifelong tendency (prakṛti), not this week’s imbalance (vikṛti)."
          : "."}
      </p>

      <div className="space-y-8">
        {questions.map((question) => (
          <fieldset key={question.id} className="space-y-3">
            <legend className="text-base font-medium">{question.prompt}</legend>
            {question.hint ? (
              <p className="text-xs tracking-wide text-muted">{question.hint}</p>
            ) : null}
            {question.kind === "text" ? (
              <input
                className="w-full max-w-lg rounded-md border border-line bg-card px-3 py-2"
                value={record.answers[question.id] ?? ""}
                placeholder={question.placeholder}
                onChange={(e) => void setAnswer(question.id, e.target.value)}
              />
            ) : (
              <div className="grid gap-2">
                {question.options.map((option) => {
                  const selected = record.answers[question.id] === option.id;
                  return (
                    <label
                      key={option.id}
                      className={`flex cursor-pointer items-start gap-3 rounded-xl border px-4 py-3 ${
                        selected ? "border-primary bg-sage/20" : "border-line bg-card hover:border-sage"
                      }`}
                    >
                      <input
                        type="radio"
                        className="mt-1"
                        name={question.id}
                        checked={selected}
                        onChange={() => void setAnswer(question.id, option.id)}
                      />
                      <span className="text-sm leading-6">{option.label}</span>
                    </label>
                  );
                })}
              </div>
            )}
          </fieldset>
        ))}
      </div>

      {error ? <p className="mt-6 text-sm text-accent">{error}</p> : null}

      <div className="mt-10 flex gap-3">
        {step > 0 ? (
          <button
            type="button"
            className="rounded-full border border-line px-5 py-2.5 text-sm"
            onClick={() => {
              setError(null);
              setStep((s) => s - 1);
            }}
          >
            Back
          </button>
        ) : null}
        {step < ORDER.length - 1 ? (
          <button
            type="button"
            disabled={!groupComplete}
            className="rounded-full bg-primary px-5 py-2.5 text-sm text-card disabled:opacity-40"
            onClick={() => setStep((s) => s + 1)}
          >
            Continue
          </button>
        ) : (
          <button
            type="button"
            className="rounded-full bg-primary px-5 py-2.5 text-sm text-card"
            onClick={() => {
              void submitAssessment().then((message) => {
                if (message) {
                  setError(message);
                  return;
                }
                router.push("/prakriti");
              });
            }}
          >
            Confirm prakriti
          </button>
        )}
      </div>
    </AppShell>
  );
}
