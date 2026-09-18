package chuckchock_backend.entity.liquidacion;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "metodos_pago_conductor")
@Setter
@Getter
@NoArgsConstructor
public class MetodoPagoConductor {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "conductor_id", nullable = false, unique = true)
    private UUID conductorId;

    @Column(name = "mp_account_id", nullable = false)
    private String mpAccountId;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
    }
}
