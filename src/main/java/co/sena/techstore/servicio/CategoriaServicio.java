package co.sena.techstore.servicio;

import co.sena.techstore.dto.CategoriaRequest;
import co.sena.techstore.excepcion.NegocioException;
import co.sena.techstore.modelo.Categoria;
import co.sena.techstore.repositorio.CategoriaRepositorio;
import co.sena.techstore.repositorio.ProductoRepositorio;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

/** Logica del modulo de categorias: nombres unicos y no se borran si tienen productos. */
@Service
public class CategoriaServicio {

    private final CategoriaRepositorio categorias;
    private final ProductoRepositorio productos;

    public CategoriaServicio(CategoriaRepositorio categorias, ProductoRepositorio productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    /** Lista las categorias ordenadas por nombre. */
    public List<Categoria> listar() {
        return categorias.findAll(Sort.by("nombre"));
    }

    public Categoria obtener(Long id) {
        return categorias.findById(id)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "Categoria no encontrada"));
    }

    /** Crea una categoria validando que el nombre no exista. */
    public Categoria crear(CategoriaRequest req) {
        String nombre = req.nombre().trim();
        if (categorias.existsByNombreIgnoreCase(nombre)) {
            throw new NegocioException(HttpStatus.CONFLICT, "Ya existe una categoria llamada " + nombre);
        }
        return categorias.save(new Categoria(nombre));
    }

    /** Cambia el nombre de una categoria existente. */
    public Categoria actualizar(Long id, CategoriaRequest req) {
        Categoria c = obtener(id);
        String nombre = req.nombre().trim();
        if (!c.getNombre().equalsIgnoreCase(nombre) && categorias.existsByNombreIgnoreCase(nombre)) {
            throw new NegocioException(HttpStatus.CONFLICT, "Ya existe una categoria llamada " + nombre);
        }
        c.setNombre(nombre);
        return categorias.save(c);
    }

    /** Elimina una categoria solo si no tiene productos asociados. */
    public void eliminar(Long id) {
        Categoria c = obtener(id);
        long enUso = productos.countByCategoria_IdCategoria(id);
        if (enUso > 0) {
            throw new NegocioException(HttpStatus.CONFLICT,
                    "No se puede eliminar: la categoria tiene " + enUso + " producto(s) asociados");
        }
        categorias.delete(c);
    }
}
