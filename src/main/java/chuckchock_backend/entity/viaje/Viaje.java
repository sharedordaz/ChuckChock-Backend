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

    @Column(name = "conductor_id")
    private UUID conductorId;

    @Column(name = "vehiculo_id")
    private UUID vehiculoId;

    @Column(name = "zona_id")
    private UUID zonaId;

    @Column(name = "origen", columnDefinition = "geometry(Point, 4326)", nullable = false)
    private Point origen;

    @Column(name = "destino", columnDefinition = "geometry(Point, 4326)")
    private Point destino;

    @Column(name = "status", nullable = false)
    private ViajeStatus status = ViajeStatus.REQUESTED;

    @Column(name = "costo_total", precision = 10, scale = 2)
    private BigDecimal costoTotal;

    @Column(name = "comision_app", precision = 10, scale = 2)
    private BigDecimal comisionApp;

    @Column(name = "monto_conductor", precision = 10, scale = 2)
    private BigDecimal montoConductor;

    @Column(name = "distancia_km", precision = 10, scale = 2)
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
        if (solicitadoAt == null) {
            solicitadoAt = OffsetDateTime.now();
        }
    }
}
