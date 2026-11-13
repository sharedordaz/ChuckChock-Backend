package chuckchock_backend.dto;

import chuckchock_backend.common.enums.DocumentoTipo;
import chuckchock_backend.common.enums.VerificacionStatus;
import chuckchock_backend.entity.documento.DocumentoConductor;
import java.time.OffsetDateTime;
import java.util.UUID;

public record DocumentoResponse(UUID id, UUID conductorId, DocumentoTipo tipo, String url,
                                VerificacionStatus status, OffsetDateTime createdAt) {
    public static DocumentoResponse from(DocumentoConductor d) {
        return new DocumentoResponse(d.getId(), d.getConductorId(), d.getTipo(), d.getUrl(),
                d.getStatusVerificacion(), d.getCreatedAt());
    }
}
