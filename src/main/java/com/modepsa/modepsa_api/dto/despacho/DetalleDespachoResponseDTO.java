package com.modepsa.modepsa_api.dto.despacho;

import java.math.BigDecimal;

import com.modepsa.modepsa_api.models.DetalleDespacho;

public record DetalleDespachoResponseDTO(Long id, Long detalleVentaId, Long articuloId,
        String codigoArticulo, String articulo, BigDecimal cantidad) {
    public static DetalleDespachoResponseDTO fromEntity(DetalleDespacho detalle) {
        var articulo = detalle.getDetalleVenta().getArticulo();
        return new DetalleDespachoResponseDTO(detalle.getId(), detalle.getDetalleVenta().getId(), articulo.getId(),
                articulo.getCodigo(), articulo.getNombre(), detalle.getCantidad());
    }
}
