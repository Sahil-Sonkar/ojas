package in.ojas.domain.workout;

import in.ojas.domain.Dosha;
import in.ojas.domain.LifestyleProfile;
import in.ojas.domain.PrakritiResult;
import in.ojas.domain.inbody.InBodyMetrics;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Component
public class WorkoutEngine {

    public WorkoutPlan generate(PrakritiResult prakriti, InBodyMetrics metrics, LifestyleProfile lifestyle) {
        String goal = goalFrom(metrics);
        Dosha dosha = prakriti.dominant();
        double visceral = metrics.visceralFat() == null ? 0 : metrics.visceralFat();
        List<Session> catalog = templates(dosha);
        List<Integer> preferred = daysByDosha(dosha);
        List<Integer> sessionDays = new ArrayList<>(preferred);
        if ("low".equals(lifestyle.activity()) && dosha != Dosha.kapha) {
            sessionDays = preferred.subList(0, Math.max(3, preferred.size() - 1));
        }
        if ("fat_loss".equals(goal) && dosha == Dosha.vata) {
            sessionDays = List.of(0, 1, 3, 4, 5);
        }
        List<Session> sessions = new ArrayList<>();
        for (int i = 0; i < sessionDays.size(); i++) {
            Session template = catalog.get(i % catalog.size());
            int duration = template.durationMin();
            if ("fat_loss".equals(goal) && "cardio".equals(template.modality())) {
                duration += 5;
            }
            if ("muscle".equals(goal) && "strength".equals(template.modality())) {
                duration += 5;
            }
            sessions.add(new Session(
                    sessionDays.get(i),
                    template.title(),
                    duration,
                    template.intensity(),
                    template.timeOfDay(),
                    template.modality(),
                    template.blocks(),
                    template.cue()
            ));
        }
        final List<Integer> scheduled = List.copyOf(sessionDays);
        List<Integer> restDays = IntStream.range(0, 7).boxed().filter(d -> !scheduled.contains(d)).toList();
        int weeklyMinutes = sessions.stream().mapToInt(Session::durationMin).sum();
        List<String> notes = new ArrayList<>();
        notes.add("Goal from InBody: " + goal.replace('_', ' ') + " (PBF " + metrics.pbf() + "%, SMM " + metrics.smmKg() + " kg).");
        notes.add(switch (dosha) {
            case vata -> "Consistency over intensity. A missed day is replaced with a 20-minute walk, not a double session.";
            case pitta -> "Cap intensity before irritability. Extra water and a cooler room beat an extra set.";
            case kapha -> "Kapha needs frequency. Morning sessions beat heroic evening workouts you will skip.";
        });
        if (visceral >= 10) {
            notes.add("Visceral fat is elevated — keep the conditioning sessions; do not trade them for only isolation work.");
        }
        if ("physical".equals(lifestyle.work())) {
            notes.add("Work is already physical — treat the listed sessions as skill and posture, not extra punishment.");
        } else if ("desk".equals(lifestyle.work())) {
            notes.add("Desk work: stand for a call, and walk 8–10 minutes after lunch.");
        }
        if (lifestyle.injuries() != null && !lifestyle.injuries().isBlank()) {
            notes.add("Respect listed limits: " + lifestyle.injuries().trim() + ". Swap impact for cycling, pool, or machines if a joint complains.");
        }
        if (prakriti.secondary() != null) {
            notes.add("Secondary " + prakriti.secondary().json()
                    + ": if joints feel dry (vata) slow down; if you overheat (pitta) drop intervals; if you feel sluggish (kapha) keep the morning slot.");
        }
        return new WorkoutPlan(goal, weeklyMinutes, restDays, sessions, notes);
    }

    private static String goalFrom(InBodyMetrics metrics) {
        if (metrics.pbf() >= 30) {
            return "fat_loss";
        }
        if (metrics.pbf() >= 22) {
            return "recomp";
        }
        if (metrics.pbf() < 16 && metrics.smmKg() > 30) {
            return "maintain";
        }
        if (metrics.pbf() < 20) {
            return "muscle";
        }
        return "recomp";
    }

    private static List<Integer> daysByDosha(Dosha dosha) {
        return switch (dosha) {
            case vata -> List.of(0, 1, 3, 5);
            case pitta -> List.of(0, 1, 2, 4, 5);
            case kapha -> List.of(0, 1, 2, 3, 4, 5);
        };
    }

    private static List<Session> templates(Dosha dosha) {
        return switch (dosha) {
            case vata -> List.of(
                    base("Mobility + light strength", 40, "low", "midday", "strength",
                            List.of("10 min joint mobility", "3×8 goblet squat or sit-to-stand", "3×8 row", "Easy walk 8 min"),
                            "Stop while you still have 2 reps in reserve."),
                    base("Easy aerobic", 35, "low", "morning", "cardio",
                            List.of("Walk or cycle at conversational pace", "Nasal breathing if you can"),
                            "Warm hands and feet before you start."),
                    base("Full-body strength", 40, "moderate", "midday", "strength",
                            List.of("Push (incline or wall)", "Hinge (hip hinge / light RDL)", "Carry or farmer hold", "Core: dead bug"),
                            "Same weights as last week unless it felt easy."),
                    base("Yoga or mobility", 30, "low", "evening", "mobility",
                            List.of("Hip openers", "Thoracic rotations", "Legs up the wall 5 min"),
                            "This is recovery, not a workout to win.")
            );
            case pitta -> List.of(
                    base("Strength — lower", 50, "moderate", "evening", "strength",
                            List.of("Squat pattern 4×6", "Hinge 3×8", "Lunges 3×8", "Core 3×10"),
                            "Train in shade or AC. No ego loads."),
                    base("Tempo cardio", 40, "moderate", "morning", "cardio",
                            List.of("8 min easy", "20 min steady (can talk in short sentences)", "8 min easy"),
                            "If you overheat, drop pace — do not push through."),
                    base("Strength — upper", 45, "moderate", "evening", "strength",
                            List.of("Horizontal push 4×6", "Row 4×8", "Overhead 3×8", "Face pulls"),
                            "Leave one set in the tank."),
                    base("Intervals (short)", 35, "high", "morning", "cardio",
                            List.of("Warm 8 min", "6×60s brisk / 90s easy", "Cool 6 min"),
                            "Hard, not heroic. Skip if the day is already hot."),
                    base("Full body + mobility", 40, "low", "evening", "mixed",
                            List.of("Circuit 3 rounds, moderate", "10 min stretching"),
                            "Cooling breath after: inhale 4, exhale 6.")
            );
            case kapha -> List.of(
                    base("Strength — lower", 45, "high", "morning", "strength",
                            List.of("Squat 4×8", "Hinge 4×8", "Step-up 3×10", "Carry 3×40m"),
                            "Start within 60 minutes of waking."),
                    base("Conditioning", 40, "high", "morning", "cardio",
                            List.of("5 min brisk", "10×40s hard / 80s easy", "Walk down"),
                            "Break a sweat early. This is not a stroll."),
                    base("Strength — upper", 45, "high", "morning", "strength",
                            List.of("Push 4×8", "Pull 4×8", "Overhead 3×8", "Core 3×12"),
                            "Short rests — 60–75 seconds."),
                    base("Hills or bike intervals", 40, "high", "morning", "cardio",
                            List.of("Warm 6 min", "8×90s climb or hard gear", "Cool 8 min"),
                            "If joints complain, use a bike or rower."),
                    base("Full body circuit", 40, "moderate", "morning", "mixed",
                            List.of("5 moves, 40s on / 20s off, 4 rounds"),
                            "Keep moving between stations."),
                    base("Long brisk walk", 50, "moderate", "morning", "cardio",
                            List.of("Continuous brisk walk, slight incline if available"),
                            "Arms swinging. No podcast-shuffle pace.")
            );
        };
    }

    private static Session base(String title, int duration, String intensity, String time, String modality, List<String> blocks, String cue) {
        return new Session(0, title, duration, intensity, time, modality, blocks, cue);
    }
}
