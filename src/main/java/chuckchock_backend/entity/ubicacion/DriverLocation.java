package chuckchock_backend.entity.ubicacion;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Point;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "driver_locations")
@Setter
@Getter
@NoArgsConstructor
public class DriverLocation {
    @Id
    @Column(name = "conductor_id")
    private UUID conductorId;

    @Column(name = "ubicacion", columnDefinition = "geometry(Point, 4326)", nullable = false)
    private Point ubicacion;

    @Column(name = "heading")
    private Short heading;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    @PreUpdate
    void touch() {
        updatedAt = OffsetDateTime.now();
    }
}
