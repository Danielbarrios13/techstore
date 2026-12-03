package co.sena.techstore.repositorio;

import co.sena.techstore.modelo.EstadoVenta;
import co.sena.techstore.modelo.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

/** Acceso a datos de ventas. */
public interface VentaRepositorio extends JpaRepository<Venta, Long> {
    List<Venta> findAllByOrderByFechaDesc();
    List<Venta> findByCliente_IdClienteOrderByFechaDesc(Long idCliente);
    List<Venta> findByEstadoAndFechaBetween(EstadoVenta estado, LocalDateTime desde, LocalDateTime hasta);
    boolean existsByCliente_IdCliente(Long idCliente);
}
