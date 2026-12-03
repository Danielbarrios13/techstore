# TechStore · Sistema de Gestión Comercial

Tienda de tecnología con **catálogo en línea, carrito, panel de inventario y control de acceso por roles**, construida con **Java 17 + Spring Boot 3** y un front-end en **HTML, Bootstrap 5 y JavaScript**.

Proyecto del Tecnólogo en Análisis y Desarrollo de Software (SENA, ficha 3336045).

![Tienda](docs/capturas/tienda.jpg)

## Funcionalidades

| Módulo | Qué hace |
|---|---|
| **Usuarios (HU-01)** | Registro e inicio de sesión, contraseñas cifradas con **BCrypt**, bloqueo de la cuenta por 15 minutos tras 3 intentos fallidos |
| **Productos (HU-02)** | Crear, editar y eliminar productos con foto (JPG/PNG/WEBP, máx. 3 MB). **Solo el rol ADMIN**: el servidor valida el rol en cada operación (401/403) |
| **Clientes (HU-03)** | Registro, búsqueda y edición de clientes (documento único); no se eliminan si tienen ventas |
| **Ventas (HU-04, HU-05)** | Punto de venta: valida y descuenta stock, calcula IVA 19 %, historial, resumen del día y anulación (ADMIN) que devuelve el stock |
| **Inventario (HU-06)** | Indicadores (productos, unidades, valor del inventario), búsqueda y alerta de stock bajo (< 5 unidades) |
| **Tienda en línea** | Catálogo con filtros por categoría, búsqueda, orden por precio, vista rápida y carrito con IVA 19 %, envío y control de stock |
| **Experiencia** | Modo claro / oscuro, diseño responsive y validaciones en cliente y servidor |

<table>
  <tr>
    <td><img src="docs/capturas/panel-admin.jpg" alt="Panel de administración"></td>
    <td><img src="docs/capturas/carrito.jpg" alt="Carrito"></td>
  </tr>
  <tr>
    <td><img src="docs/capturas/vista-rapida.jpg" alt="Vista rápida"></td>
    <td><img src="docs/capturas/tienda-oscuro.jpg" alt="Modo oscuro"></td>
  </tr>
</table>

## Tecnologías

- **Backend:** Java 17, Spring Boot 3.3 (Web, Data JPA, Validation), Spring Security Crypto (BCrypt)
- **Base de datos:** MySQL 8 · H2 para desarrollo y pruebas
- **Frontend:** HTML5, Bootstrap 5, Bootstrap Icons, JavaScript (fetch API)
- **Pruebas:** JUnit 5 + Spring Boot Test (MockMvc) y colección de Postman
- **Documentación de la API:** springdoc-openapi (Swagger UI)
- **Arquitectura:** capas `modelo → repositorio → servicio → controlador`, DTOs con Bean Validation y manejo global de errores (`@RestControllerAdvice`)

## API REST

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/registro` | Registrar usuario |
| POST | `/api/auth/login` | Iniciar sesión |
| GET | `/api/productos?buscar=` | Listar / buscar productos |
| GET | `/api/productos/{id}` | Consultar un producto |
| GET | `/api/productos/stock-bajo` | Productos con menos de 5 unidades |
| GET | `/api/productos/resumen` | Indicadores del inventario |
| POST | `/api/productos` | Crear producto *(ADMIN)* |
| PUT | `/api/productos/{id}` | Actualizar producto *(ADMIN)* |
| DELETE | `/api/productos/{id}` | Eliminar producto *(ADMIN)* |
| POST | `/api/productos/{id}/imagen` | Subir foto *(ADMIN)* |
| GET / POST | `/api/categorias` | Listar / crear categoría *(crear: ADMIN)* |
| GET / PUT / DELETE | `/api/categorias/{id}` | Consultar, renombrar o eliminar *(ADMIN; no se borra si tiene productos)* |
| GET / POST | `/api/clientes` | Listar o buscar (`?buscar=`) / registrar cliente *(sesión)* |
| GET / PUT / DELETE | `/api/clientes/{id}` | Consultar, actualizar o eliminar *(eliminar: ADMIN)* |
| GET / POST | `/api/ventas` | Historial (`?idCliente=`) / registrar venta *(sesión)* |
| GET | `/api/ventas/{id}` | Venta con su detalle |
| GET | `/api/ventas/resumen?fecha=` | Ventas, unidades y total del día |
| PUT | `/api/ventas/{id}/anular` | Anular venta y devolver stock *(ADMIN)* |

Documentación completa de cada servicio: [docs/API.md](docs/API.md) · Swagger UI en `http://localhost:8080/swagger-ui.html` · Colección de Postman en `docs/postman/`.

## Cómo ejecutarlo

Requisitos: **JDK 17+** y **Maven** (o un IDE como NetBeans / IntelliJ).

```bash
# Con base de datos H2 (no necesita instalar nada más)
mvn spring-boot:run -Dspring-boot.run.profiles=h2

# Con MySQL (usuario root / root, la base se crea sola)
mvn spring-boot:run
```

Abrir http://localhost:8080 · Tienda: `/tienda.html` · Inventario: `/productos.html` · Punto de venta: `/ventas.html` · API: `/swagger-ui.html`

En Windows también puedes dar doble clic a `ejecutar.bat`: descarga JDK 17 y Maven si no los tienes y arranca la aplicación.

### Cuentas de demostración

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@techstore.com` | `Admin1234` |
| Empleado (solo consulta) | `empleado@techstore.com` | `Empleado1234` |

> Son credenciales de prueba para la demo local.

## Pruebas

```bash
mvn test
```

## Estándares de codificación

- Paquetes en minúscula (`co.sena.techstore.*`), clases en PascalCase, métodos y variables en camelCase, constantes en MAYÚSCULA.
- Javadoc en clases y métodos públicos.
- Validación de datos en el servidor (Bean Validation) y en el cliente.

## Créditos

Las fotos del catálogo de demostración son de Wikimedia Commons con licencias libres; ver [CREDITOS_IMAGENES.md](CREDITOS_IMAGENES.md).

---

**Daniel Felipe Barrios Joaqui** · Bogotá, Colombia
