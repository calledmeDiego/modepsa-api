package com.modepsa.modepsa_api.services;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.modepsa.modepsa_api.dto.usuario.UsuarioResponseDTO;

import com.modepsa.modepsa_api.dto.auth.AuthResponseDTO;
import com.modepsa.modepsa_api.dto.auth.LoginRequestDTO;
import com.modepsa.modepsa_api.models.Usuario;


@Service 
public class AuthService {
    private static final long TOKEN_TTL_SECONDS = 15 * 60;

    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final UsuarioService usuarioService;

    public AuthService(AuthenticationManager authenticationManager, JwtEncoder jwtEncoder,
            UsuarioService usuarioService) {
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
        this.usuarioService = usuarioService;
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        String correo = request.correo().trim();
        if (request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña inválidos.");
        }
        try {
            authenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(correo,
                    request.password()));
        } catch (org.springframework.security.core.AuthenticationException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña inválidos.");
        }

        Usuario usuario = usuarioService.buscarUsuarioActivoPorCorreo(correo);
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plusSeconds(TOKEN_TTL_SECONDS);
        JwtClaimsSet.Builder claimsBuilder = JwtClaimsSet.builder()
                .issuer("modepsa-api")
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .subject(usuario.getCorreo())
                .claim("userId", usuario.getId())
                .claim("roles", List.of(usuario.getRol().name()));
        if (usuario.getSucursal() != null) {
            claimsBuilder.claim("sucursalId", usuario.getSucursal().getId());
        }
        JwtClaimsSet claims = claimsBuilder.build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).type("JWT").build(), claims)).getTokenValue();
        return new AuthResponseDTO("Bearer", token, TOKEN_TTL_SECONDS, expiresAt,UsuarioResponseDTO.fromEntity(usuario));
    }
}
