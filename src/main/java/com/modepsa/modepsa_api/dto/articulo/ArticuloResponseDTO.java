package com.modepsa.modepsa_api.dto.articulo;

import java.math.BigDecimal;

import com.modepsa.modepsa_api.models.Articulo;
import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.enums.TipoArticulo;

public record ArticuloResponseDTO(
    Long id, String codigo, String nombre, String descripcion,
        TipoArticulo tipo, String unidadMedida, BigDecimal precioUnitario, Estado estado
) {
    public static ArticuloResponseDTO fromEntity(Articulo articulo) {
        return new ArticuloResponseDTO(articulo.getId(), articulo.getCodigo(), articulo.getNombre(),
                articulo.getDescripcion(), articulo.getTipo(), articulo.getUnidadMedida(),
                articulo.getPrecioUnitario(), articulo.getEstado());
    }
}
