package co.sena.techstore.dto;

import jakarta.validation.constraints.*;

/** Datos para registrar o actualizar un cliente. */
public record ClienteRequest(
        @NotBlank(message = "El documento es obligatorio")
        @Pattern(regexp = "^[0-9]{6,12}$", message = "El documento debe tener entre 6 y 12 digitos")
        String documento,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres")
        String nombre,

        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 150)
        String correo,

        @Pattern(regexp = "^$|^[0-9]{7,10}$", message = "El telefono debe tener entre 7 y 10 digitos")
        String telefono
) { }
