package in.ojas.api;

import in.ojas.domain.questionnaire.QuestionnaireCatalog;
import in.ojas.domain.questionnaire.QuestionnaireLoader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class QuestionnaireController {

    private final QuestionnaireLoader loader;

    public QuestionnaireController(QuestionnaireLoader loader) {
        this.loader = loader;
    }

    @GetMapping("/api/questionnaire")
    public QuestionnaireCatalog questionnaire() {
        return loader.catalog();
    }

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}
