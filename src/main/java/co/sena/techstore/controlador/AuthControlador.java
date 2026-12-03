package co.sena.techstore.controlador;

import co.sena.techstore.dto.LoginRequest;
import co.sena.techstore.dto.RegistroRequest;
import co.sena.techstore.dto.UsuarioResponse;
import co.sena.techstore.servicio.AuthServicio;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Servicio web de registro e inicio de sesion.
 * POST /api/auth/registro  -> crea un usuario
 * POST /api/auth/login     -> autentica un usuario
 */
@Tag(name = "Autenticacion", description = "Registro e inicio de sesion de usuarios")
@RestController
@RequestMapping("/api/auth")
public class AuthControlador {

    private final AuthServicio servicio;

    public AuthControlador(AuthServicio servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/registro")
    public ResponseEntity<Map<String, Object>> registrar(@Valid @RequestBody RegistroRequest req) {
        UsuarioResponse u = servicio.registrar(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Usuario registrado correctamente", "usuario", u));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest req) {
        UsuarioResponse u = servicio.iniciarSesion(req);
        return ResponseEntity.ok(Map.of("mensaje", "Autenticacion satisfactoria", "usuario", u));
    }
}
