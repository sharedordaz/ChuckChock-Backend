package chuckchock_backend.controller;

import chuckchock_backend.dto.ActualizarZonaRequest;
import chuckchock_backend.dto.CrearTarifaRequest;
import chuckchock_backend.dto.CrearZonaRequest;
import chuckchock_backend.dto.TarifaResponse;
import chuckchock_backend.dto.ZonaResponse;
import chuckchock_backend.service.TarifaService;
import chuckchock_backend.service.ZonaService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/zonas")
@RequiredArgsConstructor
public class ZonaController {

    private final ZonaService zonaService;
    private final TarifaService tarifaService;

    @PostMapping
    public ResponseEntity<ZonaResponse> crear(@Valid @RequestBody CrearZonaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(zonaService.crear(req));
    }

    @GetMapping
    public List<ZonaResponse> listar() {
        return zonaService.listar();
    }

    @PatchMapping("/{id}")
    public ZonaResponse actualizar(@PathVariable UUID id,
                                   @Valid @RequestBody ActualizarZonaRequest req) {
        return zonaService.actualizar(id, req);
    }

    @PostMapping("/{id}/tarifas")
    public ResponseEntity<TarifaResponse> crearTarifa(@PathVariable UUID id,
                                                      @Valid @RequestBody CrearTarifaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tarifaService.crear(id, req));
    }

    @GetMapping("/{id}/tarifas")
    public List<TarifaResponse> tarifas(@PathVariable UUID id) {
        return tarifaService.listar(id);
    }
}
