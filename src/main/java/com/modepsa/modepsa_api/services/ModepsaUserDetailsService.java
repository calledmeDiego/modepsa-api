package com.modepsa.modepsa_api.services;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.repository.UsuarioRepository;


@Service 
public class ModepsaUserDetailsService implements UserDetailsService {
    private final UsuarioRepository usuarioRepository;

    public ModepsaUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        var usuario = usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas."));
        boolean cuentaActiva = usuario.getEstado() == Estado.ACTIVO
                && usuario.getSucursal() != null && usuario.getSucursal().getEstado() == Estado.ACTIVO;
        return User.withUsername(usuario.getCorreo())
                .password(usuario.getPassword())
                .roles(usuario.getRol().name())
                .disabled(!cuentaActiva)
                .build();
    }
}
