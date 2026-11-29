package com.modepsa.modepsa_api.dto.usuario;

import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.Rol;
import com.modepsa.modepsa_api.models.Usuario;

public record UsuarioResponseDTO(
        Long id,
        String nombres,
        String apellidos,
        Integer edad,
        String correo,
        String celular,
        String dni,
        Estado estado,
        Rol rol
        // Long sucursalId,
        // String sucursalNombre
        ) {
    public static UsuarioResponseDTO fromEntity(Usuario usuario) {
        return new UsuarioResponseDTO(usuario.getId(), usuario.getNombres(), usuario.getApellidos(), usuario.getEdad(),
                usuario.getCorreo(), usuario.getCelular(), usuario.getDni(), usuario.getEstado(), usuario.getRol()

                
                // usuario.getSucursal() == null ? null : usuario.getSucursal().getId(),
                // usuario.getSucursal() == null ? null : usuario.getSucursal().getNombre()
                );
    }
}
