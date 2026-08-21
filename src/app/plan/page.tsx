"use client";

import { AppShell } from "@/components/AppShell";
import { Gate } from "@/components/Gate";
import { WEEKDAY_NAMES } from "@/domain/workout/types";
import { resetAll } from "@/lib/store";
import { useOjas } from "@/lib/useOjas";
import { useRouter } from "next/navigation";

export default function PlanPage() {
  const router = useRouter();
  const { record } = useOjas();

  return (
    <AppShell
      title="Combined plan"
      lede={record.combined?.summary ?? "Diet times with training around them — prakriti and InBody in one week."}
    >
      <Gate allow={["plan_active"]} redirectTo="/inbody">
        <div className="space-y-6">
          {record.combined?.days.map((day) => (
            <section key={day.weekday} className="rounded-2xl border border-line bg-card p-5">
              <div className="flex flex-wrap items-baseline justify-between gap-2">
                <h2 className="font-serif text-2xl">{WEEKDAY_NAMES[day.weekday]}</h2>
                {day.session ? (
                  <p className="text-sm text-primary">
                    {day.session.timeOfDay} · {day.session.title} · {day.session.durationMin} min
                  </p>
                ) : (
                  <p className="text-sm text-muted">No training session</p>
                )}
              </div>
              <ol className="mt-4 space-y-2 text-sm">
                {day.meals.map((meal) => (
                  <li key={meal.slot}>
                    <span className="text-muted">{meal.time}</span>
                    {"  "}
                    <span className="font-medium">{meal.name}</span>
                  </li>
                ))}
              </ol>
              {day.flags.length ? (
                <ul className="mt-4 space-y-1 text-sm text-accent">
                  {day.flags.map((flag) => (
                    <li key={flag.code}>{flag.message}</li>
                  ))}
                </ul>
              ) : null}
            </section>
          ))}
          <button
            type="button"
            className="text-sm text-muted underline-offset-4 hover:underline"
            onClick={() => {
              void resetAll().then(() => router.push("/"));
            }}
          >
            Start over
          </button>
        </div>
      </Gate>
    </AppShell>
  );
}
