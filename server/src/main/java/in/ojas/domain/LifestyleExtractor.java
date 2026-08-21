package in.ojas.domain;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
public class LifestyleExtractor {

    public LifestyleProfile extract(Map<String, String> answers) {
        return new LifestyleProfile(
                or(answers.get("diet_type"), "vegetarian"),
                or(answers.get("cuisine"), "mixed"),
                or(answers.get("meals"), "regular"),
                or(answers.get("wake"), "regular"),
                or(answers.get("work"), "desk"),
                or(answers.get("activity"), "low"),
                or(answers.get("cooking"), "simple"),
                or(answers.get("agni"), "visama"),
                or(answers.get("kostha"), "madhyama"),
                splitList(answers.get("allergies")),
                answers.getOrDefault("injuries", "").trim()
        );
    }

    private static String or(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private static List<String> splitList(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split("[,;]+"))
                .map(String::trim)
                .filter(part -> !part.isEmpty())
                .toList();
    }
}
