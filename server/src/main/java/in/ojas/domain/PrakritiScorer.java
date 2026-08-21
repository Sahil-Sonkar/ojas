package in.ojas.domain;

import in.ojas.domain.questionnaire.Question;
import in.ojas.domain.questionnaire.QuestionOption;
import in.ojas.domain.questionnaire.QuestionnaireLoader;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;

@Component
public class PrakritiScorer {

    private final QuestionnaireLoader questionnaire;

    public PrakritiScorer(QuestionnaireLoader questionnaire) {
        this.questionnaire = questionnaire;
    }

    public PrakritiResult score(Map<String, String> answers) {
        int vata = 0;
        int pitta = 0;
        int kapha = 0;
        for (Question question : questionnaire.catalog().questions()) {
            if (!"prakriti".equals(question.kind()) || question.options() == null) {
                continue;
            }
            String chosen = answers.get(question.id());
            if (chosen == null) {
                continue;
            }
            for (QuestionOption option : question.options()) {
                if (chosen.equals(option.id())) {
                    vata += n(option.vata());
                    pitta += n(option.pitta());
                    kapha += n(option.kapha());
                    break;
                }
            }
        }
        int[] percents = toPercents(vata, pitta, kapha);
        Dosha[] order = Dosha.values();
        record Rank(Dosha dosha, int score) {}
        Rank[] ranked = Arrays.stream(order)
                .map(d -> new Rank(d, percents[d.ordinal()]))
                .sorted(Comparator.comparingInt(Rank::score).reversed())
                .toArray(Rank[]::new);

        Dosha dominant = ranked[0].dosha();
        boolean sama = ranked[0].score() - ranked[2].score() <= 10;
        boolean dual = !sama && ranked[0].score() - ranked[1].score() <= 10;
        Dosha secondary = dual ? ranked[1].dosha() : null;
        String label = sama
                ? "Sama"
                : secondary != null
                    ? PrakritiResult.labelOf(dominant) + "–" + PrakritiResult.labelOf(secondary)
                    : PrakritiResult.labelOf(dominant);
        return new PrakritiResult(
                percents[Dosha.vata.ordinal()],
                percents[Dosha.pitta.ordinal()],
                percents[Dosha.kapha.ordinal()],
                dominant,
                secondary,
                sama,
                label
        );
    }

    public void requireComplete(Map<String, String> answers) {
        for (Question question : questionnaire.catalog().questions()) {
            if (question.optionalText()) {
                continue;
            }
            String value = answers.get(question.id());
            if (value == null || value.trim().isEmpty()) {
                throw new IllegalArgumentException("Answer every required question before we can confirm prakriti.");
            }
        }
    }

    private static int n(Integer value) {
        return value == null ? 0 : value;
    }

    private static int[] toPercents(int vata, int pitta, int kapha) {
        int total = vata + pitta + kapha;
        if (total == 0) {
            return new int[] {34, 33, 33};
        }
        double[] raw = {(100.0 * vata) / total, (100.0 * pitta) / total, (100.0 * kapha) / total};
        int[] floors = { (int) Math.floor(raw[0]), (int) Math.floor(raw[1]), (int) Math.floor(raw[2]) };
        int remainder = 100 - floors[0] - floors[1] - floors[2];
        Integer[] order = {0, 1, 2};
        Arrays.sort(order, (a, b) -> Double.compare(raw[b] % 1, raw[a] % 1));
        for (int i = 0; i < remainder; i++) {
            floors[order[i]] += 1;
        }
        return floors;
    }
}
