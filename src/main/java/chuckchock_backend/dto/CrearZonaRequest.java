package chuckchock_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CrearZonaRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotNull @Size(min = 3, max = 500) List<@Valid PuntoDTO> poligono
) {}
