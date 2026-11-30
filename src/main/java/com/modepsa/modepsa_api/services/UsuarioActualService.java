package com.modepsa.modepsa_api.services;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.modepsa.modepsa_api.models.Usuario;

@Service 
public class UsuarioActualService {
    private final UsuarioService usuarioService;

    public UsuarioActualService(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public Usuario obtener() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("No hay un usuario autenticado en esta solicitud.");
        }
        return usuarioService.buscarUsuarioActivoPorCorreo(authentication.getName());
    }
}
