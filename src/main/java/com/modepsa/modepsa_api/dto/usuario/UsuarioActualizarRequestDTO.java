package com.modepsa.modepsa_api.dto.usuario;


import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.Rol;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioActualizarRequestDTO(
        @NotBlank(message = "Los nombres son obligatorios") @Size(max = 100) String nombres,
        @NotBlank(message = "Los apellidos son obligatorios") @Size(max = 100) String apellidos,
        @NotNull(message = "La edad es obligatoria") @Min(value = 18) @Max(value = 100) Integer edad,
        @NotBlank(message = "El correo electrónico es obligatorio") @Email @Size(max = 150) String correo,
        @Pattern(regexp = "^$|^9\\d{8}$", message = "El celular en Perú debe tener 9 dígitos y empezar con 9")
        @Size(max = 15) String celular,
        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "^(\\d{8}|\\d{11})$", message = "El DNI debe tener 8 dígitos o el RUC 11 dígitos")
        String dni,
        @NotNull(message = "El estado es obligatorio") Estado estado,
        @NotNull(message = "El rol es obligatorio") Rol rol,
        @Size(min = 8, max = 72, message = "La nueva contraseña debe tener entre 8 y 72 caracteres") String password,
        @NotNull(message = "La sucursal es obligatoria") Long sucursalId) {
}

