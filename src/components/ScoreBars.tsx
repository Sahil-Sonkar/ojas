import type { PrakritiResult } from "@/domain/prakriti/types";
import { DOSHA_LABEL } from "@/domain/prakriti/types";

const COLORS: Record<string, string> = {
  vata: "bg-vata",
  pitta: "bg-pitta",
  kapha: "bg-kapha",
};

export function ScoreBars({ prakriti }: { prakriti: PrakritiResult }) {
  return (
    <div className="space-y-3">
      {(["vata", "pitta", "kapha"] as const).map((dosha) => (
        <div key={dosha}>
          <div className="mb-1 flex justify-between text-sm">
            <span>{DOSHA_LABEL[dosha]}</span>
            <span className="text-muted">{prakriti[dosha]}%</span>
          </div>
          <div className="h-2 overflow-hidden rounded-full bg-sand">
            <div
              className={`h-full ${COLORS[dosha]}`}
              style={{ width: `${prakriti[dosha]}%` }}
            />
          </div>
        </div>
      ))}
    </div>
  );
}
