package chuckchock_backend.dto;

public record ActualizarPerfilConductorRequest(
        String username,
        String telefono,
        String imagenUrl
) {}