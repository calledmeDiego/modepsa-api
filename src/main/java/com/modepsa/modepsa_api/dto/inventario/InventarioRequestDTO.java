package com.modepsa.modepsa_api.dto.inventario;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record InventarioRequestDTO(
        @NotNull(message = "La sucursal es obligatoria") Long sucursalId,
        @NotNull(message = "El artículo es obligatorio") Long articuloId,
        @NotNull(message = "El stock físico es obligatorio") @DecimalMin(value = "0.0", message = "El stock físico no puede ser negativo") @Digits(integer = 11, fraction = 3, message = "El stock admite hasta tres decimales") BigDecimal stockFisico,
        @NotNull(message = "El stock mínimo es obligatorio") @DecimalMin(value = "0.0", message = "El stock mínimo no puede ser negativo") 
        @Digits(integer = 11, fraction = 3, message = "El stock admite hasta tres decimales") BigDecimal stockMinimo) {

}
