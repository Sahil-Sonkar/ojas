package in.ojas.domain;

import java.util.List;

public record LifestyleProfile(
        String dietType,
        String cuisine,
        String mealRegularity,
        String wake,
        String work,
        String activity,
        String cooking,
        String agni,
        String kostha,
        List<String> allergies,
        String injuries
) {
}
