package com.modepsa.modepsa_api.dto.transporte;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record TransporteRequestDTO(
    
        @NotBlank(message = "La placa es obligatoria")
        @Pattern(regexp = "^[A-Za-z0-9-]{5,12}$", message = "La placa debe tener entre 5 y 12 caracteres alfanuméricos")
        String placa,
        @NotBlank(message = "El tipo de transporte es obligatorio") 
        @Size(max = 60) String tipo
) {
    
}
