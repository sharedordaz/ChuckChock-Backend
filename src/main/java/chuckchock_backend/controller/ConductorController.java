package chuckchock_backend.controller;

import chuckchock_backend.dto.ActualizarPerfilConductorRequest;
import chuckchock_backend.dto.ConductorPerfilResponse;
import chuckchock_backend.dto.DisponibleRequest;
import chuckchock_backend.security.CustomUserDetails;
import chuckchock_backend.service.ConductorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/conductor")
@RequiredArgsConstructor
public class ConductorController {

    private final ConductorService conductorService;

    @GetMapping("/perfil")
    public ConductorPerfilResponse perfil(@AuthenticationPrincipal CustomUserDetails user) {
        return conductorService.obtenerPerfil(user.getId());
    }

    @PutMapping("/perfil")
    public ConductorPerfilResponse actualizar(@AuthenticationPrincipal CustomUserDetails user,
                                             @Valid @RequestBody ActualizarPerfilConductorRequest req) {
        return conductorService.actualizarPerfil(user.getId(), req);
    }

    @PatchMapping("/disponible")
    public ConductorPerfilResponse disponible(@AuthenticationPrincipal CustomUserDetails user,
                                              @Valid @RequestBody DisponibleRequest req) {
        return conductorService.cambiarDisponibilidad(user.getId(), req.disponible());
    }
}