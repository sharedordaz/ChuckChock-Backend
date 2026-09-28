package chuckchock_backend.repository;

import chuckchock_backend.entity.zona.Tarifa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TarifaRepository extends JpaRepository<Tarifa, UUID> {

    Optional<Tarifa> findFirstByZonaIdAndVigenteHastaIsNullOrderByVigenteDesdeDesc(UUID zonaId);

    @Query("SELECT t FROM Tarifa t WHERE t.zonaId = :zonaId " +
            "AND t.vigenteDesde <= :now " +
            "AND (t.vigenteHasta IS NULL OR t.vigenteHasta > :now) " +
            "ORDER BY t.vigenteDesde DESC")
    Optional<Tarifa> findVigente(@Param("zonaId") UUID zonaId,
                                 @Param("now") OffsetDateTime now);
}
