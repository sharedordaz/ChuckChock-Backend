package chuckchock_backend.entity.zona;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "tarifas")
@Setter
@Getter
@NoArgsConstructor
public class Tarifa {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "zona_id", nullable = false)
    private UUID zonaId;

    @Column(name = "tarifa_base", nullable = false)
    private BigDecimal tarifaBase;

    @Column(name = "precio_por_km", nullable = false)
    private BigDecimal precioPorKm;

    @Column(name = "precio_por_minuto", nullable = false)
    private BigDecimal precioPorMinuto;

    @Column(name = "multiplicador_surge", precision = 4, scale = 2, nullable = false)
    private BigDecimal multiplicadorSurge;

    @Column(name = "vigente_desde", nullable = false)
    private OffsetDateTime vigenteDesde;

    @Column(name = "vigente_hasta", nullable = true)
    private OffsetDateTime vigenteHasta;

    @PrePersist
    protected void onCreate() {
        if (vigenteDesde == null) vigenteDesde = OffsetDateTime.now();
    }
}
