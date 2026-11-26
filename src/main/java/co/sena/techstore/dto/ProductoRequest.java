package co.sena.techstore.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/** Datos para crear o editar un producto, con validaciones de negocio. */
public record ProductoRequest(
        @NotBlank(message = "El nombre del producto es obligatorio")
        @Size(min = 2, max = 150, message = "El nombre debe tener entre 2 y 150 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9ÁÉÍÓÚáéíóúÑñ .,\\-/()\"]+$", message = "El nombre contiene caracteres especiales no permitidos")
        String nombre,

        @Size(max = 500, message = "La descripcion no puede superar 500 caracteres")
        String descripcion,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
        @Digits(integer = 10, fraction = 2, message = "El precio admite maximo 10 enteros y 2 decimales")
        BigDecimal precio,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        @Max(value = 100000, message = "El stock no puede superar 100000 unidades")
        Integer stock,

        @NotNull(message = "La categoria es obligatoria")
        Long idCategoria
) { }
