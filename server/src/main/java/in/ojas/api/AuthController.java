package in.ojas.api;

import in.ojas.api.dto.AuthResponse;
import in.ojas.api.dto.NameRequest;
import in.ojas.service.ClientService;
import in.ojas.service.DemoService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final ClientService clients;
    private final DemoService demo;

    public AuthController(ClientService clients, DemoService demo) {
        this.clients = clients;
        this.demo = demo;
    }

    @PostMapping("/session")
    public AuthResponse session(@RequestBody(required = false) NameRequest body) {
        return clients.createSession(body == null ? "" : body.name());
    }

    @PostMapping("/demo")
    public AuthResponse demo() {
        return demo.loadDemo();
    }
}
