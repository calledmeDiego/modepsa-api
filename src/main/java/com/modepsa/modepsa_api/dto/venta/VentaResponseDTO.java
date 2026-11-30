package com.modepsa.modepsa_api.dto.venta;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.modepsa.modepsa_api.models.enums.EstadoVenta;
import com.modepsa.modepsa_api.models.enums.MetodoPago;
import com.modepsa.modepsa_api.models.enums.TipoComprobante;
import com.modepsa.modepsa_api.models.Venta;

public record VentaResponseDTO(Long id, Long clienteId, String clienteDocumento, String clienteNombre,
        Long vendedorId, String vendedorCorreo, Long sucursalId, String sucursalNombre,
        TipoComprobante tipoComprobante, MetodoPago metodoPago, EstadoVenta estado,
        BigDecimal total, Instant fechaHora, List<DetalleVentaResponseDTO> detalles) {
    public static VentaResponseDTO fromEntity(Venta venta) {
        String nombreCliente = venta.getCliente().getTipoDocumento().name().equals("RUC")
                ? venta.getCliente().getRazonSocial()
                : (venta.getCliente().getNombres() + " " + venta.getCliente().getApellidos()).trim();
        return new VentaResponseDTO(venta.getId(), venta.getCliente().getId(),
                venta.getCliente().getNumeroDocumento(), nombreCliente, venta.getVendedor().getId(),
                venta.getVendedor().getCorreo(), venta.getSucursal().getId(), venta.getSucursal().getNombre(),
                venta.getTipoComprobante(), venta.getMetodoPago(), venta.getEstado(), venta.getTotal(),
                venta.getFechaHora(), venta.getDetalles().stream().map(DetalleVentaResponseDTO::fromEntity).toList());
    }
}
