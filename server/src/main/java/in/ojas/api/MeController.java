package in.ojas.api;

import in.ojas.api.dto.ClientSnapshot;
import in.ojas.api.dto.NameRequest;
import in.ojas.persistence.UserEntity;
import in.ojas.service.ClientService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
public class MeController {

    private final ClientService clients;

    public MeController(ClientService clients) {
        this.clients = clients;
    }

    @GetMapping
    public ClientSnapshot me(@RequestAttribute(AuthInterceptor.USER_ATTR) UserEntity user) {
        return clients.snapshot(user);
    }

    @PutMapping
    public ClientSnapshot rename(
            @RequestAttribute(AuthInterceptor.USER_ATTR) UserEntity user,
            @RequestBody NameRequest body
    ) {
        return clients.rename(user, body.name());
    }
}
