package chuckchock_backend.dto;

import chuckchock_backend.entity.zona.ZonaCobertura;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public record ZonaResponse(UUID id, String nombre, boolean activa, List<PuntoDTO> poligono) {
    public static ZonaResponse from(ZonaCobertura z) {
        List<PuntoDTO> pts = Arrays.stream(z.getPoligono().getExteriorRing().getCoordinates())
                .map(c -> new PuntoDTO(c.y, c.x))
                .toList();
        return new ZonaResponse(z.getId(), z.getNombre(), z.isActiva(), pts);
    }
}
