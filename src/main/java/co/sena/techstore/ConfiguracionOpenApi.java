package co.sena.techstore;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Datos generales que muestra la documentacion Swagger en /swagger-ui.html. */
@Configuration
public class ConfiguracionOpenApi {

    @Bean
    public OpenAPI techStoreApi() {
        return new OpenAPI().info(new Info()
                .title("TechStore API")
                .version("1.1.0")
                .description("Servicios web del Sistema de Gestion Comercial TechStore. "
                        + "Las operaciones protegidas reciben la cabecera X-Usuario-Id con el id devuelto por /api/auth/login.")
                .contact(new Contact().name("Daniel Felipe Barrios Joaqui").url("https://github.com/Danielbarrios13/techstore")));
    }
}
