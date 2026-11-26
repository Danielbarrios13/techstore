package co.sena.techstore.dto;

import co.sena.techstore.modelo.Usuario;

/** Datos del usuario que se devuelven al cliente (sin la contrasena). */
public record UsuarioResponse(Long id, String nombre, String correo, String rol) {
    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getIdUsuario(), u.getNombre(), u.getCorreo(), u.getRol().name());
    }
}
