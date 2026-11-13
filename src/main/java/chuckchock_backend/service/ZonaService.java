package chuckchock_backend.service;

import chuckchock_backend.common.exception.BusinessException;
import chuckchock_backend.common.exception.ResourceNotFoundException;
import chuckchock_backend.common.geo.GeoUtils;
import chuckchock_backend.dto.ActualizarZonaRequest;
import chuckchock_backend.dto.CrearZonaRequest;
import chuckchock_backend.dto.PuntoDTO;
import chuckchock_backend.dto.ZonaResponse;
import chuckchock_backend.entity.zona.ZonaCobertura;
import chuckchock_backend.repository.ZonaRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Polygon;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ZonaService {

    private final ZonaRepository zonaRepository;

    @Transactional
    public ZonaResponse crear(CrearZonaRequest req) {
        ZonaCobertura z = new ZonaCobertura();
        z.setNombre(req.nombre().trim());
        z.setPoligono(construirPoligono(req.poligono()));
        z.setActiva(true);
        return ZonaResponse.from(zonaRepository.save(z));
    }

    @Transactional(readOnly = true)
    public List<ZonaResponse> listar() {
        return zonaRepository.findAll(Sort.by("nombre")).stream()
                .map(ZonaResponse::from)
                .toList();
    }

    @Transactional
    public ZonaResponse actualizar(UUID id, ActualizarZonaRequest req) {
        ZonaCobertura z = zonaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zona no encontrada"));

        if (req.nombre() != null) {
            if (req.nombre().isBlank()) {
                throw new BusinessException("El nombre no puede estar vacío");
            }
            z.setNombre(req.nombre().trim());
        }
        if (req.activa() != null) z.setActiva(req.activa());
        if (req.poligono() != null) z.setPoligono(construirPoligono(req.poligono()));
        return ZonaResponse.from(zonaRepository.save(z));
    }

    private Polygon construirPoligono(List<PuntoDTO> puntos) {
        try {
            Polygon p = GeoUtils.polygon(
                    puntos.stream().map(pt -> new double[]{pt.lat(), pt.lng()}).toList());
            if (!p.isValid()) {
                throw new BusinessException("El polígono es inválido (¿se cruza consigo mismo?)");
            }
            return p;
        } catch (IllegalArgumentException e) {
            throw new BusinessException("El polígono necesita al menos 3 puntos distintos");
        }
    }
}
