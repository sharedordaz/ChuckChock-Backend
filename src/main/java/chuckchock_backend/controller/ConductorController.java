package chuckchock_backend.controller;

import chuckchock_backend.dto.ActualizarPerfilConductorRequest;
import chuckchock_backend.dto.ConductorPerfilResponse;
import chuckchock_backend.dto.DisponibleRequest;
import chuckchock_backend.security.CustomUserDetails; // Ajusta este import a tu clase real
import chuckchock_backend.service.ConductorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/conductor")
@PreAuthorize("hasRole('ROLE_CONDUCTOR')") // Mantienes tu seguridad
@RequiredArgsConstructor
public class ConductorController {

    private final ConductorService conductorService;

    @GetMapping("/perfil")
    public ResponseEntity<ConductorPerfilResponse> perfil(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(conductorService.obtenerPerfil(user.getId()));
    }

    @PutMapping("/perfil")
    public ResponseEntity<ConductorPerfilResponse> actualizar(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody ActualizarPerfilConductorRequest req) {
        return ResponseEntity.ok(conductorService.actualizarPerfil(user.getId(), req));
    }

    @PatchMapping("/disponible")
    public ResponseEntity<ConductorPerfilResponse> disponible(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody DisponibleRequest req) {
        return ResponseEntity.ok(conductorService.cambiarDisponibilidad(user.getId(), req.disponible()));
    }
}