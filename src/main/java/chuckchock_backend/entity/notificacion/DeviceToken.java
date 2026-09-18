package chuckchock_backend.entity.notificacion;

import chuckchock_backend.common.enums.PlataformaTipo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "device_tokens")
@Setter
@Getter
@NoArgsConstructor
public class DeviceToken {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "conductor_id")
    private UUID conductorId;

    @Column(name = "token", nullable = false)
    private String token;

    @Column(name = "plataforma")
    @Enumerated(EnumType.STRING)
    private PlataformaTipo plataforma;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = OffsetDateTime.now(); }
}
