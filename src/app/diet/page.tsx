"use client";

import Link from "next/link";
import { AppShell } from "@/components/AppShell";
import { Gate } from "@/components/Gate";
import type { Meal } from "@/domain/diet/types";
import { WEEKDAY_NAMES } from "@/domain/workout/types";
import { useOjas } from "@/lib/useOjas";

function MealBlock({ meal }: { meal: Meal }) {
  return (
    <article className="rounded-xl border border-line bg-card p-4">
      <p className="text-xs uppercase tracking-[0.14em] text-muted">
        {meal.time} · {meal.slot.replace("_", " ")}
      </p>
      <h3 className="mt-1 font-serif text-xl">{meal.name}</h3>
      <ul className="mt-2 list-disc space-y-1 pl-5 text-sm text-muted">
        {meal.items.map((item) => (
          <li key={item}>{item}</li>
        ))}
      </ul>
      {meal.note ? <p className="mt-2 text-sm text-primary">{meal.note}</p> : null}
    </article>
  );
}

export default function DietPage() {
  const { record } = useOjas();

  return (
    <AppShell
      title="Diet chart"
      lede="Built only after prakriti and lifestyle were confirmed. Meal times follow how you wake; the plate follows constitution."
    >
      <Gate allow={["diet_ready", "inbody_parsed", "plan_active"]} redirectTo="/assess">
        {record.diet ? (
          <div className="space-y-10">
            <p className="max-w-2xl text-lg leading-8">{record.diet.principle}</p>
            <p className="text-sm text-muted">{record.diet.hydration}</p>

            <section>
              <h2 className="font-serif text-2xl">Typical day</h2>
              <div className="mt-4 grid gap-4 md:grid-cols-2">
                {record.diet.typicalDay.map((meal) => (
                  <MealBlock key={meal.slot} meal={meal} />
                ))}
              </div>
            </section>

            <section>
              <h2 className="font-serif text-2xl">Dinner rotation</h2>
              <div className="mt-4 grid gap-3 sm:grid-cols-2">
                {record.diet.dinners.map((entry) => (
                  <p key={entry.weekday} className="rounded-xl border border-line bg-card px-4 py-3 text-sm">
                    <span className="font-medium">{WEEKDAY_NAMES[entry.weekday]}</span>
                    {" · "}
                    {entry.meal.name}
                  </p>
                ))}
              </div>
            </section>

            <div className="grid gap-6 md:grid-cols-2">
              <section>
                <h2 className="font-serif text-2xl">Favor</h2>
                <ul className="mt-3 list-disc space-y-1 pl-5 text-sm">
                  {record.diet.favor.map((item) => (
                    <li key={item}>{item}</li>
                  ))}
                </ul>
              </section>
              <section>
                <h2 className="font-serif text-2xl">Avoid</h2>
                <ul className="mt-3 list-disc space-y-1 pl-5 text-sm">
                  {record.diet.avoid.map((item) => (
                    <li key={item}>{item}</li>
                  ))}
                </ul>
              </section>
            </div>

            <ul className="space-y-2 text-sm text-muted">
              {record.diet.notes.map((note) => (
                <li key={note}>{note}</li>
              ))}
            </ul>

            <Link
              href="/inbody"
              className="inline-flex rounded-full bg-primary px-5 py-2.5 text-sm text-card"
            >
              Add InBody metrics
            </Link>
          </div>
        ) : null}
      </Gate>
    </AppShell>
  );
}
