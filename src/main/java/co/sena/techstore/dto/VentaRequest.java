package co.sena.techstore.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

/**
 * Datos para registrar una venta: el cliente y los productos con su cantidad.
 *
 * @param idCliente cliente al que se le vende
 * @param items     lineas de la venta (al menos una)
 */
public record VentaRequest(
        @NotNull(message = "El cliente es obligatorio")
        Long idCliente,

        @NotEmpty(message = "La venta debe tener al menos un producto")
        List<@Valid Item> items
) {
    /** Producto y cantidad de una linea. */
    public record Item(
            @NotNull(message = "El producto es obligatorio")
            Long idProducto,

            @NotNull(message = "La cantidad es obligatoria")
            @Min(value = 1, message = "La cantidad minima es 1")
            @Max(value = 100, message = "La cantidad maxima por producto es 100")
            Integer cantidad
    ) { }
}
