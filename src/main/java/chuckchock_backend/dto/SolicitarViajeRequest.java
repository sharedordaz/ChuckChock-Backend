package chuckchock_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record SolicitarViajeRequest(
        @NotNull @Valid PuntoDTO origen,
        @NotNull @Valid PuntoDTO destino
) {
}
