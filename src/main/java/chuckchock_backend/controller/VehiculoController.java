package chuckchock_backend.controller;

import chuckchock_backend.dto.CrearVehiculoRequest;
import chuckchock_backend.dto.VehiculoResponse;
import chuckchock_backend.security.CustomUserDetails;
import chuckchock_backend.service.VehiculoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/conductor/vehiculos")
@RequiredArgsConstructor
public class VehiculoController {

    private final VehiculoService vehiculoService;

    @PostMapping
    public ResponseEntity<VehiculoResponse> crear(@AuthenticationPrincipal CustomUserDetails user,
                                                  @Valid @RequestBody CrearVehiculoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vehiculoService.crear(user.getId(), req));
    }

    @GetMapping
    public List<VehiculoResponse> listar(@AuthenticationPrincipal CustomUserDetails user) {
        return vehiculoService.listar(user.getId());
    }
}
