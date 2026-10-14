package chuckchock_backend.auth.dto;

public record RegisterPasajeroRequest(
    @NotBlank @Size(min = 3, max = 50) String username,
    @NotBlank @Email @Size(max = 255) String email,
    @NotBlank @Size(max = 20) String telefono,
    @NotBlank @Size(min = 8, max = 72) String password
) {}