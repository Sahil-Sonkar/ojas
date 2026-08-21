package in.ojas.api;

import in.ojas.api.dto.ClientSnapshot;
import in.ojas.api.dto.InBodyRequest;
import in.ojas.domain.inbody.InBodyReport;
import in.ojas.persistence.UserEntity;
import in.ojas.service.ClientService;
import in.ojas.service.DemoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/inbody")
public class InBodyController {

    private final ClientService clients;

    public InBodyController(ClientService clients) {
        this.clients = clients;
    }

    @GetMapping("/sample")
    public Map<String, String> sample() {
        return Map.of("text", DemoService.SAMPLE_INBODY);
    }

    @PostMapping("/parse")
    public InBodyReport parse(
            @RequestAttribute(AuthInterceptor.USER_ATTR) UserEntity user,
            @RequestBody InBodyRequest body
    ) {
        return clients.parseInBody(body.rawText(), body.sourceName());
    }

    @PostMapping
    public ClientSnapshot save(
            @RequestAttribute(AuthInterceptor.USER_ATTR) UserEntity user,
            @RequestBody InBodyRequest body
    ) {
        return clients.saveInBody(user, body.sourceName(), body.rawText(), body.metrics());
    }

    @GetMapping("/current")
    public InBodyReport current(@RequestAttribute(AuthInterceptor.USER_ATTR) UserEntity user) {
        InBodyReport report = clients.snapshot(user).inbody();
        if (report == null) {
            throw ApiException.notFound("No InBody report yet.");
        }
        return report;
    }
}
