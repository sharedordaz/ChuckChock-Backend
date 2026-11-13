package chuckchock_backend.service;

import chuckchock_backend.common.exception.BusinessException;
import chuckchock_backend.dto.CrearVehiculoRequest;
import chuckchock_backend.dto.VehiculoResponse;
import chuckchock_backend.entity.vehiculo.Vehiculo;
import chuckchock_backend.repository.VehiculoRepository;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;

    @Transactional
    public VehiculoResponse crear(UUID conductorId, CrearVehiculoRequest req) {
        String placa = req.placa().trim().toUpperCase(Locale.ROOT);
        if (vehiculoRepository.existsByPlaca(placa)) {
            throw new BusinessException("La placa ya está registrada", HttpStatus.CONFLICT);
        }

        List<Vehiculo> activos = vehiculoRepository.findByConductorId(conductorId).stream()
                .filter(Vehiculo::isActivo)
                .toList();
        activos.forEach(v -> v.setActivo(false));
        vehiculoRepository.saveAllAndFlush(activos);

        Vehiculo v = new Vehiculo();
        v.setConductorId(conductorId);
        v.setPlaca(placa);
        v.setMarca(req.marca().trim());
        v.setModelo(req.modelo().trim());
        v.setColor(req.color().trim());
        v.setAnio(req.anio());
        v.setFotoUrl(req.fotoUrl());
        v.setActivo(true);
        return VehiculoResponse.from(vehiculoRepository.save(v));
    }

    @Transactional(readOnly = true)
    public List<VehiculoResponse> listar(UUID conductorId) {
        return vehiculoRepository.findByConductorId(conductorId).stream()
                .map(VehiculoResponse::from)
                .toList();
    }
}
