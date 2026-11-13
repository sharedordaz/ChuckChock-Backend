package chuckchock_backend.service;

import chuckchock_backend.common.enums.DocumentoTipo;
import chuckchock_backend.common.enums.VerificacionStatus;
import chuckchock_backend.common.exception.BusinessException;
import chuckchock_backend.common.exception.ResourceNotFoundException;
import chuckchock_backend.dto.ActualizarPerfilConductorRequest;
import chuckchock_backend.dto.ConductorPerfilResponse;
import chuckchock_backend.entity.conductores.Conductores;
import chuckchock_backend.repository.ConductorRepository;
import chuckchock_backend.repository.DocumentoRepository;
import chuckchock_backend.repository.UsuarioRepository;
import chuckchock_backend.repository.VehiculoRepository;
import java.util.EnumSet;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConductorService {

    private final ConductorRepository conductorRepository;
    private final UsuarioRepository usuarioRepository;
    private final VehiculoRepository vehiculoRepository;
    private final DocumentoRepository documentoRepository;

    @Transactional(readOnly = true)
    public ConductorPerfilResponse obtenerPerfil(UUID id) {
        return ConductorPerfilResponse.from(buscar(id));
    }

    @Transactional
    public ConductorPerfilResponse actualizarPerfil(UUID id, ActualizarPerfilConductorRequest req) {
        Conductores c = buscar(id);
        String telefono = req.telefono().trim();

        if (!telefono.equals(c.getTelefono())) {
            if (usuarioRepository.existsByTelefono(telefono)
                    || conductorRepository.existsByTelefono(telefono)) {
                throw new BusinessException("El teléfono ya está registrado", HttpStatus.CONFLICT);
            }
            c.setTelefono(telefono);
        }

        c.setUsername(req.username().trim());
        c.setImagenUrl(req.imagenUrl());
        return ConductorPerfilResponse.from(conductorRepository.save(c));
    }

    @Transactional
    public ConductorPerfilResponse cambiarDisponibilidad(UUID id, boolean disponible) {
        Conductores c = buscar(id);
        if (disponible) {
            validarPuedeEstarDisponible(c);
        }
        c.setDisponible(disponible);
        return ConductorPerfilResponse.from(conductorRepository.save(c));
    }

    private void validarPuedeEstarDisponible(Conductores c) {
        if (Boolean.TRUE.equals(c.getBaneado())) {
            throw new BusinessException("Tu cuenta está suspendida", HttpStatus.FORBIDDEN);
        }
        if (!vehiculoRepository.existsByConductorIdAndActivoTrue(c.getId())) {
            throw new BusinessException("Necesitas registrar un vehículo activo", HttpStatus.BAD_REQUEST);
        }

        EnumSet<DocumentoTipo> faltantes = EnumSet.allOf(DocumentoTipo.class);
        documentoRepository.findByConductorId(c.getId()).stream()
                .filter(d -> d.getStatusVerificacion() == VerificacionStatus.APROBADO)
                .forEach(d -> faltantes.remove(d.getTipo()));

        if (!faltantes.isEmpty()) {
            throw new BusinessException("Documentos sin aprobar: " + faltantes, HttpStatus.FORBIDDEN);
        }
    }

    private Conductores buscar(UUID id) {
        return conductorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conductor no encontrado"));
    }
}
