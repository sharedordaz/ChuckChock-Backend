package chuckchock_backend.repository;
import chuckchock_backend.entity.conductor.Conductor;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, UUID> {
    List<Vehiculo> findByConductorId(UUID conductorId);
    Optional<Vehiculo> findByConductorIdAndActivoTrue(UUID conductorId);
    boolean existsByPlaca(String placa);
}