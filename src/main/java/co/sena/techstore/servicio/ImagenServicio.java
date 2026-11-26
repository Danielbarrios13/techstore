package co.sena.techstore.servicio;

import co.sena.techstore.excepcion.NegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

/** Guarda en disco las imagenes de los productos validando tipo y tamano. */
@Service
public class ImagenServicio {

    /** Tamano maximo permitido por imagen: 3 MB. */
    public static final long TAMANO_MAXIMO = 3 * 1024 * 1024;

    private static final Map<String, String> TIPOS_PERMITIDOS = Map.of(
            "image/jpeg", ".jpg", "image/png", ".png", "image/webp", ".webp");

    private final Path carpeta;

    public ImagenServicio(@Value("${techstore.carpeta-imagenes:uploads}") String carpeta) {
        this.carpeta = Path.of(carpeta).toAbsolutePath();
    }

    /** Valida y guarda la imagen; devuelve la URL publica con la que se muestra. */
    public String guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Debe seleccionar una imagen");
        }
        String extension = TIPOS_PERMITIDOS.get(archivo.getContentType());
        if (extension == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Solo se permiten imagenes JPG, PNG o WEBP");
        }
        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "La imagen no puede superar 3 MB");
        }
        try {
            Files.createDirectories(carpeta);
            String nombre = UUID.randomUUID() + extension;
            Files.copy(archivo.getInputStream(), carpeta.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + nombre;
        } catch (IOException e) {
            throw new NegocioException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar la imagen");
        }
    }

    public Path getCarpeta() { return carpeta; }
}
