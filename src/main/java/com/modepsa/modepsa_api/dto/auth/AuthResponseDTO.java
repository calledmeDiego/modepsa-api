package com.modepsa.modepsa_api.dto.auth;

import java.time.Instant;

import com.modepsa.modepsa_api.dto.usuario.UsuarioResponseDTO;

public record AuthResponseDTO(
    String tokenType, String accessToken, long expiresInSeconds,
        Instant expiresAt, UsuarioResponseDTO usuario
) {
    
}
