package com.modepsa.modepsa_api.dto.venta;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record DetalleVentaRequestDTO(
        @NotNull(message = "El artículo es obligatorio") Long articuloId,
        @NotNull(message = "La cantidad es obligatoria")
        @DecimalMin(value = "0.001", message = "La cantidad debe ser mayor a cero")
        @Digits(integer = 11, fraction = 3, message = "La cantidad admite hasta tres decimales") BigDecimal cantidad) {
}
