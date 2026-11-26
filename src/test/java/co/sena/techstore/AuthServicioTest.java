package co.sena.techstore;

import co.sena.techstore.dto.LoginRequest;
import co.sena.techstore.dto.RegistroRequest;
import co.sena.techstore.excepcion.NegocioException;
import co.sena.techstore.modelo.Rol;
import co.sena.techstore.servicio.AuthServicio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas del registro e inicio de sesion (HU-01). */
@SpringBootTest
class AuthServicioTest {
    @Autowired AuthServicio auth;

    @Test
    void registraEIniciaSesion() {
        auth.registrar(new RegistroRequest("Ana Perez", "ana@techstore.com", "Clave1234", Rol.EMPLEADO));
        assertNotNull(auth.iniciarSesion(new LoginRequest("ana@techstore.com", "Clave1234")));
    }

    @Test
    void rechazaCorreoDuplicado() {
        auth.registrar(new RegistroRequest("Luis Gomez", "luis@techstore.com", "Clave1234", Rol.ADMIN));
        assertThrows(NegocioException.class, () ->
            auth.registrar(new RegistroRequest("Luis Gomez", "LUIS@techstore.com", "Clave1234", Rol.ADMIN)));
    }

    @Test
    void bloqueaTrasTresIntentos() {
        auth.registrar(new RegistroRequest("Maria Ruiz", "maria@techstore.com", "Clave1234", Rol.EMPLEADO));
        for (int i = 0; i < 3; i++) {
            assertThrows(NegocioException.class, () -> auth.iniciarSesion(new LoginRequest("maria@techstore.com", "mala0000")));
        }
        NegocioException e = assertThrows(NegocioException.class, () ->
            auth.iniciarSesion(new LoginRequest("maria@techstore.com", "Clave1234")));
        assertEquals(423, e.getEstado().value());
    }
}
