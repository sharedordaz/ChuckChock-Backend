package chuckchock_backend.repository;

import chuckchock_backend.entity.conductores.Conductores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConductorRepository extends JpaRepository<Conductores, UUID> {
    Optional<Conductores> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByTelefono(String telefono);
    List<Conductores> findByDisponibleTrueAndBaneadoFalse();
}