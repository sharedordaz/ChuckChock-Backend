package chuckchock_backend.repository;

import chuckchock_backend.entity.zona.Tarifa;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TarifaRepository extends JpaRepository<Tarifa, UUID> {

    List<Tarifa> findByZonaIdOrderByVigenteDesdeDesc(UUID zonaId);

    Optional<Tarifa> findFirstByZonaIdAndVigenteHastaIsNullOrderByVigenteDesdeDesc(UUID zonaId);

    @Query("SELECT t FROM Tarifa t WHERE t.zonaId = :zonaId " +
            "AND t.vigenteDesde <= :now " +
            "AND (t.vigenteHasta IS NULL OR t.vigenteHasta > :now) " +
            "ORDER BY t.vigenteDesde DESC")
    Optional<Tarifa> findVigente(@Param("zonaId") UUID zonaId,
                                 @Param("now") OffsetDateTime now);
}
