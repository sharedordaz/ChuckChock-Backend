package chuckchock_backend.repository;

import chuckchock_backend.entity.notificacion.Notificacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, UUID> {

    Page<Notificacion> findByUsuarioIdOrderByCreatedAtDesc(UUID usuarioId, Pageable pageable);

    Page<Notificacion> findByConductorIdOrderByCreatedAtDesc(UUID conductorId, Pageable pageable);

    long countByUsuarioIdAndLeidoFalse(UUID usuarioId);

    long countByConductorIdAndLeidoFalse(UUID conductorId);
}
