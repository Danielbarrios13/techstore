package co.sena.techstore;

import co.sena.techstore.modelo.Categoria;
import co.sena.techstore.modelo.Producto;
import co.sena.techstore.repositorio.CategoriaRepositorio;
import co.sena.techstore.modelo.Rol;
import co.sena.techstore.modelo.Usuario;
import co.sena.techstore.repositorio.ProductoRepositorio;
import co.sena.techstore.repositorio.UsuarioRepositorio;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Carga las categorias base y un catalogo de demostracion
 * la primera vez que se ejecuta la aplicacion (base de datos vacia).
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final CategoriaRepositorio categorias;
    private final ProductoRepositorio productos;
    private final UsuarioRepositorio usuarios;

    public DatosIniciales(CategoriaRepositorio categorias, ProductoRepositorio productos, UsuarioRepositorio usuarios) {
        this.categorias = categorias;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    @Override
    public void run(String... args) {
        for (String nombre : new String[]{"Computadores", "Celulares", "Perifericos", "Audio", "Almacenamiento"}) {
            if (!categorias.existsByNombreIgnoreCase(nombre)) {
                categorias.save(new Categoria(nombre));
            }
        }
        usuarioDemo("Administrador TechStore", "admin@techstore.com", "Admin1234", Rol.ADMIN);
        usuarioDemo("Empleado TechStore", "empleado@techstore.com", "Empleado1234", Rol.EMPLEADO);
        if (productos.count() == 0) {
            cargarCatalogo();
        }
    }

    /** Productos de ejemplo con fotos libres de Wikimedia Commons (ver CREDITOS_IMAGENES.md). */
    private void cargarCatalogo() {
        producto("Portatil Asus Vivobook 15", "Intel Core i5, 16GB RAM, SSD 512GB, pantalla 15.6 Full HD", 2499900, 10, "Computadores", "portatil-asus");
        producto("MacBook Air M2 13", "Chip Apple M2, 8GB RAM, 256GB SSD, pantalla Liquid Retina", 4599900, 4, "Computadores", "macbook-air");
        producto("Monitor LG IPS 23", "Full HD, panel IPS, colores precisos y sin bordes", 649900, 9, "Computadores", "monitor-lg");
        producto("Samsung Galaxy A54 5G", "128GB, 8GB RAM, camara 50MP, pantalla Super AMOLED", 1399900, 8, "Celulares", "galaxy-a55");
        producto("iPhone 15 128GB", "Pantalla 6.1, Dynamic Island, camara 48MP, USB-C", 3899900, 6, "Celulares", "iphone-15");
        producto("Xiaomi Redmi Note 10 Pro", "128GB, 6GB RAM, camara 108MP, AMOLED 120Hz", 899900, 0, "Celulares", "redmi-note-13");
        producto("Mouse Logitech G305", "Inalambrico LIGHTSPEED, 12.000 DPI, 250 horas de bateria", 159900, 3, "Perifericos", "mouse-logitech");
        producto("Teclado Redragon Kumara", "Mecanico RGB, switches rojos, formato TKL", 189900, 15, "Perifericos", "teclado-redragon");
        producto("Audifonos JBL Bluetooth", "Inalambricos, sonido JBL Pure Bass, 24 horas de bateria", 249900, 2, "Audio", "audifonos-jbl");
        producto("Parlante JBL Flip", "Bluetooth, resistente al agua, 12 horas de reproduccion", 549900, 12, "Audio", "parlante-jbl-flip");
        producto("SSD Kingston NV2 1TB", "NVMe PCIe 4.0, lectura hasta 3500 MB/s", 319900, 7, "Almacenamiento", "ssd-kingston");
        producto("Memoria USB SanDisk 128GB", "USB 3.2, hasta 400 MB/s, llavero metalico", 59900, 30, "Almacenamiento", "usb-sandisk");
    }

    /** Crea una cuenta de demostracion si todavia no existe (contrasena cifrada con BCrypt). */
    private void usuarioDemo(String nombre, String correo, String clave, Rol rol) {
        if (usuarios.existsByCorreoIgnoreCase(correo)) return;
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setPassword(new BCryptPasswordEncoder().encode(clave));
        u.setRol(rol);
        usuarios.save(u);
    }

    private void producto(String nombre, String descripcion, long precio, int stock, String categoria, String foto) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setDescripcion(descripcion);
        p.setPrecio(BigDecimal.valueOf(precio));
        p.setStock(stock);
        p.setCategoria(categorias.findAll().stream()
                .filter(c -> c.getNombre().equalsIgnoreCase(categoria)).findFirst().orElse(null));
        if (getClass().getResource("/static/img/productos/" + foto + ".jpg") != null) {
            p.setImagenUrl("/img/productos/" + foto + ".jpg");
        }
        productos.save(p);
    }
}
