package chuckchock_backend.dto;

import chuckchock_backend.entity.vehiculo.Vehiculo;
import java.util.UUID;

public record VehiculoResponse(UUID id, String placa, String marca, String modelo,
                               String color, Short anio, String fotoUrl, boolean activo) {
    public static VehiculoResponse from(Vehiculo v) {
        return new VehiculoResponse(v.getId(), v.getPlaca(), v.getMarca(), v.getModelo(),
                v.getColor(), v.getAnio(), v.getFotoUrl(), v.isActivo());
    }
}
