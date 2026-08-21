package in.ojas.domain.workout;

import java.util.List;

public record WorkoutPlan(
        String goal,
        int weeklyMinutes,
        List<Integer> restDays,
        List<Session> sessions,
        List<String> notes
) {
}
