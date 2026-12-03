package co.sena.techstore.modelo;

/** Estados posibles de una venta. */
public enum EstadoVenta {
    /** Venta registrada y vigente. */
    COMPLETADA,
    /** Venta anulada: las unidades regresaron al inventario. */
    ANULADA
}
