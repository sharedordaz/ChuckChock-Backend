package chuckchock_backend.dto;

import chuckchock_backend.common.enums.VerificacionStatus;
import jakarta.validation.constraints.NotNull;

public record RevisarDocumentoRequest(@NotNull VerificacionStatus status) {}
