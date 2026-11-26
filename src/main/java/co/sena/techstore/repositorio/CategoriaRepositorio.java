package co.sena.techstore.repositorio;

import co.sena.techstore.modelo.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de categorias. */
public interface CategoriaRepositorio extends JpaRepository<Categoria, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
}
