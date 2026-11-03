package chuckchock_backend.service;

import chuckchock_backend.auth.dto.RegisterConductorRequest;
import chuckchock_backend.entity.conductores.Conductores;
import chuckchock_backend.repository.ConductorRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConductorService {

    private final ConductorRepository conductorRepository;

    public RegisterConductorRequest getPerfil(UUID id) {
        Conductores conductor = conductorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conductor not found"));
        return new RegisterConductorRequest(
                conductor.getUsername(),
                conductor.getEmail(),
                conductor.getTelefono(),
                ""
        );
    }

    public boolean getDisponible(UUID id) {
        return conductorRepository.findById(id)
                .map(Conductores::getDisponible)
                .orElseThrow(() -> new RuntimeException("Conductor not found"));
    }
}
