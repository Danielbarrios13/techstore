package co.sena.techstore.servicio;

import co.sena.techstore.dto.ProductoRequest;
import co.sena.techstore.excepcion.NegocioException;
import co.sena.techstore.modelo.Categoria;
import co.sena.techstore.modelo.Producto;
import co.sena.techstore.repositorio.CategoriaRepositorio;
import co.sena.techstore.repositorio.ProductoRepositorio;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

/** Logica del modulo de inventario: CRUD de productos, busqueda y stock bajo (HU-02, HU-06). */
@Service
public class ProductoServicio {

    private final ProductoRepositorio productos;
    private final CategoriaRepositorio categorias;

    public ProductoServicio(ProductoRepositorio productos, CategoriaRepositorio categorias) {
        this.productos = productos;
        this.categorias = categorias;
    }

    /** Lista todos los productos o los filtra por nombre si se envia texto de busqueda. */
    public List<Producto> listar(String buscar) {
        if (buscar == null || buscar.isBlank()) {
            return productos.findAll();
        }
        return productos.findByNombreContainingIgnoreCaseOrderByNombre(buscar.trim());
    }

    public Producto obtener(Long id) {
        return productos.findById(id)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    public List<Producto> stockBajo() {
        return productos.findByStockLessThanOrderByStock(Producto.STOCK_MINIMO);
    }

    public Producto crear(ProductoRequest req) {
        Producto p = new Producto();
        aplicar(p, req);
        return productos.save(p);
    }

    public Producto actualizar(Long id, ProductoRequest req) {
        Producto p = obtener(id);
        aplicar(p, req);
        return productos.save(p);
    }

    /** Asigna la imagen subida a un producto existente. */
    public Producto cambiarImagen(Long id, String url) {
        Producto p = obtener(id);
        p.setImagenUrl(url);
        return productos.save(p);
    }

    /** Indicadores del inventario para el panel de administracion. */
    public java.util.Map<String, Object> resumen() {
        List<Producto> todos = productos.findAll();
        java.math.BigDecimal valor = todos.stream()
                .map(p -> p.getPrecio().multiply(java.math.BigDecimal.valueOf(p.getStock())))
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        return java.util.Map.of(
                "productos", todos.size(),
                "unidades", todos.stream().mapToInt(Producto::getStock).sum(),
                "valorInventario", valor,
                "stockBajo", todos.stream().filter(Producto::isStockBajo).count());
    }

    public void eliminar(Long id) {
        productos.delete(obtener(id));
    }

    /** Copia los datos validados del formulario a la entidad. */
    private void aplicar(Producto p, ProductoRequest req) {
        Categoria c = categorias.findById(req.idCategoria())
                .orElseThrow(() -> new NegocioException(HttpStatus.BAD_REQUEST, "La categoria seleccionada no existe"));
        p.setNombre(req.nombre().trim());
        p.setDescripcion(req.descripcion() == null ? null : req.descripcion().trim());
        p.setPrecio(req.precio());
        p.setStock(req.stock());
        p.setCategoria(c);
    }
}
