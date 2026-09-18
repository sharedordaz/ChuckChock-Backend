package chuckchock_backend.entity.viaje;

import chuckchock_backend.common.enums.ActorTipo;
import chuckchock_backend.common.enums.ViajeStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "viaje_status_history")
@Setter
@Getter
@NoArgsConstructor
public class ViajeStatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "viaje_id", nullable = false)
    private UUID viajeId;

    @Column(name = "status_anterior")
    @Enumerated(EnumType.STRING)
    private ViajeStatus statusAnterior;

    @Column(name = "status_nuevo", nullable = false)
    @Enumerated(EnumType.STRING)
    private ViajeStatus statusNuevo;

    @Column(name = "actor_id")
    private UUID actorId;

    @Column(name = "actor_tipo", nullable = false)
    @Enumerated(EnumType.STRING)
    private ActorTipo actorTipo;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
    }
}
