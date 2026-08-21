package in.ojas.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PrakritiResult(
        int vata,
        int pitta,
        int kapha,
        Dosha dominant,
        Dosha secondary,
        boolean sama,
        String label
) {
    public static String labelOf(Dosha dosha) {
        return switch (dosha) {
            case vata -> "Vata";
            case pitta -> "Pitta";
            case kapha -> "Kapha";
        };
    }
}
