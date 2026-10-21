package chuckchock_backend.controller;

import chuckchock_backend.auth.dto.LoginRequest;
import chuckchock_backend.auth.dto.RegisterConductorRequest;
import chuckchock_backend.auth.dto.RegisterPasajeroRequest;
import chuckchock_backend.auth.dto.AuthResponse;
import chuckchock_backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register/pasajero")
    public ResponseEntity<AuthResponse> registerPasajero(@Valid @RequestBody RegisterPasajeroRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrarPasajero(req));
    }

    @PostMapping("/register/conductor")
    public ResponseEntity<AuthResponse> registerConductor(@Valid @RequestBody RegisterConductorRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrarConductor(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req) + "login successful");
    }
}
