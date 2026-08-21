"use client";

import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { AppShell } from "@/components/AppShell";
import { Gate } from "@/components/Gate";
import type { InBodyMetrics } from "@/domain/inbody/types";
import { parseInBody, sampleInBodyText, saveInBody } from "@/lib/store";
import { useOjas } from "@/lib/useOjas";

const emptyMetrics: InBodyMetrics = {
  weightKg: 0,
  heightCm: undefined,
  bmi: undefined,
  pbf: 0,
  smmKg: 0,
  bfmKg: undefined,
  tbwKg: undefined,
  visceralFat: undefined,
  bmrKcal: undefined,
  inbodyScore: undefined,
};

function bmiOf(weightKg?: number, heightCm?: number) {
  if (!weightKg || !heightCm) return undefined;
  const meters = heightCm / 100;
  return Math.round((weightKg / (meters * meters)) * 10) / 10;
}

export default function InBodyPage() {
  const router = useRouter();
  const { record } = useOjas();
  const [metrics, setMetrics] = useState<InBodyMetrics>(record.inbody?.metrics ?? emptyMetrics);
  const [paste, setPaste] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [sourceName, setSourceName] = useState(record.inbody?.sourceName ?? "manual");

  useEffect(() => {
    if (record.inbody?.metrics) {
      setMetrics(record.inbody.metrics);
      setSourceName(record.inbody.sourceName);
    }
  }, [record.inbody]);

  async function applyText(text: string, name: string) {
    const parsed = await parseInBody(text, name);
    setSourceName(name);
    setMetrics({ ...emptyMetrics, ...parsed.metrics });
    setError(
      parsed.status === "parsed"
        ? null
        : "Some fields were missing. Check weight, PBF, and skeletal muscle mass.",
    );
  }

  function update<K extends keyof InBodyMetrics>(key: K, value: number | undefined) {
    setMetrics((current) => {
      const next = { ...current, [key]: value };
      next.bmi = bmiOf(next.weightKg, next.heightCm);
      return next;
    });
  }

  return (
    <AppShell
      title="InBody"
      lede="Paste report text, upload a .txt/.csv export, or enter the numbers. Parsing and workout generation run on the Java API."
    >
      <Gate allow={["diet_ready", "inbody_parsed", "plan_active"]} redirectTo="/diet">
        <div className="grid gap-10 lg:grid-cols-2">
          <section className="space-y-4">
            <textarea
              className="h-40 w-full rounded-xl border border-line bg-card p-3 text-sm"
              placeholder="Paste InBody text here…"
              value={paste}
              onChange={(e) => setPaste(e.target.value)}
            />
            <div className="flex flex-wrap gap-3">
              <button
                type="button"
                className="rounded-full border border-line px-4 py-2 text-sm"
                onClick={() => void applyText(paste, "pasted-report")}
              >
                Parse pasted text
              </button>
              <button
                type="button"
                className="rounded-full border border-line px-4 py-2 text-sm"
                onClick={() => {
                  void sampleInBodyText().then((text) => {
                    setPaste(text);
                    return applyText(text, "sample-inbody.txt");
                  });
                }}
              >
                Load sample report
              </button>
              <label className="rounded-full border border-line px-4 py-2 text-sm">
                Upload .txt / .csv
                <input
                  type="file"
                  accept=".txt,.csv,.text"
                  className="hidden"
                  onChange={async (event) => {
                    const file = event.target.files?.[0];
                    if (!file) return;
                    const text = await file.text();
                    setPaste(text);
                    await applyText(text, file.name);
                  }}
                />
              </label>
            </div>
            <p className="text-xs text-muted">
              PDF printouts vary by machine. For this MVP, export or copy the numbers. Source: {sourceName}.
            </p>
          </section>

          <form
            className="grid grid-cols-2 gap-4"
            onSubmit={(e) => {
              e.preventDefault();
              void saveInBody(metrics, sourceName).then((message) => {
                if (message) {
                  setError(message);
                  return;
                }
                router.push("/workout");
              });
            }}
          >
            <Field label="Weight (kg)" value={metrics.weightKg} onChange={(n) => update("weightKg", n)} required />
            <Field label="Height (cm)" value={metrics.heightCm} onChange={(n) => update("heightCm", n)} />
            <Field label="PBF %" value={metrics.pbf} onChange={(n) => update("pbf", n)} required />
            <Field label="SMM (kg)" value={metrics.smmKg} onChange={(n) => update("smmKg", n)} required />
            <Field label="BMI" value={metrics.bmi} onChange={(n) => update("bmi", n)} />
            <Field label="Body fat mass (kg)" value={metrics.bfmKg} onChange={(n) => update("bfmKg", n)} />
            <Field label="TBW (kg)" value={metrics.tbwKg} onChange={(n) => update("tbwKg", n)} />
            <Field label="Visceral fat" value={metrics.visceralFat} onChange={(n) => update("visceralFat", n)} />
            <Field label="BMR (kcal)" value={metrics.bmrKcal} onChange={(n) => update("bmrKcal", n)} />
            <Field label="InBody score" value={metrics.inbodyScore} onChange={(n) => update("inbodyScore", n)} />
            {error ? <p className="col-span-2 text-sm text-accent">{error}</p> : null}
            <button
              type="submit"
              className="col-span-2 rounded-full bg-accent px-5 py-2.5 text-sm text-card"
            >
              Build workout chart
            </button>
          </form>
        </div>
      </Gate>
    </AppShell>
  );
}

function Field({
  label,
  value,
  onChange,
  required,
}: {
  label: string;
  value: number | undefined;
  onChange: (value: number | undefined) => void;
  required?: boolean;
}) {
  return (
    <label className="text-sm">
      {label}
      {required ? <span className="text-accent"> *</span> : null}
      <input
        type="number"
        step="any"
        required={required}
        className="mt-1 w-full rounded-md border border-line bg-card px-3 py-2"
        value={value ? value : ""}
        onChange={(e) => onChange(e.target.value === "" ? undefined : Number(e.target.value))}
      />
    </label>
  );
}
