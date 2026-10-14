package chuckchock_backend.auth.dto;
import java.util.UUID;
public record AuthResponse(String token, UUID id, String email, String username, String role) {}