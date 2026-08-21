package in.ojas.api.dto;

public record AuthResponse(String token, ClientSnapshot me) {
}
