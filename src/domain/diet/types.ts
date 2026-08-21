export type MealSlot = "breakfast" | "morning_snack" | "lunch" | "evening_snack" | "dinner";

export type Meal = {
  slot: MealSlot;
  time: string;
  name: string;
  items: string[];
  note?: string;
};

export type DietPlan = {
  principle: string;
  mealTimes: Record<MealSlot, string | null>;
  typicalDay: Meal[];
  dinners: { weekday: number; meal: Meal }[];
  favor: string[];
  avoid: string[];
  hydration: string;
  notes: string[];
};
