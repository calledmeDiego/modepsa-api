package com.modepsa.modepsa_api.dto.inventario;

import java.math.BigDecimal;

import com.modepsa.modepsa_api.models.Inventario;

public record InventarioResponseDTO(
    Long id, Long sucursalId, String sucursalNombre, Long articuloId,
        String codigoArticulo, String articulo, String tipoArticulo, String unidadMedida,
        BigDecimal stockFisico, BigDecimal stockReservado, BigDecimal stockDisponible,
        BigDecimal stockMinimo, boolean alertaStockMinimo
) {
    public static InventarioResponseDTO fromEntity(Inventario inventario) {
        BigDecimal disponible = inventario.getStockFisico().subtract(inventario.getStockReservado());
        return new InventarioResponseDTO(inventario.getId(), inventario.getSucursal().getId(),
                inventario.getSucursal().getNombre(), inventario.getArticulo().getId(),
                inventario.getArticulo().getCodigo(), inventario.getArticulo().getNombre(),
                inventario.getArticulo().getTipo().name(), inventario.getArticulo().getUnidadMedida(),
                inventario.getStockFisico(), inventario.getStockReservado(), disponible,
                inventario.getStockMinimo(), disponible.compareTo(inventario.getStockMinimo()) <= 0);
    }
}
