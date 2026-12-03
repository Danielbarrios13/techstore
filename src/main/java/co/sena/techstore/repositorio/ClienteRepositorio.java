package co.sena.techstore.repositorio;

import co.sena.techstore.modelo.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Acceso a datos de clientes. */
public interface ClienteRepositorio extends JpaRepository<Cliente, Long> {
    boolean existsByDocumento(String documento);
    Optional<Cliente> findByDocumento(String documento);
    /** Busqueda por nombre o documento. */
    List<Cliente> findByNombreContainingIgnoreCaseOrDocumentoContainingOrderByNombre(String nombre, String documento);
}
