package chuckchock_backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CrearVehiculoRequest(
        @NotBlank @Size(max = 15) String placa,
        @NotBlank @Size(max = 50) String marca,
        @NotBlank @Size(max = 50) String modelo,
        @NotBlank @Size(max = 30) String color,
        @NotNull @Min(1990) @Max(2100) Short anio,
        @Pattern(regexp = "^https://.+") String fotoUrl
) {}
