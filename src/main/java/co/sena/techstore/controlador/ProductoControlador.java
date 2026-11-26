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
 * GET    /api/productos/resumen   -> indicadores del inventario
 * POST   /api/productos/{id}/imagen -> subir foto del producto
 * Crear, editar, eliminar y subir foto exigen rol ADMIN (cabecera X-Usuario-Id).
 * GET    /api/categorias          -> listar categorias
 */
@RestController
@RequestMapping("/api")
public class ProductoControlador {

    private final ProductoServicio servicio;
    private final CategoriaRepositorio categorias;
    private final co.sena.techstore.servicio.ImagenServicio imagenes;
    private final co.sena.techstore.servicio.PermisoServicio permisos;

    /** Cabecera con el id del usuario conectado (la envia el front-end). */
    private static final String USUARIO = "X-Usuario-Id";

    public ProductoControlador(ProductoServicio servicio, CategoriaRepositorio categorias,
                               co.sena.techstore.servicio.ImagenServicio imagenes,
                               co.sena.techstore.servicio.PermisoServicio permisos) {
        this.servicio = servicio;
        this.categorias = categorias;
        this.imagenes = imagenes;
        this.permisos = permisos;
    }

    /** Indicadores del inventario: productos, unidades, valor total y stock bajo. */
    @GetMapping("/productos/resumen")
    public Map<String, Object> resumen() {
        return servicio.resumen();
    }

    /** Sube la foto de un producto (JPG, PNG o WEBP de maximo 3 MB). */
    @PostMapping(value = "/productos/{id}/imagen", consumes = "multipart/form-data")
    public Producto subirImagen(@PathVariable Long id,
                                @RequestParam("archivo") org.springframework.web.multipart.MultipartFile archivo,
                                @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirAdministrador(idUsuario);
        servicio.obtener(id);
        return servicio.cambiarImagen(id, imagenes.guardar(archivo));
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
    public ResponseEntity<Producto> crear(@Valid @RequestBody ProductoRequest req,
                                          @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirAdministrador(idUsuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(req));
    }

    @PutMapping("/productos/{id}")
    public Producto actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest req,
                               @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirAdministrador(idUsuario);
        return servicio.actualizar(id, req);
    }

    @DeleteMapping("/productos/{id}")
    public Map<String, String> eliminar(@PathVariable Long id,
                                        @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirAdministrador(idUsuario);
        servicio.eliminar(id);
        return Map.of("mensaje", "Producto eliminado correctamente");
    }

    @GetMapping("/categorias")
    public List<Categoria> listarCategorias() {
        return categorias.findAll();
    }
}
