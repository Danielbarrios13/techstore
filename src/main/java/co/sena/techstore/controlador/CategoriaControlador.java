package co.sena.techstore.controlador;

import co.sena.techstore.dto.CategoriaRequest;
import co.sena.techstore.modelo.Categoria;
import co.sena.techstore.servicio.CategoriaServicio;
import co.sena.techstore.servicio.PermisoServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * API REST de categorias.
 * Consultar es publico; crear, editar y eliminar exigen rol ADMIN (cabecera X-Usuario-Id).
 */
@Tag(name = "Categorias", description = "Clasificacion de los productos del catalogo")
@RestController
@RequestMapping("/api/categorias")
public class CategoriaControlador {

    private static final String USUARIO = "X-Usuario-Id";

    private final CategoriaServicio servicio;
    private final PermisoServicio permisos;

    public CategoriaControlador(CategoriaServicio servicio, PermisoServicio permisos) {
        this.servicio = servicio;
        this.permisos = permisos;
    }

    @Operation(summary = "Listar categorias", description = "Devuelve todas las categorias ordenadas por nombre")
    @GetMapping
    public List<Categoria> listar() {
        return servicio.listar();
    }

    @Operation(summary = "Consultar una categoria")
    @GetMapping("/{id}")
    public Categoria obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @Operation(summary = "Crear categoria (ADMIN)")
    @PostMapping
    public ResponseEntity<Categoria> crear(@Valid @RequestBody CategoriaRequest req,
                                           @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirAdministrador(idUsuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(req));
    }

    @Operation(summary = "Renombrar categoria (ADMIN)")
    @PutMapping("/{id}")
    public Categoria actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest req,
                                @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirAdministrador(idUsuario);
        return servicio.actualizar(id, req);
    }

    @Operation(summary = "Eliminar categoria (ADMIN)", description = "Solo si no tiene productos asociados")
    @DeleteMapping("/{id}")
    public Map<String, String> eliminar(@PathVariable Long id,
                                        @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirAdministrador(idUsuario);
        servicio.eliminar(id);
        return Map.of("mensaje", "Categoria eliminada correctamente");
    }
}
