"use client";

import Link from "next/link";
import { AppShell } from "@/components/AppShell";
import { Gate } from "@/components/Gate";
import { WEEKDAY_NAMES } from "@/domain/workout/types";
import { useOjas } from "@/lib/useOjas";

export default function WorkoutPage() {
  const { record } = useOjas();

  return (
    <AppShell
      title="Workout chart"
      lede="Volume from InBody. Style and recovery from prakriti. Injuries from the questionnaire are respected as notes, not ignored."
    >
      <Gate allow={["inbody_parsed", "plan_active"]} redirectTo="/inbody">
        {record.workout ? (
          <div className="space-y-8">
            <p className="text-lg">
              Goal: <span className="font-medium">{record.workout.goal.replace("_", " ")}</span>
              {" · "}
              {record.workout.weeklyMinutes} minutes this week
            </p>
            <div className="grid gap-4 md:grid-cols-2">
              {WEEKDAY_NAMES.map((name, weekday) => {
                const session = record.workout?.sessions.find((s) => s.weekday === weekday);
                return (
                  <article key={name} className="rounded-xl border border-line bg-card p-4">
                    <p className="text-xs uppercase tracking-[0.14em] text-muted">{name}</p>
                    {session ? (
                      <>
                        <h3 className="mt-1 font-serif text-xl">{session.title}</h3>
                        <p className="text-sm text-muted">
                          {session.durationMin} min · {session.intensity} · {session.timeOfDay} · {session.modality}
                        </p>
                        <ul className="mt-2 list-disc pl-5 text-sm">
                          {session.blocks.map((block) => (
                            <li key={block}>{block}</li>
                          ))}
                        </ul>
                        <p className="mt-2 text-sm text-primary">{session.cue}</p>
                      </>
                    ) : (
                      <p className="mt-1 text-sm text-muted">Rest</p>
                    )}
                  </article>
                );
              })}
            </div>
            <ul className="space-y-2 text-sm text-muted">
              {record.workout.notes.map((note) => (
                <li key={note}>{note}</li>
              ))}
            </ul>
            <Link href="/plan" className="inline-flex rounded-full bg-accent px-5 py-2.5 text-sm text-card">
              Open the combined plan
            </Link>
          </div>
        ) : null}
      </Gate>
    </AppShell>
  );
}
