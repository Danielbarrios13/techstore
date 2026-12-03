package co.sena.techstore.servicio;

import co.sena.techstore.dto.ClienteRequest;
import co.sena.techstore.excepcion.NegocioException;
import co.sena.techstore.modelo.Cliente;
import co.sena.techstore.repositorio.ClienteRepositorio;
import co.sena.techstore.repositorio.VentaRepositorio;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

/** Logica del modulo de clientes (HU-03): documento unico y sin borrar clientes con ventas. */
@Service
public class ClienteServicio {

    private final ClienteRepositorio clientes;
    private final VentaRepositorio ventas;

    public ClienteServicio(ClienteRepositorio clientes, VentaRepositorio ventas) {
        this.clientes = clientes;
        this.ventas = ventas;
    }

    /** Lista todos los clientes o filtra por nombre / documento. */
    public List<Cliente> listar(String buscar) {
        if (buscar == null || buscar.isBlank()) {
            return clientes.findAll(Sort.by("nombre"));
        }
        String texto = buscar.trim();
        return clientes.findByNombreContainingIgnoreCaseOrDocumentoContainingOrderByNombre(texto, texto);
    }

    public Cliente obtener(Long id) {
        return clientes.findById(id)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
    }

    /** Registra un cliente validando que el documento no este repetido. */
    public Cliente crear(ClienteRequest req) {
        if (clientes.existsByDocumento(req.documento())) {
            throw new NegocioException(HttpStatus.CONFLICT, "Ya existe un cliente con el documento " + req.documento());
        }
        Cliente c = new Cliente();
        aplicar(c, req);
        return clientes.save(c);
    }

    public Cliente actualizar(Long id, ClienteRequest req) {
        Cliente c = obtener(id);
        clientes.findByDocumento(req.documento())
                .filter(otro -> !otro.getIdCliente().equals(id))
                .ifPresent(otro -> {
                    throw new NegocioException(HttpStatus.CONFLICT, "El documento " + req.documento() + " pertenece a otro cliente");
                });
        aplicar(c, req);
        return clientes.save(c);
    }

    /** Elimina un cliente solo si no tiene ventas registradas (se conserva el historial). */
    public void eliminar(Long id) {
        Cliente c = obtener(id);
        if (ventas.existsByCliente_IdCliente(id)) {
            throw new NegocioException(HttpStatus.CONFLICT, "No se puede eliminar: el cliente tiene ventas registradas");
        }
        clientes.delete(c);
    }

    private void aplicar(Cliente c, ClienteRequest req) {
        c.setDocumento(req.documento());
        c.setNombre(req.nombre().trim());
        c.setCorreo(req.correo() == null || req.correo().isBlank() ? null : req.correo().trim().toLowerCase());
        c.setTelefono(req.telefono() == null || req.telefono().isBlank() ? null : req.telefono());
    }
}
