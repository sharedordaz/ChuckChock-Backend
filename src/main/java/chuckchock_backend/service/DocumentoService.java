package chuckchock_backend.service;

import chuckchock_backend.common.enums.VerificacionStatus;
import chuckchock_backend.common.exception.BusinessException;
import chuckchock_backend.common.exception.ResourceNotFoundException;
import chuckchock_backend.dto.DocumentoResponse;
import chuckchock_backend.dto.SubirDocumentoRequest;
import chuckchock_backend.entity.documento.DocumentoConductor;
import chuckchock_backend.repository.ConductorRepository;
import chuckchock_backend.repository.DocumentoRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DocumentoService {

    private final DocumentoRepository documentoRepository;
    private final ConductorRepository conductorRepository;

    @Transactional
    public DocumentoResponse subir(UUID conductorId, SubirDocumentoRequest req) {
        DocumentoConductor doc = documentoRepository.findByConductorId(conductorId).stream()
                .filter(d -> d.getTipo() == req.tipo())
                .findFirst()
                .orElse(null);

        if (doc == null) {
            doc = new DocumentoConductor();
            doc.setConductorId(conductorId);
            doc.setTipo(req.tipo());
        } else if (doc.getStatusVerificacion() != VerificacionStatus.RECHAZADO) {
            throw new BusinessException(
                    "Ya tienes un documento " + req.tipo() + " (" + doc.getStatusVerificacion() + ")",
                    HttpStatus.CONFLICT);
        }

        doc.setUrl(req.url());
        doc.setStatusVerificacion(VerificacionStatus.PENDIENTE);
        doc.setRevisadoPor(null);
        return DocumentoResponse.from(documentoRepository.save(doc));
    }

    @Transactional(readOnly = true)
    public List<DocumentoResponse> listarDeConductor(UUID conductorId) {
        return documentoRepository.findByConductorId(conductorId).stream()
                .map(DocumentoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DocumentoResponse> listarPorStatus(VerificacionStatus status) {
        return documentoRepository.findByStatusVerificacion(status).stream()
                .map(DocumentoResponse::from)
                .toList();
    }

    @Transactional
    public DocumentoResponse revisar(UUID documentoId, VerificacionStatus nuevo, UUID adminId) {
        if (nuevo == VerificacionStatus.PENDIENTE) {
            throw new BusinessException("Solo se puede APROBAR o RECHAZAR");
        }

        DocumentoConductor doc = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Documento no encontrado"));
        if (doc.getStatusVerificacion() != VerificacionStatus.PENDIENTE) {
            throw new BusinessException("El documento ya fue revisado", HttpStatus.CONFLICT);
        }

        doc.setStatusVerificacion(nuevo);
        doc.setRevisadoPor(adminId);

        if (nuevo == VerificacionStatus.RECHAZADO) {
            conductorRepository.findById(doc.getConductorId()).ifPresent(c -> {
                c.setDisponible(false);
                conductorRepository.save(c);
            });
        }

        return DocumentoResponse.from(documentoRepository.save(doc));
    }
}
