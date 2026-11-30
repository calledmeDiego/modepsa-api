package com.modepsa.modepsa_api.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.modepsa.modepsa_api.dto.usuario.UsuarioResponseDTO;
import com.modepsa.modepsa_api.dto.auth.AuthResponseDTO;
import com.modepsa.modepsa_api.dto.auth.LoginRequestDTO;
import com.modepsa.modepsa_api.services.AuthService;
import com.modepsa.modepsa_api.services.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UsuarioService usuarioService;

    public AuthController(AuthService authService, UsuarioService usuarioService) {
        this.authService = authService;
        this.usuarioService = usuarioService;
    }


    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> usuarioAutenticado(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(UsuarioResponseDTO.fromEntity(
                usuarioService.buscarUsuarioActivoPorCorreo(jwt.getSubject())));
    }

}
