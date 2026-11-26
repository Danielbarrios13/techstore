package co.sena.techstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal del Sistema de Gestion Comercial TechStore.
 * Arranca el servidor embebido (Tomcat) en el puerto 8080.
 *
 * @author Daniel Felipe Barrios Joaqui - Ficha 3336045
 */
@SpringBootApplication
public class TechStoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(TechStoreApplication.class, args);
    }
}
