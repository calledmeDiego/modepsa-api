package com.modepsa.modepsa_api.dto.inventario;

import java.math.BigDecimal;

import com.modepsa.modepsa_api.models.enums.TipoMovimientoInventario;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import jakarta.validation.constraints.Size;

public record MovimientoInventarioRequestDTO(

        @NotNull(message = "El tipo de movimiento es obligatorio") 
        TipoMovimientoInventario tipo,
        @NotNull(message = "La cantidad es obligatoria") @DecimalMin(value = "0.001", message = "La cantidad debe ser mayor a cero") @Digits(integer = 11, fraction = 3, message = "La cantidad admite hasta tres decimales") 
        BigDecimal cantidad,
        @NotBlank(message = "El motivo es obligatorio") @Size(max = 250) 
        String motivo) {

}
