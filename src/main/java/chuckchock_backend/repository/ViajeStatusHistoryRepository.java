package chuckchock_backend.repository;

import chuckchock_backend.entity.viaje.ViajeStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ViajeStatusHistoryRepository extends JpaRepository<ViajeStatusHistory, UUID> {

    List<ViajeStatusHistory> findByViajeIdOrderByCreatedAtAsc(UUID viajeId);
}
