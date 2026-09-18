package chuckchock_backend.entity.calificacion;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "calificaciones")
@Setter
@Getter
@NoArgsConstructor
public class Calificacion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "viaje_id", nullable = false, unique = true)
    private UUID viajeId;

    @Column(name = "rating_pasajero_a_conductor")
    private Short ratingPasajeroAConductor;

    @Column(name = "comentario_pasajero")
    private String comentarioPasajero;

    @Column(name = "rating_conductor_a_pasajero")
    private Short ratingConductorAPasajero;

    @Column(name = "comentario_conductor")
    private String comentarioConductor;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
    }
}
