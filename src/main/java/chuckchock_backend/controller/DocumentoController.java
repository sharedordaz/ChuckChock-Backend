package chuckchock_backend.controller;

import chuckchock_backend.common.enums.VerificacionStatus;
import chuckchock_backend.dto.DocumentoResponse;
import chuckchock_backend.dto.RevisarDocumentoRequest;
import chuckchock_backend.dto.SubirDocumentoRequest;
import chuckchock_backend.security.CustomUserDetails;
import chuckchock_backend.service.DocumentoService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class DocumentoController {

    private final DocumentoService documentoService;

    @PostMapping("/api/conductor/documentos")
    public ResponseEntity<DocumentoResponse> subir(@AuthenticationPrincipal CustomUserDetails user,
                                                   @Valid @RequestBody SubirDocumentoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentoService.subir(user.getId(), req));
    }

    @GetMapping("/api/conductor/documentos")
    public List<DocumentoResponse> misDocumentos(@AuthenticationPrincipal CustomUserDetails user) {
        return documentoService.listarDeConductor(user.getId());
    }

    @GetMapping("/api/admin/documentos")
    public List<DocumentoResponse> porStatus(
            @RequestParam(defaultValue = "PENDIENTE") VerificacionStatus status) {
        return documentoService.listarPorStatus(status);
    }

    @PatchMapping("/api/admin/documentos/{id}")
    public DocumentoResponse revisar(@PathVariable UUID id,
                                     @AuthenticationPrincipal CustomUserDetails admin,
                                     @Valid @RequestBody RevisarDocumentoRequest req) {
        return documentoService.revisar(id, req.status(), admin.getId());
    }
}
