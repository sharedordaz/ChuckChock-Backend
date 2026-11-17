package chuckchock_backend.dto;

import chuckchock_backend.common.enums.ViajeStatus;
import chuckchock_backend.entity.viaje.Viaje;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ViajeResponse(
        UUID id,
        UUID pasajeroId,
        UUID conductorId,
        UUID zonaId,
        ViajeStatus status,
        BigDecimal costoTotal,
        BigDecimal distanciaKm,
        OffsetDateTime solicitadoAt,
        OffsetDateTime aceptadoAt,
        OffsetDateTime iniciadoAt,
        OffsetDateTime finalizadoAt,
        String motivoCancelacion
) {
    public static ViajeResponse from(Viaje viaje) {
        return new ViajeResponse(
                viaje.getId(),
                viaje.getPasajeroId(),
                viaje.getConductorId(),
                viaje.getZonaId(),
                viaje.getStatus(),
                viaje.getCostoTotal(),
                viaje.getDistanciaKm(),
                viaje.getSolicitadoAt(),
                viaje.getAceptadoAt(),
                viaje.getIniciadoAt(),
                viaje.getFinalizadoAt(),
                viaje.getMotivoCancelacion()
        );
    }
}
