package chuckchock_backend.dto;

import chuckchock_backend.entity.zona.Tarifa;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TarifaResponse(UUID id, UUID zonaId, BigDecimal tarifaBase, BigDecimal precioPorKm,
                             BigDecimal precioPorMinuto, BigDecimal multiplicadorSurge,
                             OffsetDateTime vigenteDesde, OffsetDateTime vigenteHasta) {
    public static TarifaResponse from(Tarifa t) {
        return new TarifaResponse(t.getId(), t.getZonaId(), t.getTarifaBase(), t.getPrecioPorKm(),
                t.getPrecioPorMinuto(), t.getMultiplicadorSurge(),
                t.getVigenteDesde(), t.getVigenteHasta());
    }
}
