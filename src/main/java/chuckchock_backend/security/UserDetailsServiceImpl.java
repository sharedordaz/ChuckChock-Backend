package chuckchock_backend.security;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import chuckchock_backend.common.enums.AdminRol;
import chuckchock_backend.entity.admin.Admin;
import chuckchock_backend.entity.conductores.Conductores;
import chuckchock_backend.entity.usuario.Usuario;
import chuckchock_backend.repository.AdminRepository;
import chuckchock_backend.repository.ConductorRepository;
import chuckchock_backend.repository.UsuarioRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final ConductorRepository conductorRepository;
    private final AdminRepository adminRepository;

    public UserDetailsServiceImpl(
            UsuarioRepository usuarioRepository,
            ConductorRepository conductorRepository,
            AdminRepository adminRepository) {
        this.usuarioRepository = usuarioRepository;
        this.conductorRepository = conductorRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            return new CustomUserDetails(
                    usuario.getId(),
                    usuario.getEmail(),
                    usuario.getPasswordHash(),
                    "ROLE_PASAJERO",
                    !Boolean.TRUE.equals(usuario.getBaneado()));
        }

        Optional<Conductores> conductorOpt = conductorRepository.findByEmail(email);
        if (conductorOpt.isPresent()) {
            Conductores conductor = conductorOpt.get();
            return new CustomUserDetails(
                    conductor.getId(),
                    conductor.getEmail(),
                    conductor.getPasswordHash(),
                    "ROLE_CONDUCTOR",
                    !Boolean.TRUE.equals(conductor.getBaneado()));
        }

        Optional<Admin> adminOpt = adminRepository.findByEmail(email);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            String role = "ROLE_ADMIN_" + AdminRol.valueOf(admin.getRol()).name();
            return new CustomUserDetails(
                    admin.getId(),
                    admin.getEmail(),
                    admin.getPasswordHash(),
                    role,
                    Boolean.TRUE.equals(admin.getActivo()));
        }

        throw new UsernameNotFoundException("Usuario no encontrado");
    }

    public CustomUserDetails loadByRoleAndId(String role, UUID id) {
        if ("ROLE_PASAJERO".equals(role)) {
            Usuario usuario = usuarioRepository.findById(id)
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
            return new CustomUserDetails(
                    usuario.getId(),
                    usuario.getEmail(),
                    usuario.getPasswordHash(),
                    role,
                    !Boolean.TRUE.equals(usuario.getBaneado()));
        }

        if ("ROLE_CONDUCTOR".equals(role)) {
            Conductores conductor = conductorRepository.findById(id)
                    .orElseThrow(() -> new UsernameNotFoundException("Conductor no encontrado"));
            return new CustomUserDetails(
                    conductor.getId(),
                    conductor.getEmail(),
                    conductor.getPasswordHash(),
                    role,
                    !Boolean.TRUE.equals(conductor.getBaneado()));
        }

        if (role != null && role.startsWith("ROLE_ADMIN_")) {
            Admin admin = adminRepository.findById(id)
                    .orElseThrow(() -> new UsernameNotFoundException("Admin no encontrado"));
            return new CustomUserDetails(
                    admin.getId(),
                    admin.getEmail(),
                    admin.getPasswordHash(),
                    "ROLE_ADMIN_" + AdminRol.valueOf(admin.getRol()).name(),
                    Boolean.TRUE.equals(admin.getActivo()));
        }

        throw new UsernameNotFoundException("Rol desconocido");
    }
}
