package chuckchock_backend.auth.dto;
public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}