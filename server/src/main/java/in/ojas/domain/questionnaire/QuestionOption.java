package in.ojas.domain.questionnaire;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record QuestionOption(
        String id,
        String label,
        Integer vata,
        Integer pitta,
        Integer kapha
) {
}
