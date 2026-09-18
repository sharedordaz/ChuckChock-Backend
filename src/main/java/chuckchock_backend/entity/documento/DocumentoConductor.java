package chuckchock_backend.entity.documento;

import chuckchock_backend.common.enums.DocumentoTipo;
import chuckchock_backend.common.enums.VerificacionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "documentos_conductor")
@Setter
@Getter
@NoArgsConstructor
public class DocumentoConductor {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "conductor_id", nullable = false)
    private UUID conductorId;

    @Column(name = "tipo", nullable = false)
    @Enumerated(EnumType.STRING)
    private DocumentoTipo tipo;

    @Column(name = "url", nullable = false)
    private String url;

    @Column(name = "status_verificacion", nullable = false)
    @Enumerated(EnumType.STRING)
    private VerificacionStatus statusVerificacion = VerificacionStatus.PENDIENTE;

    @Column(name = "revisado_por")
    private UUID revisadoPor;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
    }
}
