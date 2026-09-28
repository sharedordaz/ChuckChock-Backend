package chuckchock_backend.repository;

import chuckchock_backend.common.enums.LiquidacionStatus;
import chuckchock_backend.entity.liquidacion.Liquidacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LiquidacionRepository extends JpaRepository<Liquidacion, UUID> {

    List<Liquidacion> findByConductorIdOrderByCreatedAtDesc(UUID conductorId);

    List<Liquidacion> findByStatus(LiquidacionStatus status);

    Optional<Liquidacion> findByReferenciaMp(String referenciaMp);
}
