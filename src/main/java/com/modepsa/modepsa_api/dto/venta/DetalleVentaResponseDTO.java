package com.modepsa.modepsa_api.dto.venta;

import java.math.BigDecimal;

import com.modepsa.modepsa_api.models.DetalleVenta;

public record DetalleVentaResponseDTO(Long id, Long articuloId, String codigoArticulo, String articulo,
        String unidadMedida, BigDecimal cantidad, BigDecimal cantidadDespachada,
        BigDecimal cantidadPendienteDespacho, BigDecimal precioUnitario, BigDecimal subtotal) {
    public static DetalleVentaResponseDTO fromEntity(DetalleVenta detalle) {
        BigDecimal pendiente = detalle.getCantidad().subtract(detalle.getCantidadDespachada())
                .subtract(detalle.getCantidadAsignadaDespacho());
        return new DetalleVentaResponseDTO(detalle.getId(), detalle.getArticulo().getId(),
                detalle.getArticulo().getCodigo(), detalle.getArticulo().getNombre(),
                detalle.getArticulo().getUnidadMedida(), detalle.getCantidad(), detalle.getCantidadDespachada(),
                pendiente, detalle.getPrecioUnitario(), detalle.getSubtotal());
    }
}
