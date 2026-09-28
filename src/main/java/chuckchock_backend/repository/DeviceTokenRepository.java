package chuckchock_backend.repository;

import chuckchock_backend.entity.notificacion.DeviceToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DeviceTokenRepository extends JpaRepository<DeviceToken, UUID> {

    List<DeviceToken> findByUsuarioId(UUID usuarioId);

    List<DeviceToken> findByConductorId(UUID conductorId);

    @Modifying
    @Query("DELETE FROM DeviceToken dt WHERE dt.token = :token")
    void deleteByToken(@Param("token") String token);
}
