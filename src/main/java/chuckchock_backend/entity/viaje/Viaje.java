package chuckchock_backend.entity.viaje;

import chuckchock_backend.common.enums.ViajeStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Point;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "viajes")
@Setter
@Getter
@NoArgsConstructor
public class Viaje {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "pasajero_id", nullable = false)
    private UUID pasajeroId;

    @Column(name = "conductor_id", nullable = true)
    private UUID conductorId;

    @Column(name = "vehiculo_id", nullable = true)
    private UUID vehiculoId;

    @Column(name = "zona_id", nullable = true)
    private UUID zonaId;

    @Column(name = "origen", columnDefinition = "geography(Point, 4326)", nullable = false)
    private Point origen;

    @Column(name = "destino", columnDefinition = "geography(Point, 4326)")
    private Point destino;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private ViajeStatus status = ViajeStatus.REQUESTED;

    @Column(name = "costo_total")
    private BigDecimal costoTotal;

    @Column(name = "comision_app")
    private BigDecimal comisionApp;

    @Column(name = "monto_conductor")
    private BigDecimal montoConductor;

    @Column(name = "distancia_km")
    private BigDecimal distanciaKm;

    @Column(name = "motivo_cancelacion")
    private String motivoCancelacion;

    @Column(name = "solicitado_at", nullable = false)
    private OffsetDateTime solicitadoAt;

    @Column(name = "aceptado_at")
    private OffsetDateTime aceptadoAt;

    @Column(name = "iniciado_at")
    private OffsetDateTime iniciadoAt;

    @Column(name = "finalizado_at")
    private OffsetDateTime finalizadoAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @PrePersist
    protected void onCreate() {
        if (solicitadoAt == null) solicitadoAt = OffsetDateTime.now();
    }
}
