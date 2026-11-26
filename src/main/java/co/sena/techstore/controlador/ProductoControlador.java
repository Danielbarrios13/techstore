package co.sena.techstore.controlador;

import co.sena.techstore.dto.ProductoRequest;
import co.sena.techstore.modelo.Categoria;
import co.sena.techstore.modelo.Producto;
import co.sena.techstore.repositorio.CategoriaRepositorio;
import co.sena.techstore.servicio.ProductoServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * API REST del modulo de inventario.
 * GET    /api/productos?buscar=   -> listar / buscar
 * GET    /api/productos/{id}      -> consultar uno
 * GET    /api/productos/stock-bajo-> productos con menos de 5 unidades
 * POST   /api/productos           -> crear
 * PUT    /api/productos/{id}      -> actualizar
 * DELETE /api/productos/{id}      -> eliminar
 * GET    /api/categorias          -> listar categorias
 */
@RestController
@RequestMapping("/api")
public class ProductoControlador {

    private final ProductoServicio servicio;
    private final CategoriaRepositorio categorias;

    public ProductoControlador(ProductoServicio servicio, CategoriaRepositorio categorias) {
        this.servicio = servicio;
        this.categorias = categorias;
    }

    @GetMapping("/productos")
    public List<Producto> listar(@RequestParam(required = false) String buscar) {
        return servicio.listar(buscar);
    }

    @GetMapping("/productos/stock-bajo")
    public List<Producto> stockBajo() {
        return servicio.stockBajo();
    }

    @GetMapping("/productos/{id}")
    public Producto obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping("/productos")
    public ResponseEntity<Producto> crear(@Valid @RequestBody ProductoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(req));
    }

    @PutMapping("/productos/{id}")
    public Producto actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest req) {
        return servicio.actualizar(id, req);
    }

    @DeleteMapping("/productos/{id}")
    public Map<String, String> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return Map.of("mensaje", "Producto eliminado correctamente");
    }

    @GetMapping("/categorias")
    public List<Categoria> listarCategorias() {
        return categorias.findAll();
    }
}
