package co.sena.techstore.modelo;

import jakarta.persistence.*;

/** Entidad Categoria: agrupa productos (computadores, celulares, perifericos...). */
@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCategoria;

    @Column(nullable = false, unique = true, length = 80)
    private String nombre;

    public Categoria() { }

    public Categoria(String nombre) { this.nombre = nombre; }

    public Long getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Long idCategoria) { this.idCategoria = idCategoria; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
