package chuckchock_backend.controller;

import chuckchock_backend.dto.ViajeResponse;
import chuckchock_backend.security.CustomUserDetails;
import chuckchock_backend.service.ViajeService;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/conductor")
public class ViajeConductorController {

    private final ViajeService viajeService;

    public ViajeConductorController(ViajeService viajeService) {
        this.viajeService = viajeService;
    }

    @PostMapping("/viajes/{id}/aceptar")
    public ResponseEntity<ViajeResponse> aceptar(@AuthenticationPrincipal CustomUserDetails user,
                                                @PathVariable UUID id) {
        return ResponseEntity.ok(viajeService.aceptarViaje(id, user.getId(), user.getRole()));
    }

    @PostMapping("/viajes/{id}/llegue")
    public ResponseEntity<ViajeResponse> llegue(@AuthenticationPrincipal CustomUserDetails user,
                                              @PathVariable UUID id) {
        return ResponseEntity.ok(viajeService.transicionar(id, chuckchock_backend.common.enums.ViajeStatus.ARRIVED, user.getId(), "CONDUCTOR"));
    }

    @PostMapping("/viajes/{id}/iniciar")
    public ResponseEntity<ViajeResponse> iniciar(@AuthenticationPrincipal CustomUserDetails user,
                                                @PathVariable UUID id) {
        return ResponseEntity.ok(viajeService.transicionar(id, chuckchock_backend.common.enums.ViajeStatus.IN_PROGRESS, user.getId(), "CONDUCTOR"));
    }

    @PostMapping("/viajes/{id}/finalizar")
    public ResponseEntity<ViajeResponse> finalizar(@AuthenticationPrincipal CustomUserDetails user,
                                                  @PathVariable UUID id) {
        return ResponseEntity.ok(viajeService.transicionar(id, chuckchock_backend.common.enums.ViajeStatus.COMPLETED, user.getId(), "CONDUCTOR"));
    }

    @GetMapping("/viajes")
    public Page<ViajeResponse> historial(@AuthenticationPrincipal CustomUserDetails user, Pageable pageable) {
        return viajeService.historialConductor(user.getId(), pageable);
    }
}
