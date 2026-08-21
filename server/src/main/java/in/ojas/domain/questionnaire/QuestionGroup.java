package in.ojas.domain.questionnaire;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record QuestionGroup(
        String id,
        String title,
        String sanskrit,
        String blurb
) {
}
