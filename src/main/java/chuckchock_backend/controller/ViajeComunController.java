package chuckchock_backend.controller;

import chuckchock_backend.common.enums.ActorTipo;
import chuckchock_backend.dto.ViajeResponse;
import chuckchock_backend.security.CustomUserDetails;
import chuckchock_backend.service.ViajeService;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/viajes")
public class ViajeComunController {

    private final ViajeService viajeService;

    public ViajeComunController(ViajeService viajeService) {
        this.viajeService = viajeService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ViajeResponse> detalle(@AuthenticationPrincipal CustomUserDetails user,
                                               @PathVariable UUID id) {
        return ResponseEntity.ok(viajeService.obtenerViaje(id, user.getId(), user.getRole()));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<ViajeResponse> cancelar(@AuthenticationPrincipal CustomUserDetails user,
                                                 @PathVariable UUID id,
                                                 @RequestParam(required = false) String motivo) {
        return ResponseEntity.ok(viajeService.cancelarViaje(id, user.getId(), user.getRole(), motivo));
    }
}
