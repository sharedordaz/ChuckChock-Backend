package chuckchock_backend.dto;

import chuckchock_backend.common.enums.DocumentoTipo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SubirDocumentoRequest(
        @NotNull DocumentoTipo tipo,
        @NotBlank @Pattern(regexp = "^https://.+") @Size(max = 1000) String url
) {}
