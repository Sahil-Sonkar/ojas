"use client";

import Link from "next/link";
import { AppShell } from "@/components/AppShell";
import { Gate } from "@/components/Gate";
import { ScoreBars } from "@/components/ScoreBars";
import { DOSHA_BLURB, DOSHA_LABEL } from "@/domain/prakriti/types";
import { useOjas } from "@/lib/useOjas";

export default function PrakritiPage() {
  const { record } = useOjas();

  return (
    <AppShell
      title="Present deha prakriti"
      lede="Scored from Aṣṭāṅga Hṛdaya parīkṣā — darśana, sparśana, and praśna, with agni and koṣṭha from Sūtrasthāna 1. Lifelong lakṣaṇas, not a type you pick."
    >
      <Gate allow={["prakriti_confirmed", "diet_ready", "inbody_parsed", "plan_active"]} redirectTo="/assess">
        {record.prakriti && record.lifestyle ? (
          <div className="grid gap-8 lg:grid-cols-[1fr_1fr]">
            <section className="rounded-2xl border border-line bg-card p-6">
              <p className="text-sm uppercase tracking-[0.16em] text-muted">Confirmed</p>
              <h2 className="mt-2 font-serif text-4xl">{record.prakriti.label}</h2>
              <p className="mt-3 text-muted">
                Dominant {DOSHA_LABEL[record.prakriti.dominant]}
                {record.prakriti.sama
                  ? " Scores sit close enough for Vāgbhaṭa’s sama prakṛti — rare, and treated as the balanced type."
                  : record.prakriti.secondary
                    ? ` with ${DOSHA_LABEL[record.prakriti.secondary]} close enough to count as dvandva.`
                    : "."}{" "}
                {DOSHA_BLURB[record.prakriti.dominant]}
              </p>
              <div className="mt-6">
                <ScoreBars prakriti={record.prakriti} />
              </div>
            </section>
            <section className="rounded-2xl border border-line bg-card p-6 text-sm leading-7">
              <p className="text-sm uppercase tracking-[0.16em] text-muted">Lifestyle we will use</p>
              <ul className="mt-4 space-y-2">
                <li>Diet: {record.lifestyle.dietType}</li>
                <li>Cuisine: {record.lifestyle.cuisine}</li>
                <li>Agni: {record.lifestyle.agni} · koṣṭha: {record.lifestyle.kostha}</li>
                <li>Wake: {record.lifestyle.wake} · meals {record.lifestyle.mealRegularity}</li>
                <li>Work: {record.lifestyle.work} · activity {record.lifestyle.activity}</li>
                <li>Cooking: {record.lifestyle.cooking}</li>
                {record.lifestyle.allergies.length ? (
                  <li>Avoid: {record.lifestyle.allergies.join(", ")}</li>
                ) : null}
                {record.lifestyle.injuries ? <li>Injuries: {record.lifestyle.injuries}</li> : null}
              </ul>
            </section>
          </div>
        ) : null}
        <Link
          href="/diet"
          className="mt-10 inline-flex rounded-full bg-primary px-5 py-2.5 text-sm text-card"
        >
          See the diet chart
        </Link>
      </Gate>
    </AppShell>
  );
}
