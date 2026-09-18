package chuckchock_backend.entity.liquidacion;

import chuckchock_backend.common.enums.LiquidacionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;
import java.math.BigDecimal;

@Entity
@Table(name = "liquidaciones")
@Setter
@Getter
@NoArgsConstructor
public class Liquidacion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "conductor_id", nullable = false)
    private UUID conductorId;

    @Column(name = "monto", nullable = false)
    private BigDecimal monto;

    @Column(name = "referencia_mp")
    private String referenciaMp;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private LiquidacionStatus status = LiquidacionStatus.PENDIENTE;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "confirmado_at")
    private OffsetDateTime confirmadoAt;

    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
    }
}
