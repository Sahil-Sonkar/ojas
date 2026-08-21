export type InBodyMetrics = {
  weightKg: number;
  heightCm?: number;
  bmi?: number;
  pbf: number;
  smmKg: number;
  bfmKg?: number;
  tbwKg?: number;
  visceralFat?: number;
  bmrKcal?: number;
  inbodyScore?: number;
};

export type InBodyReport = {
  sourceName: string;
  rawText?: string;
  metrics: InBodyMetrics;
  confidence: number;
  status: "parsed" | "needs_review";
};

export const INBODY_CONFIDENCE_THRESHOLD = 0.5;
