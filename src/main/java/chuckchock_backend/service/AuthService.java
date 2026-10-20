package chuckchock_backend.service;

import chuckchock_backend.auth.dto.AuthResponse;
import chuckchock_backend.auth.dto.LoginRequest;
import chuckchock_backend.auth.dto.RegisterConductorRequest;
import chuckchock_backend.auth.dto.RegisterPasajeroRequest;
import chuckchock_backend.entity.admin.Admin;
import chuckchock_backend.entity.conductores.Conductores;
import chuckchock_backend.entity.usuario.Usuario;
import chuckchock_backend.repository.AdminRepository;
import chuckchock_backend.repository.ConductorRepository;
import chuckchock_backend.repository.UsuarioRepository;
import chuckchock_backend.security.JwtService;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final ConductorRepository conductorRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            ConductorRepository conductorRepository,
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.conductorRepository = conductorRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registrarPasajero(RegisterPasajeroRequest request) {
        Usuario usuario = registerUsuario(request);
        String token = jwtService.generateToken(usuario.getId(), usuario.getEmail(), "ROLE_PASAJERO");
        return new AuthResponse(token, usuario.getId(), usuario.getEmail(), usuario.getUsername(), "ROLE_PASAJERO");
    }

    @Transactional
    public Usuario registerUsuario(RegisterPasajeroRequest request) {
        validarEmailYTelefonoUnicos(request.email(), request.telefono());

        Usuario usuario = new Usuario();
        usuario.setUsername(request.username());
        usuario.setEmail(request.email());
        usuario.setTelefono(request.telefono());
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setBaneado(false);

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public AuthResponse registrarConductor(RegisterConductorRequest request) {
        Conductores conductor = registerConductor(request);
        String token = jwtService.generateToken(conductor.getId(), conductor.getEmail(), "ROLE_CONDUCTOR");
        return new AuthResponse(token, conductor.getId(), conductor.getEmail(), conductor.getUsername(), "ROLE_CONDUCTOR");
    }

    @Transactional
    public Conductores registerConductor(RegisterConductorRequest request) {
        validarEmailYTelefonoUnicos(request.email(), request.telefono());

        Conductores conductor = new Conductores();
        conductor.setUsername(request.username());
        conductor.setEmail(request.email());
        conductor.setTelefono(request.telefono());
        conductor.setPasswordHash(passwordEncoder.encode(request.password()));
        conductor.setBaneado(false);
        conductor.setDisponible(false);
        conductor.setSaldoPendiente(BigDecimal.ZERO);

        return conductorRepository.save(conductor);
    }

    public AuthResponse login(LoginRequest login) {
        String email = login.email();
        String password = login.password();

        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            if (Boolean.TRUE.equals(usuario.getBaneado())) {
                throw new BadCredentialsException("Usuario baneado");
            }
            if (!passwordEncoder.matches(password, usuario.getPasswordHash())) {
                throw new BadCredentialsException("Credenciales inválidas");
            }
            String token = jwtService.generateToken(usuario.getId(), usuario.getEmail(), "ROLE_PASAJERO");
            return new AuthResponse(token, usuario.getId(), usuario.getEmail(), usuario.getUsername(), "ROLE_PASAJERO");
        }

        Optional<Conductores> conductorOpt = conductorRepository.findByEmail(email);
        if (conductorOpt.isPresent()) {
            Conductores conductor = conductorOpt.get();
            if (Boolean.TRUE.equals(conductor.getBaneado())) {
                throw new BadCredentialsException("Conductor baneado");
            }
            if (!passwordEncoder.matches(password, conductor.getPasswordHash())) {
                throw new BadCredentialsException("Credenciales inválidas");
            }
            String token = jwtService.generateToken(conductor.getId(), conductor.getEmail(), "ROLE_CONDUCTOR");
            return new AuthResponse(token, conductor.getId(), conductor.getEmail(), conductor.getUsername(), "ROLE_CONDUCTOR");
        }

        Optional<Admin> adminOpt = adminRepository.findByEmail(email);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            if (!Boolean.TRUE.equals(admin.getActivo())) {
                throw new DisabledException("Admin inactivo");
            }
            if (!passwordEncoder.matches(password, admin.getPasswordHash())) {
                throw new BadCredentialsException("Credenciales inválidas");
            }
            String token = jwtService.generateToken(admin.getId(), admin.getEmail(), "ROLE_ADMIN_" + admin.getRol());
            return new AuthResponse(token, admin.getId(), admin.getEmail(), admin.getEmail(), "ROLE_ADMIN_" + admin.getRol());
        }

        throw new BadCredentialsException("Credenciales inválidas");
    }

    private void validarEmailYTelefonoUnicos(String email, String telefono) {
        if (usuarioRepository.existsByEmail(email)
                || conductorRepository.existsByEmail(email)
                || adminRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email ya registrado");
        }

        if (telefono != null && !telefono.isBlank()) {
            if (usuarioRepository.existsByTelefono(telefono)
                    || conductorRepository.existsByTelefono(telefono)) {
                throw new IllegalArgumentException("Telefono ya registrado");
            }
        }
    }
}
