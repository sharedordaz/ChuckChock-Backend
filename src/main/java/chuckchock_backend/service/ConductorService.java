package chuckchock_backend.service;

import chuckchock_backend.dto.ActualizarPerfilConductorRequest;
import chuckchock_backend.dto.ConductorPerfilResponse;
import chuckchock_backend.entity.conductores.Conductores;
import chuckchock_backend.enums.DocumentoTipo;
import chuckchock_backend.enums.VerificacionStatus;
import chuckchock_backend.exception.BusinessException;
import chuckchock_backend.exception.ResourceNotFoundException;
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

        // D5: el teléfono debe ser único entre usuarios y conductores
        if (!telefono.equals(c.getTelefono())) {
            if (usuarioRepository.existsByTelefono(telefono)
                    || conductorRepository.existsByTelefono(telefono)) {
                throw new BusinessException("El teléfono ya está registrado", HttpStatus.CONFLICT);
            }
            c.setTelefono(telefono);
        }
        c.setUsername(req.username().trim());
        c.setImagenUrl(req.imagenUrl()); // Asume que agregaste imagenUrl a tu entidad Conductores
        
        return ConductorPerfilResponse.from(conductorRepository.save(c));
    }

    @Transactional
    public ConductorPerfilResponse cambiarDisponibilidad(UUID id, boolean disponible) {
        Conductores c = buscar(id);
        if (disponible) {
            validarPuedeEstarDisponible(c);
        }
        // TODO Fase 8: no permitir disponible=false si tiene un viaje en curso
        c.setDisponible(disponible);
        return ConductorPerfilResponse.from(conductorRepository.save(c));
    }

    private void validarPuedeEstarDisponible(Conductores c) {
        // Asume que tienes un boolean baneado en tu entidad. Si no, omite o créalo.
        /* if (c.isBaneado()) {
            throw new BusinessException("Tu cuenta está suspendida", HttpStatus.FORBIDDEN);
        } */
        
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
