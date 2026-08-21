package in.ojas.domain.questionnaire;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Question(
        String id,
        String group,
        String kind,
        String prompt,
        String hint,
        String placeholder,
        Boolean optional,
        List<QuestionOption> options
) {
    public boolean optionalText() {
        return "text".equals(kind) && Boolean.TRUE.equals(optional);
    }
}
