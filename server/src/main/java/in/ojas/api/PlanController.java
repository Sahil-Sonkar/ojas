package in.ojas.api;

import in.ojas.api.dto.ClientSnapshot;
import in.ojas.persistence.UserEntity;
import in.ojas.service.ClientService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PlanController {

    private final ClientService clients;

    public PlanController(ClientService clients) {
        this.clients = clients;
    }

    @GetMapping("/prakriti")
    public Object prakriti(@RequestAttribute(AuthInterceptor.USER_ATTR) UserEntity user) {
        ClientSnapshot me = clients.snapshot(user);
        if (me.prakriti() == null) {
            throw ApiException.notFound("Prakriti is not confirmed yet.");
        }
        return me.prakriti();
    }

    @GetMapping("/plans/diet")
    public Object diet(@RequestAttribute(AuthInterceptor.USER_ATTR) UserEntity user) {
        ClientSnapshot me = clients.snapshot(user);
        if (me.diet() == null) {
            throw ApiException.notFound("Diet chart is not ready.");
        }
        return me.diet();
    }

    @GetMapping("/plans/workout")
    public Object workout(@RequestAttribute(AuthInterceptor.USER_ATTR) UserEntity user) {
        ClientSnapshot me = clients.snapshot(user);
        if (me.workout() == null) {
            throw ApiException.notFound("Workout chart is not ready.");
        }
        return me.workout();
    }

    @GetMapping("/plans/combined")
    public Object combined(@RequestAttribute(AuthInterceptor.USER_ATTR) UserEntity user) {
        ClientSnapshot me = clients.snapshot(user);
        if (me.combined() == null) {
            throw ApiException.notFound("Combined plan is not ready.");
        }
        return me.combined();
    }
}
