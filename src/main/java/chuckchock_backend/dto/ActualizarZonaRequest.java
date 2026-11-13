package chuckchock_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ActualizarZonaRequest(
        @Size(max = 100) String nombre,
        Boolean activa,
        @Size(min = 3, max = 500) List<@Valid PuntoDTO> poligono
) {}
