import type { Meal } from "../diet/types";
import type { Session } from "../workout/types";

export type PlanFlag = {
  code: string;
  message: string;
};

export type DayPlan = {
  weekday: number;
  meals: Meal[];
  session: Session | null;
  flags: PlanFlag[];
};

export type CombinedPlan = {
  days: DayPlan[];
  summary: string;
};
