package in.ojas.domain.questionnaire;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class QuestionnaireLoader {

    private final QuestionnaireCatalog catalog;

    public QuestionnaireLoader(ObjectMapper objectMapper) {
        try (InputStream in = getClass().getResourceAsStream("/questionnaire.json")) {
            if (in == null) {
                throw new IllegalStateException("questionnaire.json missing from classpath");
            }
            this.catalog = objectMapper.readValue(in, QuestionnaireCatalog.class);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load questionnaire", e);
        }
    }

    public QuestionnaireCatalog catalog() {
        return catalog;
    }
}
