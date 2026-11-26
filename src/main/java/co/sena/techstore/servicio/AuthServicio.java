package co.sena.techstore.servicio;

import co.sena.techstore.dto.LoginRequest;
import co.sena.techstore.dto.RegistroRequest;
import co.sena.techstore.dto.UsuarioResponse;
import co.sena.techstore.excepcion.NegocioException;
import co.sena.techstore.modelo.Rol;
import co.sena.techstore.modelo.Usuario;
import co.sena.techstore.repositorio.UsuarioRepositorio;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Logica de registro e inicio de sesion (HU-01).
 * Regla de negocio: despues de 3 intentos fallidos la cuenta se bloquea 15 minutos.
 */
@Service
public class AuthServicio {

    public static final int MAX_INTENTOS = 3;
    public static final int MINUTOS_BLOQUEO = 15;

    private final UsuarioRepositorio usuarios;
    private final BCryptPasswordEncoder cifrador = new BCryptPasswordEncoder();

    public AuthServicio(UsuarioRepositorio usuarios) {
        this.usuarios = usuarios;
    }

    /** Registra un usuario nuevo validando que el correo no exista. */
    public UsuarioResponse registrar(RegistroRequest req) {
        String correo = req.correo().trim().toLowerCase();
        if (usuarios.existsByCorreoIgnoreCase(correo)) {
            throw new NegocioException(HttpStatus.CONFLICT, "Ya existe un usuario registrado con ese correo");
        }
        Usuario u = new Usuario();
        u.setNombre(req.nombre().trim());
        u.setCorreo(correo);
        u.setPassword(cifrador.encode(req.password()));
        u.setRol("ADMIN".equalsIgnoreCase(req.rol()) ? Rol.ADMIN : Rol.EMPLEADO);
        return UsuarioResponse.de(usuarios.save(u));
    }

    /** Valida las credenciales; devuelve el usuario si la autenticacion es correcta. */
    public UsuarioResponse iniciarSesion(LoginRequest req) {
        Usuario u = usuarios.findByCorreoIgnoreCase(req.correo().trim())
                .orElseThrow(() -> new NegocioException(HttpStatus.UNAUTHORIZED,
                        "Error en la autenticacion: correo o contrasena incorrectos"));

        // Si la cuenta esta bloqueada, no se permite el ingreso
        if (u.getBloqueadoHasta() != null && u.getBloqueadoHasta().isAfter(LocalDateTime.now())) {
            throw new NegocioException(HttpStatus.LOCKED,
                    "Cuenta bloqueada por " + MAX_INTENTOS + " intentos fallidos. Intente de nuevo en "
                            + MINUTOS_BLOQUEO + " minutos");
        }

        if (!cifrador.matches(req.password(), u.getPassword())) {
            u.setIntentosFallidos(u.getIntentosFallidos() + 1);
            if (u.getIntentosFallidos() >= MAX_INTENTOS) {
                u.setBloqueadoHasta(LocalDateTime.now().plusMinutes(MINUTOS_BLOQUEO));
                u.setIntentosFallidos(0);
            }
            usuarios.save(u);
            throw new NegocioException(HttpStatus.UNAUTHORIZED,
                    "Error en la autenticacion: correo o contrasena incorrectos");
        }

        // Autenticacion satisfactoria: se reinician los intentos
        u.setIntentosFallidos(0);
        u.setBloqueadoHasta(null);
        usuarios.save(u);
        return UsuarioResponse.de(u);
    }
}
