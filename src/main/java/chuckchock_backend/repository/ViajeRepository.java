package chuckchock_backend.repository;

import chuckchock_backend.common.enums.ViajeStatus;
import chuckchock_backend.entity.viaje.Viaje;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ViajeRepository extends JpaRepository<Viaje, UUID> {

    @Query("SELECT v FROM Viaje v WHERE v.pasajeroId = :pasajeroId AND v.status NOT IN :excluidos")
    Optional<Viaje> findActivoDePasajero(@Param("pasajeroId") UUID pasajeroId,
                                        @Param("excluidos") Collection<ViajeStatus> excluidos);

    @Query("SELECT v FROM Viaje v WHERE v.conductorId = :conductorId AND v.status NOT IN :excluidos")
    Optional<Viaje> findActivoDeConductor(@Param("conductorId") UUID conductorId,
                                         @Param("excluidos") Collection<ViajeStatus> excluidos);

    Optional<Viaje> findByIdAndConductorId(UUID id, UUID conductorId);

    Optional<Viaje> findByIdAndPasajeroId(UUID id, UUID pasajeroId);

    Page<Viaje> findByPasajeroIdOrderBySolicitadoAtDesc(UUID pasajeroId, Pageable pageable);

    Page<Viaje> findByConductorIdOrderBySolicitadoAtDesc(UUID conductorId, Pageable pageable);
}
