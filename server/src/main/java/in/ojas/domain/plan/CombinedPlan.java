package in.ojas.domain.plan;

import java.util.List;

public record CombinedPlan(List<DayPlan> days, String summary) {
}
