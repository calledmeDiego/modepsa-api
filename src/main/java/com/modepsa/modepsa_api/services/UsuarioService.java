package com.modepsa.modepsa_api.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.modepsa.modepsa_api.dto.usuario.UsuarioActualizarRequestDTO;
import com.modepsa.modepsa_api.dto.usuario.UsuarioRequestDTO;
import com.modepsa.modepsa_api.dto.usuario.UsuarioResponseDTO;
import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.Rol;
import com.modepsa.modepsa_api.models.Sucursal;
import com.modepsa.modepsa_api.models.Usuario;
import com.modepsa.modepsa_api.repository.SucursalRepository;
import com.modepsa.modepsa_api.repository.UsuarioRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioService {
    private final UsuarioRepository usuarioRepositorio;
    private final SucursalRepository sucursalRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, SucursalRepository sucursalRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepositorio = usuarioRepository;
        this.sucursalRepository = sucursalRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarUsuarios() {
        return usuarioRepositorio.findAll().stream().map(UsuarioResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtenerUsuarioPorId(Long id) {
        return UsuarioResponseDTO.fromEntity(buscarUsuario(id));
    }

    public UsuarioResponseDTO guardarUsuario(UsuarioRequestDTO usuarioDatos) {

        String correo = usuarioDatos.correo().trim();
        String dni = usuarioDatos.dni().trim();
        String celular = limpiar(usuarioDatos.celular());
        if (usuarioRepositorio.existsByDniIgnoreCase(dni) || usuarioRepositorio.existsByCorreoIgnoreCase(correo)
                || (celular != null && usuarioRepositorio.existsByCelularIgnoreCase(celular))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un usuario con ese DNI, correo o celular.");
        }
        validarContrasenaNueva(usuarioDatos.password());

        Usuario user = new Usuario();

        user.setPassword(passwordEncoder.encode(usuarioDatos.password()));

        copiarDatos(usuarioDatos.nombres(), usuarioDatos.apellidos(), usuarioDatos.edad(), correo,
                usuarioDatos.celular(), dni,
                usuarioDatos.estado(), usuarioDatos.rol(), usuarioDatos.sucursalId(), user);

        return UsuarioResponseDTO.fromEntity(usuarioRepositorio.save(user));
    }

    public UsuarioResponseDTO actualizarUsuario(Long id, UsuarioActualizarRequestDTO usuarioDatos) {
        Usuario usuario = buscarUsuario(id);
        String correo = usuarioDatos.correo().trim();
        String dni = usuarioDatos.dni().trim();
        String celular = limpiar(usuarioDatos.celular());

        if (usuarioRepositorio.existsByCorreoIgnoreCaseAndIdNot(correo, id)
                || usuarioRepositorio.existsByDniIgnoreCaseAndIdNot(dni, id)
                || (celular != null && usuarioRepositorio.existsByCelularIgnoreCaseAndIdNot(celular, id))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un usuario con ese DNI, correo o celular.");
        }

        if (usuarioDatos.password() != null && !usuarioDatos.password().isBlank()) {
            String password = usuarioDatos.password();
            if (!password.equals(usuario.getPassword()) && parceHashBcrypt(password)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Escribe una contraseña nueva.");
            }
            if (!password.equals(usuario.getPassword())) {
                validarContrasenaNueva(password);
                usuario.setPassword(passwordEncoder.encode(password));
            }
        }
        copiarDatos(usuarioDatos.nombres(), usuarioDatos.apellidos(), usuarioDatos.edad(), correo,
                usuarioDatos.celular(), dni,
                usuarioDatos.estado(), usuarioDatos.rol(),usuarioDatos.sucursalId(), usuario);

        return UsuarioResponseDTO.fromEntity(usuarioRepositorio.save(usuario));
    }

    public void eliminarUsuario(Long id) {
        buscarUsuario(id).setEstado(Estado.INACTIVO);
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no existe."));
    }

    private void validarContrasenaNueva(String password) {
        if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña debe ocupar como máximo 20 carácteres.");
        }
        if (parceHashBcrypt(password)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Ingrese una nueva contraseña en texto de entrada.");
        }
    }

    @Transactional(readOnly = true)
    public Usuario buscarUsuarioActivoPorCorreo(String correo) {
        Usuario usuario = usuarioRepositorio.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no existe."));
        if (usuario.getEstado() != Estado.ACTIVO) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no existe.");
        }
        return usuario;
    }

    private boolean parceHashBcrypt(String password) {
        return password != null && password.matches("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");
    }

    private void copiarDatos(String nombres, String apellidos, Integer edad, String correo, String celular,
            String dni, Estado estado, Rol rol, Long sucursalId, Usuario user) {

        Sucursal sucursal = sucursalRepository.findById(sucursalId)
                .filter(s -> s.getEstado() == Estado.ACTIVO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La sucursal no existe o está inactiva."));
        user.setNombres(nombres.trim());
        user.setApellidos(apellidos.trim());
        user.setCelular(limpiar(celular));
        user.setCorreo(correo.trim());
        user.setDni(dni.trim());
        user.setEdad(edad);
        user.setEstado(estado);
        user.setRol(rol);
        user.setSucursal(sucursal);
    }

    // El celular es opcional: puede llegar vacío o nulo y se guarda como null
    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

}
