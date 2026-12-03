package co.sena.techstore.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Venta (HU-04): encabezado con cliente, vendedor, totales y sus lineas de detalle.
 */
@Entity
@Table(name = "ventas")
public class Venta {

    /** Tarifa general de IVA en Colombia. */
    public static final BigDecimal IVA = new BigDecimal("0.19");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idVenta;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_cliente")
    private Cliente cliente;

    /** Usuario (empleado o administrador) que registro la venta. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario")
    private Usuario vendedor;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetalleVenta> detalles = new ArrayList<>();

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal iva = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoVenta estado = EstadoVenta.COMPLETADA;

    private LocalDateTime fecha = LocalDateTime.now();

    protected Venta() { }

    public Venta(Cliente cliente, Usuario vendedor) {
        this.cliente = cliente;
        this.vendedor = vendedor;
    }

    /** Agrega una linea y recalcula los totales. */
    public void agregar(Producto producto, int cantidad) {
        detalles.add(new DetalleVenta(this, producto, cantidad));
        recalcular();
    }

    /** subtotal = suma de lineas; iva = 19 % del subtotal; total = subtotal + iva. */
    private void recalcular() {
        subtotal = detalles.stream().map(DetalleVenta::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        iva = subtotal.multiply(IVA).setScale(2, RoundingMode.HALF_UP);
        total = subtotal.add(iva);
    }

    public Long getIdVenta() { return idVenta; }
    public Cliente getCliente() { return cliente; }
    /** Solo se expone el nombre del vendedor, nunca sus datos de acceso. */
    public String getVendedor() { return vendedor.getNombre(); }
    public List<DetalleVenta> getDetalles() { return detalles; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getIva() { return iva; }
    public BigDecimal getTotal() { return total; }
    public EstadoVenta getEstado() { return estado; }
    public void setEstado(EstadoVenta estado) { this.estado = estado; }
    public LocalDateTime getFecha() { return fecha; }
}
