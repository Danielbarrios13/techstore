package co.sena.techstore;

import co.sena.techstore.repositorio.ProductoRepositorio;
import co.sena.techstore.repositorio.UsuarioRepositorio;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Pruebas de integracion de los servicios de clientes, categorias y ventas. */
@SpringBootTest
@AutoConfigureMockMvc
class VentaApiTest {

    @Autowired MockMvc mvc;
    @Autowired UsuarioRepositorio usuarios;
    @Autowired ProductoRepositorio productos;
    @Autowired ObjectMapper json;

    private String admin;
    private String empleado;

    @BeforeEach
    void cargarUsuarios() {
        // DatosIniciales crea estas cuentas de demostracion al iniciar
        admin = usuarios.findByCorreoIgnoreCase("admin@techstore.com").orElseThrow().getIdUsuario().toString();
        empleado = usuarios.findByCorreoIgnoreCase("empleado@techstore.com").orElseThrow().getIdUsuario().toString();
    }

    private long crearCliente(String documento) throws Exception {
        String cuerpo = mvc.perform(post("/api/clientes").header("X-Usuario-Id", empleado)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"documento\":\"" + documento + "\",\"nombre\":\"Cliente Prueba\",\"correo\":\"cliente@correo.com\",\"telefono\":\"3001234567\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(cuerpo).get("idCliente").asLong();
    }

    @Test
    void clientesExigenSesion() throws Exception {
        mvc.perform(get("/api/clientes")).andExpect(status().isUnauthorized());
    }

    @Test
    void documentoRepetidoDevuelve409() throws Exception {
        crearCliente("1000000001");
        mvc.perform(post("/api/clientes").header("X-Usuario-Id", empleado).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"documento\":\"1000000001\",\"nombre\":\"Otro\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void ventaDescuentaStockYCalculaIva() throws Exception {
        long cliente = crearCliente("1000000002");
        var producto = productos.findAll().stream().filter(p -> p.getStock() >= 2).findFirst().orElseThrow();
        int stockAntes = producto.getStock();

        String cuerpo = mvc.perform(post("/api/ventas").header("X-Usuario-Id", empleado).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idCliente\":" + cliente + ",\"items\":[{\"idProducto\":" + producto.getIdProducto() + ",\"cantidad\":2}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("COMPLETADA"))
                .andReturn().getResponse().getContentAsString();

        JsonNode venta = json.readTree(cuerpo);
        double subtotal = producto.getPrecio().doubleValue() * 2;
        assertEquals(subtotal, venta.get("subtotal").asDouble(), 0.01);
        assertEquals(subtotal * 1.19, venta.get("total").asDouble(), 0.01);
        assertEquals(stockAntes - 2, productos.findById(producto.getIdProducto()).orElseThrow().getStock());

        // Anular devuelve el stock (solo ADMIN)
        long idVenta = venta.get("idVenta").asLong();
        mvc.perform(put("/api/ventas/" + idVenta + "/anular").header("X-Usuario-Id", empleado))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/ventas/" + idVenta + "/anular").header("X-Usuario-Id", admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("ANULADA"));
        assertEquals(stockAntes, productos.findById(producto.getIdProducto()).orElseThrow().getStock());
    }

    @Test
    void ventaSinStockDevuelve409() throws Exception {
        long cliente = crearCliente("1000000003");
        var producto = productos.findAll().get(0);
        mvc.perform(post("/api/ventas").header("X-Usuario-Id", empleado).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idCliente\":" + cliente + ",\"items\":[{\"idProducto\":" + producto.getIdProducto() + ",\"cantidad\":100}]}"))
                .andExpect(producto.getStock() >= 100 ? status().isCreated() : status().isConflict());
    }

    @Test
    void categoriaConProductosNoSeElimina() throws Exception {
        long idCategoria = productos.findAll().get(0).getCategoria().getIdCategoria();
        mvc.perform(delete("/api/categorias/" + idCategoria).header("X-Usuario-Id", admin))
                .andExpect(status().isConflict());
    }

    @Test
    void empleadoNoPuedeCrearCategorias() throws Exception {
        mvc.perform(post("/api/categorias").header("X-Usuario-Id", empleado).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Gaming\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void documentacionSwaggerDisponible() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("TechStore API"));
    }
}
