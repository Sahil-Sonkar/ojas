"use client";

import { useRouter } from "next/navigation";
import { useEffect } from "react";
import type { PlanState } from "@/lib/store";
import { useOjas } from "@/lib/useOjas";

export function Gate({
  allow,
  redirectTo,
  children,
}: {
  allow: PlanState[];
  redirectTo: string;
  children: React.ReactNode;
}) {
  const router = useRouter();
  const { state, ready } = useOjas();
  const ok = allow.includes(state);

  useEffect(() => {
    if (ready && !ok) router.replace(redirectTo);
  }, [ready, ok, router, redirectTo]);

  if (!ready || !ok) {
    return <p className="text-sm text-muted">Loading…</p>;
  }
  return <>{children}</>;
}
