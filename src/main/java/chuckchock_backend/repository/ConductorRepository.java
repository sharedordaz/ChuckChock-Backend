package chuckchock_backend.repository;
import chuckchock_backend.entity.conductor.Conductor;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ConductorRepository extends JpaRepository<Conductor, UUID> {
    Optional<Conductor> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByTelefono(String telefono);
    List<Conductor> findByNombreTrueAndBaneadoFalse(String nombre);

} 