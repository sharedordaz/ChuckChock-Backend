package chuckchock_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import chuckchock_backend.auth.dto.AuthResponse;
import chuckchock_backend.auth.dto.LoginRequest;
import chuckchock_backend.auth.dto.RegisterPasajeroRequest;
import chuckchock_backend.entity.usuario.Usuario;
import chuckchock_backend.repository.AdminRepository;
import chuckchock_backend.repository.ConductorRepository;
import chuckchock_backend.repository.UsuarioRepository;
import chuckchock_backend.security.JwtService;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest {

    private UsuarioRepository usuarioRepository;
    private ConductorRepository conductorRepository;
    private AdminRepository adminRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        usuarioRepository = mock(UsuarioRepository.class);
        conductorRepository = mock(ConductorRepository.class);
        adminRepository = mock(AdminRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        jwtService = mock(JwtService.class);
        authService = new AuthService(usuarioRepository, conductorRepository, adminRepository,
                passwordEncoder, jwtService);
    }

    @Test
    void loginExitoso() {
        Usuario usuario = new Usuario();
        usuario.setId(UUID.randomUUID());
        usuario.setUsername("ana");
        usuario.setEmail("ana@example.com");
        usuario.setPasswordHash(passwordEncoder.encode("secreta123"));
        usuario.setBaneado(false);

        when(usuarioRepository.findByEmail("ana@example.com")).thenReturn(Optional.of(usuario));
        when(jwtService.generateToken(usuario.getId(), usuario.getEmail(), "ROLE_PASAJERO"))
                .thenReturn("token-valido");

        AuthResponse response = authService.login(new LoginRequest("ana@example.com", "secreta123"));

        assertEquals("token-valido", response.token());
        assertEquals("ROLE_PASAJERO", response.role());
    }

    @Test
    void rechazaUsuarioBaneado() {
        Usuario usuario = new Usuario();
        usuario.setEmail("baneado@example.com");
        usuario.setPasswordHash(passwordEncoder.encode("secreta123"));
        usuario.setBaneado(true);

        when(usuarioRepository.findByEmail("baneado@example.com")).thenReturn(Optional.of(usuario));

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("baneado@example.com", "secreta123")));
    }

    @Test
    void rechazaPasswordIncorrecta() {
        Usuario usuario = new Usuario();
        usuario.setEmail("ana@example.com");
        usuario.setPasswordHash(passwordEncoder.encode("correcta123"));
        usuario.setBaneado(false);

        when(usuarioRepository.findByEmail("ana@example.com")).thenReturn(Optional.of(usuario));

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("ana@example.com", "incorrecta")));
    }

    @Test
    void rechazaEmailDuplicadoEntreTablas() {
        when(usuarioRepository.existsByEmail("duplicado@example.com")).thenReturn(false);
        when(conductorRepository.existsByEmail("duplicado@example.com")).thenReturn(true);

        RegisterPasajeroRequest request = new RegisterPasajeroRequest(
                "ana", "duplicado@example.com", "3001234567", "secreta123");

        assertThrows(IllegalArgumentException.class,
                () -> authService.registrarPasajero(request));
    }
}
