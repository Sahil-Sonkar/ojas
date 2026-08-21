package in.ojas.domain.questionnaire;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record QuestionnaireCatalog(
        String version,
        List<QuestionGroup> groups,
        List<Question> questions
) {
}
