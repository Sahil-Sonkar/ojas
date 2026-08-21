package in.ojas.api;

import in.ojas.api.dto.AnswersRequest;
import in.ojas.api.dto.ClientSnapshot;
import in.ojas.persistence.UserEntity;
import in.ojas.service.ClientService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assessments/current")
public class AssessmentController {

    private final ClientService clients;

    public AssessmentController(ClientService clients) {
        this.clients = clients;
    }

    @PutMapping
    public ClientSnapshot save(
            @RequestAttribute(AuthInterceptor.USER_ATTR) UserEntity user,
            @RequestBody AnswersRequest body
    ) {
        return clients.saveAnswers(user, body.answers());
    }

    @PostMapping("/submit")
    public ClientSnapshot submit(@RequestAttribute(AuthInterceptor.USER_ATTR) UserEntity user) {
        return clients.submitAssessment(user);
    }
}
