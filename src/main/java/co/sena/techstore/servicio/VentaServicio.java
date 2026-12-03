package co.sena.techstore.servicio;

import co.sena.techstore.dto.VentaRequest;
import co.sena.techstore.excepcion.NegocioException;
import co.sena.techstore.modelo.*;
import co.sena.techstore.repositorio.ClienteRepositorio;
import co.sena.techstore.repositorio.ProductoRepositorio;
import co.sena.techstore.repositorio.VentaRepositorio;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Logica del modulo de ventas (HU-04 / HU-05).
 * Al vender se descuenta el stock; al anular se devuelve. Todo ocurre en una transaccion:
 * si un producto no tiene stock, no se guarda nada.
 */
@Service
public class VentaServicio {

    private final VentaRepositorio ventas;
    private final ClienteRepositorio clientes;
    private final ProductoRepositorio productos;

    public VentaServicio(VentaRepositorio ventas, ClienteRepositorio clientes, ProductoRepositorio productos) {
        this.ventas = ventas;
        this.clientes = clientes;
        this.productos = productos;
    }

    /** Lista todas las ventas (las mas recientes primero) o las de un cliente. */
    public List<Venta> listar(Long idCliente) {
        return idCliente == null ? ventas.findAllByOrderByFechaDesc()
                : ventas.findByCliente_IdClienteOrderByFechaDesc(idCliente);
    }

    public Venta obtener(Long id) {
        return ventas.findById(id)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "Venta no encontrada"));
    }

    /** Registra la venta, valida stock y lo descuenta. */
    @Transactional
    public Venta registrar(VentaRequest req, Usuario vendedor) {
        Cliente cliente = clientes.findById(req.idCliente())
                .orElseThrow(() -> new NegocioException(HttpStatus.BAD_REQUEST, "El cliente indicado no existe"));

        // Se agrupan cantidades si el mismo producto viene en varias lineas
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        req.items().forEach(i -> cantidades.merge(i.idProducto(), i.cantidad(), Integer::sum));

        Venta venta = new Venta(cliente, vendedor);
        for (Map.Entry<Long, Integer> linea : cantidades.entrySet()) {
            Producto p = productos.findById(linea.getKey())
                    .orElseThrow(() -> new NegocioException(HttpStatus.BAD_REQUEST,
                            "El producto " + linea.getKey() + " no existe"));
            try {
                p.descontarStock(linea.getValue());
            } catch (IllegalStateException e) {
                throw new NegocioException(HttpStatus.CONFLICT, e.getMessage());
            }
            venta.agregar(p, linea.getValue());
        }
        return ventas.save(venta);
    }

    /** Anula una venta completada y devuelve las unidades al inventario. */
    @Transactional
    public Venta anular(Long id) {
        Venta v = obtener(id);
        if (v.getEstado() == EstadoVenta.ANULADA) {
            throw new NegocioException(HttpStatus.CONFLICT, "La venta ya se encuentra anulada");
        }
        v.getDetalles().forEach(d -> d.getProducto().devolverStock(d.getCantidad()));
        v.setEstado(EstadoVenta.ANULADA);
        return ventas.save(v);
    }

    /** Reporte del dia: numero de ventas, unidades y total vendido (sin anuladas). */
    public Map<String, Object> resumenDelDia(LocalDate dia) {
        List<Venta> delDia = ventas.findByEstadoAndFechaBetween(EstadoVenta.COMPLETADA,
                dia.atStartOfDay(), dia.plusDays(1).atStartOfDay());
        BigDecimal total = delDia.stream().map(Venta::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        int unidades = delDia.stream().flatMap(v -> v.getDetalles().stream()).mapToInt(DetalleVenta::getCantidad).sum();
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("fecha", dia.toString());
        r.put("ventas", delDia.size());
        r.put("unidadesVendidas", unidades);
        r.put("totalVendido", total);
        return r;
    }
}
