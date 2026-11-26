package co.sena.techstore;

import co.sena.techstore.modelo.Categoria;
import co.sena.techstore.repositorio.CategoriaRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Carga las categorias base la primera vez que se ejecuta la aplicacion. */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final CategoriaRepositorio categorias;

    public DatosIniciales(CategoriaRepositorio categorias) {
        this.categorias = categorias;
    }

    @Override
    public void run(String... args) {
        for (String nombre : new String[]{"Computadores", "Celulares", "Perifericos", "Audio", "Almacenamiento"}) {
            if (!categorias.existsByNombreIgnoreCase(nombre)) {
                categorias.save(new Categoria(nombre));
            }
        }
    }
}
