package com.modepsa.modepsa_api.console;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.Rol;
import com.modepsa.modepsa_api.models.Sucursal;
import com.modepsa.modepsa_api.models.Usuario;
import com.modepsa.modepsa_api.repository.SucursalRepository;
import com.modepsa.modepsa_api.repository.UsuarioRepository;
import com.modepsa.modepsa_api.services.UsuarioService;

@Component
@Order(1)
public class BootstrapAdmin implements CommandLineRunner {
    private final UsuarioRepository usuarioRepository;
    private final SucursalRepository sucursalRepository;
    private final PasswordEncoder passwordEncoder;
    private final String correo;
    private final String password;

    public BootstrapAdmin(UsuarioRepository usuarioRepository, SucursalRepository sucursalRepository,
            PasswordEncoder passwordEncoder,
            @Value("${modepsa.bootstrap.admin-email:}") String correo,
            @Value("${modepsa.bootstrap.admin-password:}") String password) {
        this.usuarioRepository = usuarioRepository;
        this.sucursalRepository = sucursalRepository;
        this.passwordEncoder = passwordEncoder;
        this.correo = correo;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        for (Usuario usuario : usuarioRepository.findAll()) {
            String storedPassword = usuario.getPassword();
            if (storedPassword != null && !parceHashBcrypt(storedPassword)) {
                usuario.setPassword(passwordEncoder.encode(storedPassword));
            }
        }
        if (correo.isBlank() || password.isBlank()) {
            return;
        }

        var existente = usuarioRepository.findByCorreoIgnoreCase(correo.trim());

        if (existente.isPresent()) {
            if (existente.get().getRol() == Rol.ADMINISTRADOR) {
                return; 
            }
            throw new IllegalStateException(
                    "El correo configurado ya pertenece a una cuenta que no es administradora.");
        }

        if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                    "La contraseña inicial de administrador supera el límite de 72 bytes de BCrypt.");
        }

        Sucursal principal = sucursalRepository.findAll().stream()
        .filter(sucursal -> sucursal.getEstado() == Estado.ACTIVO)
        .findFirst()
        .orElseGet(() -> {
            Sucursal nueva = new Sucursal();
            nueva.setCodigo("CENTRAL");
            nueva.setNombre("Sucursal principal");
            return sucursalRepository.save(nueva);
        });

        Usuario admin = new Usuario();
        admin.setNombres("Administrador");
        admin.setApellidos("Inicial");
        admin.setEdad(18);
        admin.setCorreo(correo.trim());
        admin.setEstado(Estado.ACTIVO);
        admin.setRol(Rol.ADMINISTRADOR);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setSucursal(principal);

        usuarioRepository.save(admin);
    }

    private boolean parceHashBcrypt(String password) {
        return password.matches("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");
    }
}
