package co.sena.techstore.controlador;

import co.sena.techstore.dto.ClienteRequest;
import co.sena.techstore.modelo.Cliente;
import co.sena.techstore.servicio.ClienteServicio;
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
 * API REST de clientes (HU-03).
 * Todas las operaciones exigen sesion iniciada; eliminar exige rol ADMIN.
 */
@Tag(name = "Clientes", description = "Registro y consulta de clientes")
@RestController
@RequestMapping("/api/clientes")
public class ClienteControlador {

    private static final String USUARIO = "X-Usuario-Id";

    private final ClienteServicio servicio;
    private final PermisoServicio permisos;

    public ClienteControlador(ClienteServicio servicio, PermisoServicio permisos) {
        this.servicio = servicio;
        this.permisos = permisos;
    }

    @Operation(summary = "Listar o buscar clientes", description = "Filtra por nombre o documento con ?buscar=")
    @GetMapping
    public List<Cliente> listar(@RequestParam(required = false) String buscar,
                                @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirSesion(idUsuario);
        return servicio.listar(buscar);
    }

    @Operation(summary = "Consultar un cliente")
    @GetMapping("/{id}")
    public Cliente obtener(@PathVariable Long id,
                           @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirSesion(idUsuario);
        return servicio.obtener(id);
    }

    @Operation(summary = "Registrar cliente")
    @PostMapping
    public ResponseEntity<Cliente> crear(@Valid @RequestBody ClienteRequest req,
                                         @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirSesion(idUsuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(req));
    }

    @Operation(summary = "Actualizar cliente")
    @PutMapping("/{id}")
    public Cliente actualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest req,
                              @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirSesion(idUsuario);
        return servicio.actualizar(id, req);
    }

    @Operation(summary = "Eliminar cliente (ADMIN)", description = "Solo si no tiene ventas registradas")
    @DeleteMapping("/{id}")
    public Map<String, String> eliminar(@PathVariable Long id,
                                        @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirAdministrador(idUsuario);
        servicio.eliminar(id);
        return Map.of("mensaje", "Cliente eliminado correctamente");
    }
}
