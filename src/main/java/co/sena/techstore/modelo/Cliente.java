package co.sena.techstore.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Entidad Cliente: persona a la que se le registra una venta (HU-03). */
@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCliente;

    /** Numero de documento de identidad (unico). */
    @Column(nullable = false, unique = true, length = 20)
    private String documento;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 150)
    private String correo;

    @Column(length = 20)
    private String telefono;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getIdCliente() { return idCliente; }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
