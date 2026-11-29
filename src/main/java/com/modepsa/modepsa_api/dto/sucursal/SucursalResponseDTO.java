package com.modepsa.modepsa_api.dto.sucursal;

import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.Sucursal;

public record SucursalResponseDTO(
    Long id, String codigo, String nombre, String direccion, Estado estado  
) {
    public static SucursalResponseDTO fromEntity(Sucursal sucursal) {
        return new SucursalResponseDTO(sucursal.getId(), sucursal.getCodigo(), sucursal.getNombre(),
                sucursal.getDireccion(), sucursal.getEstado());
    }
}
