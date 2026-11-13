package chuckchock_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActualizarPerfilConductorRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @NotBlank @Size(max = 20) String telefono,
        @Size(max = 500) String imagenUrl
) {}