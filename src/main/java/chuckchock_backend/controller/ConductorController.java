package chuckchock_backend.controller;

import chuckchock_backend.auth.dto.AuthResponse;
import chuckchock_backend.auth.dto.LoginRequest;
import chuckchock_backend.auth.dto.RegisterConductorRequest;
import chuckchock_backend.auth.dto.RegisterPasajeroRequest;
import chuckchock_backend.service.AuthService;
import chuckchock_backend.service.ConductorService;
import chuckchock_backend.service.DocumentoService;
import chuckchock_backend.service.VehiculoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/conductor")
@PreAuthorize("hasRole('ROLE_CONDUCTOR')")
public class ConductorController {
    private final ConductorService conductorService;
    private final DocumentoService documentoService;
    private final AuthService authService;
    private final VehiculoService vehiculoService;

    public ConductorController(
        ConductorService conductorService, DocumentoService documentoService, 
        AuthService authService, VehiculoService vehiculoService) 
        {
        this.conductorService = conductorService;
        this.documentoService = documentoService;
        this.authService = authService;
        this.vehiculoService = vehiculoService;
    }

    @GetMapping("/perfil")
    public ResponseEntity<?> getPerfil() {
        return ResponseEntity.ok(conductorService.getPerfil());
    }

    @GetMapping("/perfil/disponible")
    public ResponseEntity<?> getDisponible() {
        return ResponseEntity.ok(conductorService.getDisponible());
    }
}