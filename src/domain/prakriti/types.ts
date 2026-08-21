export type Dosha = "vata" | "pitta" | "kapha";

export type QuestionGroup = "darshana" | "kriya" | "prashna" | "lifestyle" | "constraints";

export type PrakritiOption = {
  id: string;
  label: string;
  vata: number;
  pitta: number;
  kapha: number;
};

type QuestionBase = {
  id: string;
  group: QuestionGroup;
  prompt: string;
  /** Classical parameter, e.g. "Darshana · netra (A.H. Sha. 3)" */
  hint?: string;
};

export type Question =
  | (QuestionBase & {
      kind: "prakriti";
      options: PrakritiOption[];
    })
  | (QuestionBase & {
      kind: "choice";
      options: { id: string; label: string }[];
    })
  | (QuestionBase & {
      kind: "text";
      placeholder?: string;
      optional?: boolean;
    });

export type PrakritiResult = {
  vata: number;
  pitta: number;
  kapha: number;
  dominant: Dosha;
  secondary: Dosha | null;
  sama: boolean;
  label: string;
};

export type DietType = "vegetarian" | "eggetarian" | "nonveg";
export type Cuisine = "north" | "south" | "mixed";
export type MealRegularity = "regular" | "irregular" | "skipped";
export type WakePattern = "early" | "regular" | "late";
export type WorkStyle = "desk" | "mixed" | "physical";
export type ActivityLevel = "low" | "moderate" | "high";
export type CookingCapacity = "elaborate" | "simple" | "minimal";
export type AgniType = "visama" | "tikshna" | "manda";
export type KosthaType = "krura" | "mridu" | "madhyama";

export type LifestyleProfile = {
  dietType: DietType;
  cuisine: Cuisine;
  mealRegularity: MealRegularity;
  wake: WakePattern;
  work: WorkStyle;
  activity: ActivityLevel;
  cooking: CookingCapacity;
  agni: AgniType;
  kostha: KosthaType;
  allergies: string[];
  injuries: string;
};

export const DOSHA_LABEL: Record<Dosha, string> = {
  vata: "Vata",
  pitta: "Pitta",
  kapha: "Kapha",
};

export const DOSHA_BLURB: Record<Dosha, string> = {
  vata: "Grounding, regularity, and warmth.",
  pitta: "Cooling, moderation, and steady meals.",
  kapha: "Stimulation, lightness, and movement.",
};
