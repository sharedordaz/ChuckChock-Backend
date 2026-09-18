package chuckchock_backend.entity.zona;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Polygon;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "zonas_cobertura")
@Setter
@Getter
@NoArgsConstructor
public class ZonaCobertura {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "poligono", columnDefinition = "geography(Polygon, 4326)", nullable = false)
    private Polygon poligono;

    @Column(name = "activa", nullable = false)
    private boolean activa;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
    }
}
