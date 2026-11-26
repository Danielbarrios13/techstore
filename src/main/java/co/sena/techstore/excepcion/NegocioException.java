package co.sena.techstore.excepcion;

import org.springframework.http.HttpStatus;

/** Excepcion para errores de reglas de negocio con su codigo HTTP. */
public class NegocioException extends RuntimeException {
    private final HttpStatus estado;

    public NegocioException(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() { return estado; }
}
