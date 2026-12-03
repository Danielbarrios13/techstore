package co.sena.techstore.controlador;

import co.sena.techstore.dto.VentaRequest;
import co.sena.techstore.modelo.Usuario;
import co.sena.techstore.modelo.Venta;
import co.sena.techstore.servicio.PermisoServicio;
import co.sena.techstore.servicio.VentaServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * API REST de ventas (HU-04, HU-05).
 * Registrar y consultar exigen sesion; anular exige rol ADMIN.
 */
@Tag(name = "Ventas", description = "Registro de ventas con descuento automatico de inventario")
@RestController
@RequestMapping("/api/ventas")
public class VentaControlador {

    private static final String USUARIO = "X-Usuario-Id";

    private final VentaServicio servicio;
    private final PermisoServicio permisos;

    public VentaControlador(VentaServicio servicio, PermisoServicio permisos) {
        this.servicio = servicio;
        this.permisos = permisos;
    }

    @Operation(summary = "Listar ventas", description = "Opcionalmente filtra por cliente con ?idCliente=")
    @GetMapping
    public List<Venta> listar(@RequestParam(required = false) Long idCliente,
                              @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirSesion(idUsuario);
        return servicio.listar(idCliente);
    }

    @Operation(summary = "Resumen de ventas de un dia", description = "Por defecto, el dia actual (?fecha=AAAA-MM-DD)")
    @GetMapping("/resumen")
    public Map<String, Object> resumen(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                       @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirSesion(idUsuario);
        return servicio.resumenDelDia(fecha == null ? LocalDate.now() : fecha);
    }

    @Operation(summary = "Consultar una venta con su detalle")
    @GetMapping("/{id}")
    public Venta obtener(@PathVariable Long id,
                         @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirSesion(idUsuario);
        return servicio.obtener(id);
    }

    @Operation(summary = "Registrar venta", description = "Valida y descuenta el stock; calcula subtotal, IVA 19 % y total")
    @PostMapping
    public ResponseEntity<Venta> registrar(@Valid @RequestBody VentaRequest req,
                                           @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        Usuario vendedor = permisos.exigirSesion(idUsuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.registrar(req, vendedor));
    }

    @Operation(summary = "Anular venta (ADMIN)", description = "Devuelve las unidades al inventario")
    @PutMapping("/{id}/anular")
    public Venta anular(@PathVariable Long id,
                        @RequestHeader(value = USUARIO, required = false) Long idUsuario) {
        permisos.exigirAdministrador(idUsuario);
        return servicio.anular(id);
    }
}
