/* =====================================================
 * Modo claro / oscuro de TechStore.
 * Se carga en el <head> para aplicar el tema antes de pintar la pagina.
 * La preferencia se recuerda en el navegador; si no hay, usa la del sistema.
 * ===================================================== */
(function () {
  function leerTema() {
    try { const t = localStorage.getItem("tema"); if (t) return t; } catch (e) {}
    return window.matchMedia && matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
  }
  function aplicar(tema) {
    document.documentElement.setAttribute("data-bs-theme", tema);
    document.querySelectorAll("[data-tema-icono]").forEach(i =>
      i.className = "bi bi-" + (tema === "dark" ? "sun-fill" : "moon-stars-fill"));
    document.querySelectorAll("[data-tema-boton]").forEach(b =>
      b.title = tema === "dark" ? "Cambiar a modo claro" : "Cambiar a modo oscuro");
  }
  /** Cambia entre modo claro y oscuro y guarda la eleccion. */
  window.cambiarTema = function () {
    const nuevo = document.documentElement.getAttribute("data-bs-theme") === "dark" ? "light" : "dark";
    try { localStorage.setItem("tema", nuevo); } catch (e) {}
    aplicar(nuevo);
  };
  aplicar(leerTema());
  document.addEventListener("DOMContentLoaded", () => aplicar(document.documentElement.getAttribute("data-bs-theme")));
})();
