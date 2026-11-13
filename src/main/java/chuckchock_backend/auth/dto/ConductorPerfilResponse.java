package chuckchock_backend.dto;

import chuckchock_backend.entity.conductores.Conductores;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ConductorPerfilResponse(
        UUID id,
        String username,
        String email,
        String telefono,
        String imagenUrl,
        boolean disponible,
        BigDecimal saldoPendiente,
        OffsetDateTime fechaLimiteLiquidacion
) {
    // Método de mapeo estático para convertir tu entidad al DTO
    public static ConductorPerfilResponse from(Conductores c) {
        return new ConductorPerfilResponse(
                c.getId(),
                c.getUsername(),
                c.getEmail(),
                c.getTelefono(),
                c.getImagenUrl(),
                Boolean.TRUE.equals(c.getDisponible()),
                c.getSaldoPendiente(),
                c.getFechaLimiteLiquidacion()
        );
    }
}