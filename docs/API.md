# TechStore API · Documentación de servicios web

**Proyecto:** Sistema de Gestión Comercial TechStore · SENA ADSO ficha 3336045
**Autor:** Daniel Felipe Barrios Joaqui
**Base URL:** `http://localhost:8080`
**Documentación interactiva:** `http://localhost:8080/swagger-ui.html` (OpenAPI 3 en `/v3/api-docs`)

## Convenciones

- Todas las peticiones y respuestas usan **JSON** (`Content-Type: application/json`), excepto la subida de imágenes (`multipart/form-data`).
- **Autorización:** después de iniciar sesión, el cliente envía la cabecera `X-Usuario-Id` con el `id` del usuario devuelto por `/api/auth/login`.
  - *Público*: no requiere cabecera.
  - *Sesión*: cualquier usuario registrado (ADMIN o EMPLEADO).
  - *ADMIN*: solo el rol administrador.
- **Errores:** el cuerpo siempre trae `mensaje`; los errores de validación traen además `errores` por campo.

| Código | Significado |
|---|---|
| 200 / 201 | Operación correcta / recurso creado |
| 400 | Datos inválidos (validación o JSON mal formado) |
| 401 | Falta iniciar sesión o credenciales incorrectas |
| 403 | El rol no tiene permiso |
| 404 | El recurso no existe |
| 409 | Conflicto con una regla de negocio (duplicado, sin stock, en uso) |
| 423 | Cuenta bloqueada por 3 intentos fallidos |

---

## 1. Autenticación (HU-01)

### POST `/api/auth/registro` · Público
Registra un usuario. La contraseña se guarda cifrada con BCrypt.

```json
{ "nombre": "Ana Pérez", "correo": "ana@techstore.com", "password": "Clave1234", "rol": "EMPLEADO" }
```
Respuestas: **201** usuario creado · **400** datos inválidos · **409** correo ya registrado.

### POST `/api/auth/login` · Público
```json
{ "correo": "admin@techstore.com", "password": "Admin1234" }
```
**200** `{ "mensaje": "Autenticacion satisfactoria", "usuario": { "id": 1, "nombre": "...", "rol": "ADMIN" } }`
**401** credenciales incorrectas · **423** cuenta bloqueada 15 minutos tras 3 intentos fallidos.

---

## 2. Productos (HU-02, HU-06)

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/api/productos?buscar=texto` | Público | Lista o busca productos por nombre |
| GET | `/api/productos/{id}` | Público | Consulta un producto (404 si no existe) |
| GET | `/api/productos/stock-bajo` | Público | Productos con menos de 5 unidades |
| GET | `/api/productos/resumen` | Público | Indicadores: productos, unidades, valor del inventario, stock bajo |
| POST | `/api/productos` | ADMIN | Crea un producto (201) |
| PUT | `/api/productos/{id}` | ADMIN | Actualiza un producto |
| DELETE | `/api/productos/{id}` | ADMIN | Elimina un producto |
| POST | `/api/productos/{id}/imagen` | ADMIN | Sube la foto (campo `archivo`, JPG/PNG/WEBP, máx. 3 MB) |

Cuerpo de crear / actualizar:
```json
{ "nombre": "Mouse Logitech G305", "descripcion": "Inalámbrico", "precio": 159900, "stock": 10, "idCategoria": 3 }
```
Validaciones: nombre 2–150 caracteres, precio > 0, stock entre 0 y 100.000, categoría existente.

---

## 3. Categorías

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/api/categorias` | Público | Lista ordenada por nombre |
| GET | `/api/categorias/{id}` | Público | Consulta una categoría |
| POST | `/api/categorias` | ADMIN | Crea `{ "nombre": "Gaming" }` (409 si el nombre existe) |
| PUT | `/api/categorias/{id}` | ADMIN | Renombra |
| DELETE | `/api/categorias/{id}` | ADMIN | Elimina; **409** si tiene productos asociados |

---

## 4. Clientes (HU-03)

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/api/clientes?buscar=` | Sesión | Lista o busca por nombre o documento |
| GET | `/api/clientes/{id}` | Sesión | Consulta un cliente |
| POST | `/api/clientes` | Sesión | Registra un cliente (409 si el documento existe) |
| PUT | `/api/clientes/{id}` | Sesión | Actualiza |
| DELETE | `/api/clientes/{id}` | ADMIN | Elimina; **409** si tiene ventas (se conserva el historial) |

```json
{ "documento": "1012345678", "nombre": "Carlos Ramírez", "correo": "carlos@correo.com", "telefono": "3001234567" }
```
Validaciones: documento de 6 a 12 dígitos, correo válido, teléfono de 7 a 10 dígitos.

---

## 5. Ventas (HU-04, HU-05)

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/api/ventas?idCliente=` | Sesión | Historial (más recientes primero), opcionalmente por cliente |
| GET | `/api/ventas/{id}` | Sesión | Venta con su detalle |
| GET | `/api/ventas/resumen?fecha=AAAA-MM-DD` | Sesión | Ventas, unidades y total vendido del día |
| POST | `/api/ventas` | Sesión | Registra una venta |
| PUT | `/api/ventas/{id}/anular` | ADMIN | Anula y devuelve el stock |

Registrar:
```json
{ "idCliente": 1, "items": [ { "idProducto": 1, "cantidad": 2 }, { "idProducto": 8, "cantidad": 1 } ] }
```
Reglas de negocio:

- Se valida el stock de cada producto; si falta alguno responde **409** y **no se guarda nada** (transacción).
- Se descuenta el stock automáticamente.
- `subtotal` = Σ precio × cantidad · `iva` = 19 % · `total` = subtotal + iva.
- El precio queda guardado en el detalle, así el historial no cambia si luego se edita el producto.
- Anular una venta ya anulada responde **409**.

Respuesta 201 (resumida):
```json
{ "idVenta": 1, "cliente": { "nombre": "Carlos Ramírez" }, "vendedor": "Empleado TechStore",
  "detalles": [ { "producto": { "nombre": "Portatil Asus Vivobook 15" }, "cantidad": 2, "precioUnitario": 2499900, "subtotal": 4999800 } ],
  "subtotal": 4999800, "iva": 949962.00, "total": 5949762.00, "estado": "COMPLETADA" }
```
