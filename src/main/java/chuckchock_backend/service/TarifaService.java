package chuckchock_backend.service;

import chuckchock_backend.common.exception.ResourceNotFoundException;
import chuckchock_backend.dto.CrearTarifaRequest;
import chuckchock_backend.dto.TarifaResponse;
import chuckchock_backend.entity.zona.Tarifa;
import chuckchock_backend.repository.TarifaRepository;
import chuckchock_backend.repository.ZonaRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TarifaService {

    private final TarifaRepository tarifaRepository;
    private final ZonaRepository zonaRepository;

    @Transactional
    public TarifaResponse crear(UUID zonaId, CrearTarifaRequest req) {
        if (!zonaRepository.existsById(zonaId)) {
            throw new ResourceNotFoundException("Zona no encontrada");
        }

        OffsetDateTime now = OffsetDateTime.now();
        tarifaRepository.findVigente(zonaId, now).ifPresent(vigente -> {
            vigente.setVigenteHasta(now);
            tarifaRepository.saveAndFlush(vigente);
        });

        Tarifa t = new Tarifa();
        t.setZonaId(zonaId);
        t.setTarifaBase(req.tarifaBase());
        t.setPrecioPorKm(req.precioPorKm());
        t.setPrecioPorMinuto(req.precioPorMinuto());
        t.setMultiplicadorSurge(req.multiplicadorSurge() != null
                ? req.multiplicadorSurge()
                : new BigDecimal("1.00"));
        t.setVigenteDesde(now);
        t.setVigenteHasta(null);
        return TarifaResponse.from(tarifaRepository.save(t));
    }

    @Transactional(readOnly = true)
    public List<TarifaResponse> listar(UUID zonaId) {
        if (!zonaRepository.existsById(zonaId)) {
            throw new ResourceNotFoundException("Zona no encontrada");
        }
        return tarifaRepository.findByZonaIdOrderByVigenteDesdeDesc(zonaId).stream()
                .map(TarifaResponse::from)
                .toList();
    }
}
