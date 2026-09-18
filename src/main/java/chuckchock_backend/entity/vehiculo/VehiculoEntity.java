package chuckchock_backend.entity.vehiculo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.util.UUID;
import java.time.OffsetDateTime;

@Entity
@Table(name = "vehiculos")
@Setter
@Getter
@NoArgsConstructor
public class VehiculoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "conductor_id", nullable = false)
    private UUID conductorId;

    @Column(name = "placa", nullable = false, length = 15, unique = true)
    private String placa;

    @Column(name = "marca", nullable = false, length = 50)
    private String marca;

    @Column(name = "modelo", nullable = false, length = 50)
    private String modelo;

    @Column(name = "color", nullable = false, length = 30)
    private String color;

    @Column(name = "anio", nullable = false)
    private Short anio;

    @Column(name = "foto_url", nullable = true)
    private String fotoUrl;

    @Column(name = "activo", nullable = false)
    private boolean activo;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
    }

}
