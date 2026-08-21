package in.ojas.domain.diet;

import java.util.List;
import java.util.Map;

public record DietPlan(
        String principle,
        Map<String, String> mealTimes,
        List<Meal> typicalDay,
        List<DinnerEntry> dinners,
        List<String> favor,
        List<String> avoid,
        String hydration,
        List<String> notes
) {
}
