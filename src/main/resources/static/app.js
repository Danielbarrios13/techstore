/* =====================================================
 * Funciones comunes del front-end de TechStore
 * ===================================================== */

/** Hace una peticion HTTP a la API y devuelve { ok, estado, cuerpo }. */
async function peticion(metodo, url, datos) {
  try {
    const opciones = { method: metodo, headers: { "Content-Type": "application/json" } };
    if (datos !== undefined) opciones.body = JSON.stringify(datos);
    const resp = await fetch(url, opciones);
    const texto = await resp.text();
    return { ok: resp.ok, estado: resp.status, cuerpo: texto ? JSON.parse(texto) : {} };
  } catch (err) {
    return { ok: false, estado: 0, cuerpo: { mensaje: "No se pudo conectar con el servidor" } };
  }
}

/** Lee el valor de un campo por su id. */
function valor(id) { return document.getElementById(id).value; }

/** Guarda, lee y elimina la sesion del usuario en el navegador. */
function guardarSesion(u) { sessionStorage.setItem("usuario", JSON.stringify(u)); }
function sesionActual() { const u = sessionStorage.getItem("usuario"); return u ? JSON.parse(u) : null; }
function cerrarSesion() { sessionStorage.removeItem("usuario"); window.location.href = "index.html"; }

/** Muestra un mensaje en la parte superior del formulario. */
function mostrarAlerta(tipo, mensaje) {
  document.getElementById("alerta").innerHTML =
    `<div class="alert alert-${tipo} py-2">${escapar(mensaje)}</div>`;
}
function limpiarAlerta() { document.getElementById("alerta").innerHTML = ""; }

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
function pesos(n) { return "$" + Number(n).toLocaleString("es-CO"); }
