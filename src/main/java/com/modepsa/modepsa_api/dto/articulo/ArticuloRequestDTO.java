package com.modepsa.modepsa_api.dto.articulo;

import java.math.BigDecimal;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ArticuloRequestDTO(

        @NotBlank(message = "El código es obligatorio") @Pattern(regexp = "^[A-Za-z0-9._-]{1,30}$", message = "El código contiene caracteres no permitidos") String codigo,
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 120) String nombre,
        @Size(max = 500) String descripcion,
        @NotBlank(message = "La unidad de medida es obligatoria") @Size(max = 30) String unidadMedida,
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a cero") @Digits(integer = 10, fraction = 2, message = "El precio admite hasta dos decimales") BigDecimal precioUnitario) {

    @AssertTrue(message = "El producto terminado requiere un precio unitario mayor a cero.")
    public boolean isPrecioValidoParaProducto() {
        return precioUnitario == null || precioUnitario.signum() > 0;
    }
    
}
