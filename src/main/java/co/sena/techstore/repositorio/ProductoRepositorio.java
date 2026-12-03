package co.sena.techstore.repositorio;

import co.sena.techstore.modelo.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/** Acceso a datos de productos. */
public interface ProductoRepositorio extends JpaRepository<Producto, Long> {
    /** Busqueda por nombre (HU-06: buscar producto). */
    List<Producto> findByNombreContainingIgnoreCaseOrderByNombre(String nombre);
    /** Productos por debajo del stock minimo (HU-06: alerta). */
    List<Producto> findByStockLessThanOrderByStock(Integer stock);
    /** Cantidad de productos asociados a una categoria (para no borrar categorias en uso). */
    long countByCategoria_IdCategoria(Long idCategoria);
}
