# TechStore - Sistema de Gestion Comercial

Evidencia GA7-220501096-AA3-EV02 - Tecnologo ADSO (ficha 3336045)
Autor: Daniel Felipe Barrios Joaqui

## Tecnologias
- Java 17 + Spring Boot 3.3.5 (Web, Data JPA, Validation)
- MySQL 8 (o H2 para pruebas sin MySQL)
- HTML5 + Bootstrap 5 + JavaScript (carpeta `src/main/resources/static`)
- Contrasenas cifradas con BCrypt

## Modulos implementados
| Historia de usuario | Funcionalidad |
|---|---|
| HU-01 | Registro e inicio de sesion, bloqueo tras 3 intentos fallidos (15 min) |
| HU-02 | Registrar, editar y eliminar productos con validaciones |
| HU-06 | Consultar inventario, busqueda por nombre y alerta de stock bajo (< 5) |

## Como ejecutar
1. Abrir la carpeta en NetBeans / IntelliJ / VS Code (proyecto Maven).
2. Con MySQL: usuario `root`, clave `root` (cambiar en `application.properties`). La base `techstore` se crea sola.
3. Sin MySQL: ejecutar con el perfil H2: `mvn spring-boot:run -Dspring-boot.run.profiles=h2`
4. Abrir http://localhost:8080

## Cuentas de demostracion
Se crean solas al arrancar la aplicacion por primera vez:

| Rol | Correo | Contrasena | Que puede hacer |
|---|---|---|---|
| Administrador | admin@techstore.com | Admin1234 | Crear, editar y eliminar productos, subir fotos |
| Empleado | empleado@techstore.com | Empleado1234 | Solo consultar el inventario |

## Paginas
- http://localhost:8080 - Inicio de sesion y registro
- http://localhost:8080/tienda.html - Catalogo en linea con carrito
- http://localhost:8080/productos.html - Panel de inventario

## Pruebas
`mvn test`

## Estandares de codificacion
- Paquetes en minuscula (`co.sena.techstore.*`), clases en PascalCase, metodos y variables en camelCase, constantes en MAYUSCULA.
- Arquitectura por capas: modelo, repositorio, dto, servicio, controlador, excepcion.
- Comentarios Javadoc en clases y metodos publicos.
