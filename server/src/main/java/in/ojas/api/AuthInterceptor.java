package in.ojas.api;

import in.ojas.persistence.UserEntity;
import in.ojas.service.ClientService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String USER_ATTR = "ojasUser";

    private final ClientService clients;

    public AuthInterceptor(ClientService clients) {
        this.clients = clients;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw ApiException.unauthorized();
        }
        UserEntity user = clients.userByToken(header.substring("Bearer ".length()).trim());
        request.setAttribute(USER_ATTR, user);
        return true;
    }
}
