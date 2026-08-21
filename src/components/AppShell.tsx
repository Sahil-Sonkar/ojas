"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { BrandMark } from "@/components/BrandMark";
import { deriveState, type PlanState } from "@/lib/store";
import { useOjas } from "@/lib/useOjas";

const STEPS: { href: string; label: string; min: PlanState[] }[] = [
  { href: "/assess", label: "Assess", min: ["registered", "assessing", "prakriti_confirmed", "diet_ready", "inbody_parsed", "plan_active"] },
  { href: "/prakriti", label: "Prakriti", min: ["prakriti_confirmed", "diet_ready", "inbody_parsed", "plan_active"] },
  { href: "/diet", label: "Diet", min: ["diet_ready", "inbody_parsed", "plan_active"] },
  { href: "/inbody", label: "InBody", min: ["diet_ready", "inbody_parsed", "plan_active"] },
  { href: "/workout", label: "Workout", min: ["inbody_parsed", "plan_active"] },
  { href: "/plan", label: "Plan", min: ["plan_active"] },
];

function unlocked(state: PlanState, min: PlanState[]) {
  return min.includes(state);
}

export function AppShell({
  children,
  title,
  lede,
}: {
  children: React.ReactNode;
  title: string;
  lede?: string;
}) {
  const pathname = usePathname();
  const { record } = useOjas();
  const state = deriveState(record);

  return (
    <div className="min-h-full">
      <header className="border-b border-line bg-card/90">
        <div className="mx-auto flex max-w-5xl items-center justify-between gap-4 px-5 py-4">
          <BrandMark compact />
          <nav className="hidden flex-wrap items-center gap-1 text-sm sm:flex">
            {STEPS.map((step) => {
              const open = unlocked(state, step.min);
              const active = pathname === step.href;
              return (
                <Link
                  key={step.href}
                  href={open ? step.href : "#"}
                  aria-disabled={!open}
                  className={`rounded-full px-3 py-1 ${
                    active
                      ? "bg-primary text-card"
                      : open
                        ? "text-primary hover:bg-sand"
                        : "cursor-not-allowed text-muted/50"
                  }`}
                >
                  {step.label}
                </Link>
              );
            })}
          </nav>
        </div>
      </header>
      <main className="mx-auto max-w-5xl px-5 py-10">
        <p className="text-xs uppercase tracking-[0.18em] text-sage">Ojas</p>
        <h1 className="mt-2 font-serif text-4xl leading-tight text-primary sm:text-5xl">{title}</h1>
        {lede ? <p className="mt-3 max-w-2xl text-base leading-7 text-muted">{lede}</p> : null}
        <div className="mt-10">{children}</div>
      </main>
    </div>
  );
}
