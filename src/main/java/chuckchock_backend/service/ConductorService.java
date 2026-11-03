package chuckchock_backend.service;
import chuckchock_backend.repository.ConductorRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import chuckchock_backend.entity.conductores.Conductores;
import chuckchock_backend.dto.RegisterConductorRequest;
import chuckchock_backend.mapper.ConductorMapper;
import org.springframework.transaction.annotation.Transactional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConductorService {
    
    private final ConductorRepository conductorRepository;
    //private final ConductorMapper conductorMapper;
    
    public ConductorService(ConductorRepository conductorRepository) {
        this.conductorRepository = conductorRepository;
    }

    public RegisterConductorRequest getPerfil(UUID id) {
        Conductores conductor = conductorRepository.findById(id).orElseThrow(() -> new RuntimeException("Conductor not found"));
        return conductorMapper.toDTO(conductor);
    }


}
