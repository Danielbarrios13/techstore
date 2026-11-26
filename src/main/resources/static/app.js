/* =====================================================
 * Funciones comunes del front-end de TechStore
 * ===================================================== */

/** Hace una peticion HTTP a la API y devuelve { ok, estado, cuerpo }. */
async function peticion(metodo, url, datos) {
  try {
    const opciones = { method: metodo, headers: {} };
    const u = sesionActual();
    if (u && u.id) opciones.headers["X-Usuario-Id"] = u.id;   // identifica al usuario para validar su rol
    if (datos instanceof FormData) {
      opciones.body = datos;                       // subida de archivos
    } else if (datos !== undefined) {
      opciones.headers["Content-Type"] = "application/json";
      opciones.body = JSON.stringify(datos);
    }
    const resp = await fetch(url, opciones);
    const texto = await resp.text();
    let cuerpo = {};
    try { cuerpo = texto ? JSON.parse(texto) : {}; } catch { cuerpo = { mensaje: "Respuesta inesperada del servidor" }; }
    return { ok: resp.ok, estado: resp.status, cuerpo };
  } catch (err) {
    return { ok: false, estado: 0, cuerpo: { mensaje: "No se pudo conectar con el servidor" } };
  }
}

/** Lee el valor de un campo por su id. */
function valor(id) { return document.getElementById(id).value; }

/** Guarda, lee y elimina la sesion del usuario en el navegador. */
function guardarSesion(u) { sessionStorage.setItem("usuario", JSON.stringify(u)); }
function esAdmin() { const u = sesionActual(); return !!u && u.rol === "ADMIN"; }
function sesionActual() { const u = sessionStorage.getItem("usuario"); return u ? JSON.parse(u) : null; }
function cerrarSesion() { sessionStorage.removeItem("usuario"); window.location.href = "index.html"; }

/** Muestra un mensaje en el contenedor #alerta. */
function mostrarAlerta(tipo, mensaje) {
  const icono = tipo === "success" ? "check-circle-fill" : tipo === "warning" ? "exclamation-triangle-fill" : "x-circle-fill";
  document.getElementById("alerta").innerHTML =
    `<div class="alert alert-${tipo} d-flex align-items-center gap-2 py-2"><i class="bi bi-${icono}"></i><span>${escapar(mensaje)}</span></div>`;
}
function limpiarAlerta() { const a = document.getElementById("alerta"); if (a) a.innerHTML = ""; }

/** Aviso flotante temporal (por ejemplo, "Agregado al carrito"). */
function aviso(mensaje, tipo = "dark") {
  const div = document.createElement("div");
  div.className = `ts-toast alert alert-${tipo} shadow py-2 px-3`;
  div.innerHTML = escapar(mensaje);
  document.body.appendChild(div);
  setTimeout(() => div.remove(), 2200);
}

/** Pinta en rojo cada campo con error y su mensaje debajo. */
function mostrarErroresCampos(prefijo, errores) {
  if (!errores) return;
  for (const [campo, msg] of Object.entries(errores)) {
    const input = document.getElementById(`${prefijo}-${campo}`);
    const div = document.getElementById(`err-${prefijo}-${campo}`);
    if (input) input.classList.add("is-invalid");
    if (div) div.textContent = msg;
  }
}
function limpiarErrores(prefijo) {
  document.querySelectorAll(`[id^="${prefijo}-"]`).forEach(el => el.classList.remove("is-invalid"));
  limpiarAlerta();
}

/** Evita inyeccion de HTML al mostrar textos del usuario. */
function escapar(t) {
  return String(t ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
}

/** Formatea un numero como pesos colombianos. */
function pesos(n) { return "$" + Math.round(Number(n)).toLocaleString("es-CO"); }

/** Icono y color por categoria (se usan cuando el producto no tiene foto). */
const ESTILO_CATEGORIA = {
  "Computadores":   { icono: "laptop",        color: "linear-gradient(135deg,#2563eb,#7c3aed)" },
  "Celulares":      { icono: "phone",         color: "linear-gradient(135deg,#ff6a00,#ff3d54)" },
  "Perifericos":    { icono: "mouse2",        color: "linear-gradient(135deg,#059669,#14b8a6)" },
  "Audio":          { icono: "headphones",    color: "linear-gradient(135deg,#db2777,#f472b6)" },
  "Almacenamiento": { icono: "device-ssd",    color: "linear-gradient(135deg,#475569,#0f172a)" }
};
function estiloCategoria(nombre) { return ESTILO_CATEGORIA[nombre] || { icono: "box-seam", color: "linear-gradient(135deg,#64748b,#334155)" }; }

/** HTML de la imagen del producto, o un icono de su categoria si no tiene foto. */
function imagenProducto(p, clase = "") {
  const cat = p.categoria ? p.categoria.nombre : "";
  const e = estiloCategoria(cat);
  if (p.imagenUrl) return `<img src="${escapar(p.imagenUrl)}" alt="${escapar(p.nombre)}" class="${clase}" loading="lazy">`;
  return `<div class="ts-sin-img ${clase}" style="background:${e.color}"><i class="bi bi-${e.icono}"></i></div>`;
}
