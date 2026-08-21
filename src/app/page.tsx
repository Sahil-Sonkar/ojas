"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { BrandMark } from "@/components/BrandMark";
import { loadDemo, resetAll, setName } from "@/lib/store";
import { useOjas } from "@/lib/useOjas";

export default function HomePage() {
  const router = useRouter();
  const { record, state } = useOjas();

  return (
    <div className="min-h-full">
      <header className="mx-auto flex max-w-5xl items-center justify-between px-5 py-6">
        <BrandMark />
        {state !== "registered" ? (
          <Link href="/prakriti" className="text-sm text-primary underline-offset-4 hover:underline">
            Continue
          </Link>
        ) : null}
      </header>

      <main className="mx-auto grid max-w-5xl gap-16 px-5 pb-24 pt-8 lg:grid-cols-[1.2fr_0.8fr] lg:pt-16">
        <div>
          <p className="font-serif text-2xl text-primary">
            Ayurveda. <span className="text-accent">Fitness.</span>{" "}
            <span className="text-sage">You.</span>
          </p>
          <h1 className="mt-4 font-serif text-5xl leading-[1.1] text-primary sm:text-6xl">
            A diet from your constitution. A workout from your composition.
          </h1>
          <p className="mt-6 max-w-xl text-lg leading-8 text-muted">
            A perfect fusion of ancient wisdom and modern strength. First a questionnaire confirms
            present prakriti — Vata, Pitta, or Kapha — and how you actually live. Then a diet chart.
            InBody metrics unlock a workout chart. Together they become one plan.
          </p>

          <label className="mt-8 block text-sm text-muted">
            Name (optional)
            <input
              className="mt-2 w-full max-w-sm rounded-md border border-line bg-card px-3 py-2 text-ink"
              value={record.name}
              onChange={(e) => void setName(e.target.value)}
              placeholder="What should we call you?"
            />
          </label>

          <div className="mt-8 flex flex-wrap gap-3">
            <Link
              href="/assess"
              className="rounded-full bg-primary px-5 py-2.5 text-sm text-card hover:bg-primary/90"
            >
              Start the questionnaire
            </Link>
            <button
              type="button"
              className="rounded-full bg-accent px-5 py-2.5 text-sm text-card hover:bg-accent/90"
              onClick={() => {
                void loadDemo().then(() => router.push("/plan"));
              }}
            >
              View a sample plan
            </button>
            {state !== "registered" ? (
              <button
                type="button"
                className="rounded-full px-5 py-2.5 text-sm text-muted hover:text-ink"
                onClick={() => void resetAll()}
              >
                Reset
              </button>
            ) : null}
          </div>
        </div>

        <ol className="space-y-4 self-start rounded-2xl border border-line bg-card p-6">
          {[
            "Questionnaire — prakriti and lifestyle",
            "Confirm Vata, Pitta, Kapha, or dual",
            "Custom diet chart",
            "InBody metrics",
            "Workout chart",
            "Combined week",
          ].map((step, i) => (
            <li key={step} className="flex gap-3 text-sm leading-6">
              <span className="mt-0.5 w-6 shrink-0 font-serif text-sage">{i + 1}</span>
              <span>{step}</span>
            </li>
          ))}
        </ol>
      </main>
    </div>
  );
}
