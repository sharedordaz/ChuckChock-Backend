package chuckchock_backend.controller;

import chuckchock_backend.auth.dto.RegisterConductorRequest;
import chuckchock_backend.service.AuthService;
import chuckchock_backend.service.ConductorService;
import chuckchock_backend.service.DocumentoService;
import chuckchock_backend.service.VehiculoService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/conductor")
@PreAuthorize("hasRole('ROLE_CONDUCTOR')")
@RequiredArgsConstructor
public class ConductorController {
    private final ConductorService conductorService;
    private final DocumentoService documentoService;
    private final AuthService authService;
    private final VehiculoService vehiculoService;

    @GetMapping("/perfil")
    public ResponseEntity<RegisterConductorRequest> getPerfil(@RequestParam UUID id) {
        return ResponseEntity.ok(conductorService.getPerfil(id));
    }

    @GetMapping("/perfil/disponible")
    public ResponseEntity<Boolean> getDisponible(@RequestParam UUID id) {
        return ResponseEntity.ok(conductorService.getDisponible(id));
    }
}