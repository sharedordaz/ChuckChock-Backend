package chuckchock_backend.repository;

import chuckchock_backend.entity.calificacion.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CalificacionRepository extends JpaRepository<Calificacion, UUID> {

    Optional<Calificacion> findByViajeId(UUID viajeId);

    @Query("SELECT AVG(c.ratingPasajeroAConductor) FROM Calificacion c " +
            "WHERE c.viajeId IN (SELECT v.id FROM Viaje v WHERE v.conductorId = :conductorId) " +
            "AND c.ratingPasajeroAConductor IS NOT NULL")
    Optional<Double> promedioDeConductor(@Param("conductorId") UUID conductorId);
}
