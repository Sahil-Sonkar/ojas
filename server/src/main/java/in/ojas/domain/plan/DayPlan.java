package in.ojas.domain.plan;

import in.ojas.domain.diet.Meal;
import in.ojas.domain.workout.Session;

import java.util.List;

public record DayPlan(
        int weekday,
        List<Meal> meals,
        Session session,
        List<PlanFlag> flags
) {
}
