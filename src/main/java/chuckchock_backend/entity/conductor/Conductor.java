package chuckchock_backend.entity.conductor;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.util.UUID;
import java.time.OffsetDateTime;


@Entity
@Table(name = "conductor")
@Getter
@Setter
@NoArgsConstructor
public class Conductor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "username", nullable = false, length = 50, unique = true)
    private String username;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "telefono", nullable = false, unique = true, length = 20)
    private String telefono;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "imagenUrl", nullable = true)
    private String imagenUrl;

    @Column(name = "baneado", nullable = false)
    private Boolean baneado;

    @Column(name = "motivo_baneo", nullable = true)
    private String motivoBaneo;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "disponible", nullable = false)
    private Boolean disponible;

    @Column(name = "saldo_pendiente", nullable = false)
    private Double saldoPendiente;

    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();   

    }
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();   

    @Column(name = "Disponible", nullable = false)
    private Boolean disponible;

    @Column(name = "saldo_pendiente", nullable = false)
    private Double saldoPendiente;

    }
}
