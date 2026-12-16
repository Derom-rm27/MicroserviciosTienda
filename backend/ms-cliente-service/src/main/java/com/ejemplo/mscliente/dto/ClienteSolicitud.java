package com.ejemplo.mscliente.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteSolicitud(
        @NotBlank @Pattern(regexp = "[0-9]{8}") String dni,
        @NotBlank @Size(max = 100) String nombres,
        @NotBlank @Size(max = 100) String apellidos,
        @Size(max = 30) String telefono,
        @Email @Size(max = 254) String correo,
        @Size(max = 255) String direccion) {
}
