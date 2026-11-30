package com.modepsa.modepsa_api.dto.venta;

import java.util.List;

import com.modepsa.modepsa_api.models.enums.MetodoPago;
import com.modepsa.modepsa_api.models.enums.TipoComprobante;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VentaRequestDTO(
        @NotNull(message = "El cliente es obligatorio") Long clienteId,
        @NotNull(message = "El tipo de comprobante es obligatorio") TipoComprobante tipoComprobante,
        @NotNull(message = "El método de pago es obligatorio") MetodoPago metodoPago,
        @NotEmpty(message = "La venta debe incluir al menos un producto") @Size(max = 100)
        List<@Valid DetalleVentaRequestDTO> detalles) {
}
