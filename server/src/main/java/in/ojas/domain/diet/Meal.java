package in.ojas.domain.diet;

import java.util.List;

public record Meal(
        String slot,
        String time,
        String name,
        List<String> items,
        String note
) {
}
