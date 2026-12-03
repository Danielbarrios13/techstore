package co.sena.techstore.servicio;

import co.sena.techstore.excepcion.NegocioException;
import co.sena.techstore.modelo.Rol;
import co.sena.techstore.modelo.Usuario;
import co.sena.techstore.repositorio.UsuarioRepositorio;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * Control de permisos por rol.
 * HU-02: solo el ADMINISTRADOR puede crear, editar o eliminar productos;
 * el EMPLEADO puede consultar el inventario (HU-06).
 */
@Service
public class PermisoServicio {

    private final UsuarioRepositorio usuarios;

    public PermisoServicio(UsuarioRepositorio usuarios) {
        this.usuarios = usuarios;
    }

    /**
     * Verifica que la peticion venga de un usuario existente (cualquier rol).
     *
     * @return el usuario que hace la peticion
     */
    public Usuario exigirSesion(Long idUsuario) {
        if (idUsuario == null) {
            throw new NegocioException(HttpStatus.UNAUTHORIZED, "Debe iniciar sesion para realizar esta accion");
        }
        return usuarios.findById(idUsuario)
                .orElseThrow(() -> new NegocioException(HttpStatus.UNAUTHORIZED, "Sesion invalida, inicie sesion nuevamente"));
    }

    /** Verifica que el usuario que hace la peticion exista y sea administrador. */
    public void exigirAdministrador(Long idUsuario) {
        Usuario u = exigirSesion(idUsuario);
        if (u.getRol() != Rol.ADMIN) {
            throw new NegocioException(HttpStatus.FORBIDDEN, "Solo el administrador puede realizar esta accion");
        }
    }
}
