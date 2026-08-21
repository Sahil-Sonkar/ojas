export type Intensity = "low" | "moderate" | "high";
export type TimeOfDay = "morning" | "midday" | "evening";
export type TrainingGoal = "fat_loss" | "recomp" | "muscle" | "maintain";

export type Session = {
  weekday: number;
  title: string;
  durationMin: number;
  intensity: Intensity;
  timeOfDay: TimeOfDay;
  modality: string;
  blocks: string[];
  cue: string;
};

export type WorkoutPlan = {
  goal: TrainingGoal;
  weeklyMinutes: number;
  restDays: number[];
  sessions: Session[];
  notes: string[];
};

export const WEEKDAY_NAMES = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];
