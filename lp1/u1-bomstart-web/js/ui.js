/** Utilidades de interfaz compartidas por todas las páginas (S3-S4). Sin librerías. */
const UI = {
  /** Formatea un número como soles: 24.9 -> "S/ 24.90". */
  soles(valor) {
    return new Intl.NumberFormat('es-PE', { style: 'currency', currency: 'PEN' }).format(valor);
  },

  /** Escapa texto antes de insertarlo con innerHTML (evita inyectar HTML). */
  escapar(texto) {
    const div = document.createElement('div');
    div.textContent = String(texto ?? '');
    return div.innerHTML;
  },

  /** Muestra un aviso flotante que se va solo. tipo: '' (éxito) | 'peligro' | 'info' */
  avisar(mensaje, tipo = '') {
    let zona = document.querySelector('.zona-avisos');
    if (!zona) {
      zona = document.createElement('div');
      zona.className = 'zona-avisos';
      zona.setAttribute('aria-live', 'polite');
      document.body.append(zona);
    }
    const aviso = document.createElement('div');
    aviso.className = `aviso ${tipo}`;
    aviso.setAttribute('role', tipo === 'peligro' ? 'alert' : 'status');
    aviso.textContent = mensaje;
    zona.append(aviso);
    // la animación CSS "salir" dura hasta 3.6 s; luego se quita del DOM
    setTimeout(() => aviso.remove(), 3700);
  },

  /** Pone un botón en estado "cargando" mientras se espera una promesa. */
  async conCarga(boton, tarea) {
    const textoOriginal = boton.innerHTML;
    boton.disabled = true;
    boton.innerHTML = '<span class="girando" aria-hidden="true"></span> Guardando...';
    try {
      return await tarea();
    } finally {
      boton.disabled = false;
      boton.innerHTML = textoOriginal;
    }
  },
};
