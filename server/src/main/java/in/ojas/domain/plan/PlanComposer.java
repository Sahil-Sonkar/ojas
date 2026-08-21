package in.ojas.domain.plan;

import in.ojas.domain.Dosha;
import in.ojas.domain.PrakritiResult;
import in.ojas.domain.diet.DietPlan;
import in.ojas.domain.diet.DinnerEntry;
import in.ojas.domain.diet.Meal;
import in.ojas.domain.workout.Session;
import in.ojas.domain.workout.WorkoutPlan;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class PlanComposer {

    private static final List<String> SLOT_ORDER = List.of(
            "breakfast", "morning_snack", "lunch", "evening_snack", "dinner"
    );

    public CombinedPlan compose(PrakritiResult prakriti, DietPlan diet, WorkoutPlan workout) {
        List<DayPlan> days = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            final int weekday = i;
            List<Meal> meals = mealsForDay(diet, weekday);
            Session session = workout.sessions().stream()
                    .filter(s -> s.weekday() == weekday)
                    .findFirst()
                    .orElse(null);
            days.add(new DayPlan(weekday, meals, session, flagsFor(prakriti, meals, session)));
        }
        String summary = prakriti.label() + " eating with a " + workout.goal().replace('_', ' ')
                + " training week (" + workout.weeklyMinutes() + " minutes). Diet times stay fixed; training sits around them.";
        return new CombinedPlan(days, summary);
    }

    private static List<Meal> mealsForDay(DietPlan diet, int weekday) {
        Meal dinner = diet.dinners().stream()
                .filter(entry -> entry.weekday() == weekday)
                .map(DinnerEntry::meal)
                .findFirst()
                .orElse(null);
        return diet.typicalDay().stream()
                .map(meal -> "dinner".equals(meal.slot()) && dinner != null ? dinner : meal)
                .sorted(Comparator.comparingInt(meal -> SLOT_ORDER.indexOf(meal.slot())))
                .toList();
    }

    private static List<PlanFlag> flagsFor(PrakritiResult prakriti, List<Meal> meals, Session session) {
        List<PlanFlag> flags = new ArrayList<>();
        if (session == null) {
            if (prakriti.dominant() == Dosha.kapha) {
                flags.add(new PlanFlag("kapha_rest_walk", "Rest day — still take a 30-minute walk. Kapha stiffens with full stillness."));
            }
            return flags;
        }
        if (prakriti.dominant() == Dosha.vata && !"low".equals(session.intensity())) {
            flags.add(new PlanFlag("vata_fuel", "Eat breakfast 60–90 minutes before this session. Do not train fasted."));
        }
        if (prakriti.dominant() == Dosha.vata && "high".equals(session.intensity())) {
            flags.add(new PlanFlag("vata_cap", "Keep this conversational. Depletion tomorrow is a failed session today."));
        }
        if (prakriti.dominant() == Dosha.pitta && "midday".equals(session.timeOfDay()) && "high".equals(session.intensity())) {
            flags.add(new PlanFlag("pitta_heat", "Midday heat plus intensity — move this to morning or evening, extra electrolytes."));
        }
        if ("evening".equals(session.timeOfDay())) {
            meals.stream().filter(m -> "dinner".equals(m.slot())).findFirst().ifPresent(dinner ->
                    flags.add(new PlanFlag("evening_gap",
                            "Train, then eat dinner (" + dinner.time() + ") with a 30–45 minute gap. Keep dinner lighter than lunch.")));
        }
        if ("morning".equals(session.timeOfDay()) && prakriti.dominant() == Dosha.kapha) {
            flags.add(new PlanFlag("kapha_morning", "This session is placed in the morning on purpose. Do not move it to night."));
        }
        return flags;
    }
}
