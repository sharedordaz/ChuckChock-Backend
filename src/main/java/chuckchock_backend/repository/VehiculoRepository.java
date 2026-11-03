package chuckchock_backend.repository;

import chuckchock_backend.entity.vehiculo.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, UUID> {
    List<Vehiculo> findByConductorId(UUID conductorId);
    Optional<Vehiculo> findByConductorIdAndActivoTrue(UUID conductorId);
    boolean existsByPlaca(String placa);
    boolean existsByConductorIdAndActivoTrue(UUID conductorId);
}