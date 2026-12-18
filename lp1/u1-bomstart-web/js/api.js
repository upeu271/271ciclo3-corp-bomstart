/**
 * Api: simula un backend REST en el navegador (S3-S4).
 *
 * - La primera vez lee los datos semilla con fetch (GET data/<recurso>.json): una petición HTTP real.
 * - Después guarda los cambios en localStorage, para que sobrevivan al recargar.
 * - Cada método devuelve una Promesa y tarda unos milisegundos, como un servidor de verdad.
 *
 * Los nombres (listar, buscarPorId, crear, actualizar, eliminar) son los mismos que tendrá
 * el DAO en Java en la Unidad 2: cambia la implementación, no el contrato.
 */
const Api = (() => {
  const PREFIJO = 'bomstart:';
  const LATENCIA_MS = 250;

  const esperar = (ms) => new Promise((resolver) => setTimeout(resolver, ms));

  function leerLocal(recurso) {
    try {
      const texto = localStorage.getItem(PREFIJO + recurso);
      return texto ? JSON.parse(texto) : null;
    } catch {
      return null; // localStorage bloqueado: trabajamos solo en memoria
    }
  }

  const memoria = {};
  function guardarLocal(recurso, filas) {
    memoria[recurso] = filas;
    try { localStorage.setItem(PREFIJO + recurso, JSON.stringify(filas)); } catch { /* solo memoria */ }
  }

  async function tabla(recurso) {
    if (memoria[recurso]) return memoria[recurso];
    const guardado = leerLocal(recurso);
    if (guardado) return (memoria[recurso] = guardado);
    const respuesta = await fetch(`data/${recurso}.json`);
    if (!respuesta.ok) throw new Error(`No se pudo leer ${recurso} (HTTP ${respuesta.status})`);
    const filas = await respuesta.json();
    guardarLocal(recurso, filas);
    return filas;
  }

  function error(estado, mensaje) {
    const e = new Error(mensaje);
    e.estado = estado; // como un código HTTP: 400, 404, 409
    return e;
  }

  return {
    async listar(recurso) {
      await esperar(LATENCIA_MS);
      return structuredClone(await tabla(recurso));
    },

    async buscarPorId(recurso, id) {
      await esperar(LATENCIA_MS);
      const fila = (await tabla(recurso)).find((f) => f.id === Number(id));
      if (!fila) throw error(404, `No existe ${recurso} con id ${id}`);
      return structuredClone(fila);
    },

    async crear(recurso, datos) {
      await esperar(LATENCIA_MS);
      const filas = await tabla(recurso);
      const id = filas.reduce((max, f) => Math.max(max, f.id), 0) + 1;
      const nueva = { ...datos, id };
      guardarLocal(recurso, [...filas, nueva]);
      return structuredClone(nueva);
    },

    async actualizar(recurso, id, datos) {
      await esperar(LATENCIA_MS);
      const filas = await tabla(recurso);
      const indice = filas.findIndex((f) => f.id === Number(id));
      if (indice === -1) throw error(404, `No existe ${recurso} con id ${id}`);
      const copia = [...filas];
      copia[indice] = { ...datos, id: Number(id) };
      guardarLocal(recurso, copia);
      return structuredClone(copia[indice]);
    },

    async eliminar(recurso, id) {
      await esperar(LATENCIA_MS);
      const filas = await tabla(recurso);
      if (!filas.some((f) => f.id === Number(id))) throw error(404, `No existe ${recurso} con id ${id}`);
      guardarLocal(recurso, filas.filter((f) => f.id !== Number(id)));
    },

    /** Vuelve a los datos semilla de data/*.json. */
    reiniciar() {
      ['productos', 'categorias'].forEach((r) => {
        delete memoria[r];
        try { localStorage.removeItem(PREFIJO + r); } catch { /* nada */ }
      });
    },

    error,
  };
})();
