package in.ojas.api.dto;

import in.ojas.domain.LifestyleProfile;
import in.ojas.domain.PrakritiResult;
import in.ojas.domain.diet.DietPlan;
import in.ojas.domain.inbody.InBodyReport;
import in.ojas.domain.plan.CombinedPlan;
import in.ojas.domain.workout.WorkoutPlan;

import java.util.Map;

public record ClientSnapshot(
        String name,
        String questionnaireVersion,
        Map<String, String> answers,
        PrakritiResult prakriti,
        LifestyleProfile lifestyle,
        DietPlan diet,
        InBodyReport inbody,
        WorkoutPlan workout,
        CombinedPlan combined,
        String state
) {
}
