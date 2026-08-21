"use client";

import { useEffect, useSyncExternalStore } from "react";
import {
  deriveState,
  ensureSession,
  getBootstrapped,
  getClientRecord,
  getServerRecord,
  subscribe,
  type OjasRecord,
  type PlanState,
} from "./store";

export function useOjas(): { record: OjasRecord; state: PlanState; ready: boolean } {
  const record = useSyncExternalStore(subscribe, getClientRecord, getServerRecord);
  const ready = useSyncExternalStore(subscribe, getBootstrapped, () => false);

  useEffect(() => {
    void ensureSession();
  }, []);

  return { record, state: deriveState(record), ready };
}
