package chuckchock_backend.controller;

import chuckchock_backend.common.enums.ViajeStatus;
import chuckchock_backend.dto.SolicitarViajeRequest;
import chuckchock_backend.dto.ViajeResponse;
import chuckchock_backend.security.CustomUserDetails;
import chuckchock_backend.service.ViajeService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pasajero")
public class ViajePasajeroController {

    private final ViajeService viajeService;

    public ViajePasajeroController(ViajeService viajeService) {
        this.viajeService = viajeService;
    }

    @PostMapping("/viajes")
    public ResponseEntity<ViajeResponse> solicitarViaje(@AuthenticationPrincipal CustomUserDetails user,
                                                       @Valid @RequestBody SolicitarViajeRequest request) {
        return ResponseEntity.ok(viajeService.solicitarViaje(user.getId(), request));
    }

    @GetMapping("/viajes/activo")
    public ResponseEntity<ViajeResponse> viajeActivo(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(viajeService.obtenerViajeActivoDelPasajero(user.getId()));
    }

    @GetMapping("/viajes")
    public Page<ViajeResponse> historial(@AuthenticationPrincipal CustomUserDetails user, Pageable pageable) {
        return viajeService.historialPasajero(user.getId(), pageable);
    }

    @PostMapping("/viajes/{id}/cancelar")
    public ResponseEntity<ViajeResponse> cancelar(@AuthenticationPrincipal CustomUserDetails user,
                                                 @RequestParam UUID id,
                                                 @RequestParam(required = false) String motivo) {
        return ResponseEntity.ok(viajeService.cancelarViaje(id, user.getId(), user.getRole(), motivo));
    }
}
