package co.sena.techstore.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad Producto del inventario (HU-02, HU-06).
 * Encapsula la logica de su propio stock.
 */
@Entity
@Table(name = "productos")
public class Producto {

    /** Umbral a partir del cual se considera stock bajo (regla de negocio HU-06). */
    public static final int STOCK_MINIMO = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProducto;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private Integer stock = 0;

    @ManyToOne
    @JoinColumn(name = "id_categoria")
    private Categoria categoria;

    /** Ruta de la imagen del producto (subida por el administrador). */
    @Column(length = 300)
    private String imagenUrl;

    private LocalDateTime createdAt = LocalDateTime.now();

    /** Indica si el producto debe mostrarse con alerta de stock bajo. */
    public boolean isStockBajo() {
        return stock != null && stock < STOCK_MINIMO;
    }

    /**
     * Descuenta unidades vendidas del inventario.
     *
     * @throws IllegalStateException si no hay unidades suficientes
     */
    public void descontarStock(int cantidad) {
        if (cantidad > stock) {
            throw new IllegalStateException("Stock insuficiente para " + nombre + ": disponibles " + stock);
        }
        stock -= cantidad;
    }

    /** Devuelve unidades al inventario (por ejemplo, al anular una venta). */
    public void devolverStock(int cantidad) {
        stock += cantidad;
    }

    public Long getIdProducto() { return idProducto; }
    public void setIdProducto(Long idProducto) { this.idProducto = idProducto; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
