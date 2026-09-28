package chuckchock_backend.repository;

import chuckchock_backend.common.enums.DocumentoTipo;
import chuckchock_backend.common.enums.VerificacionStatus;
import chuckchock_backend.entity.documento.DocumentoConductor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentoRepository extends JpaRepository<DocumentoConductor, UUID> {

    List<DocumentoConductor> findByConductorId(UUID conductorId);

    List<DocumentoConductor> findByStatusVerificacion(VerificacionStatus status);

    boolean existsByConductorIdAndTipo(UUID conductorId, DocumentoTipo tipo);
}
