package co.sena.techstore;

import co.sena.techstore.servicio.ImagenServicio;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Publica la carpeta de imagenes subidas en la ruta /uploads/**. */
@Configuration
public class ConfiguracionWeb implements WebMvcConfigurer {

    private final ImagenServicio imagenes;

    public ConfiguracionWeb(ImagenServicio imagenes) {
        this.imagenes = imagenes;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(imagenes.getCarpeta().toUri().toString());
    }
}
