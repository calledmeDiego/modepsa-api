package com.modepsa.modepsa_api.dto.inventario;

import java.math.BigDecimal;
import java.time.Instant;

import com.modepsa.modepsa_api.models.MovimientoInventario;
import com.modepsa.modepsa_api.models.enums.TipoMovimientoInventario;

public record MovimientoInventarioResponseDTO(
    Long id, Long inventarioId, TipoMovimientoInventario tipo,
        BigDecimal cantidad, BigDecimal stockFisicoAnterior, BigDecimal stockFisicoNuevo,
        BigDecimal stockReservadoAnterior, BigDecimal stockReservadoNuevo, String motivo,
        Instant fechaHora, Long usuarioId, String correoUsuario
) {
    public static MovimientoInventarioResponseDTO fromEntity(MovimientoInventario movimiento) {
        return new MovimientoInventarioResponseDTO(movimiento.getId(), movimiento.getInventario().getId(),
                movimiento.getTipo(), movimiento.getCantidad(), movimiento.getStockFisicoAnterior(),
                movimiento.getStockFisicoNuevo(), movimiento.getStockReservadoAnterior(),
                movimiento.getStockReservadoNuevo(), movimiento.getMotivo(), movimiento.getFechaHora(),
                movimiento.getUsuario().getId(), movimiento.getUsuario().getCorreo());
    }
}
