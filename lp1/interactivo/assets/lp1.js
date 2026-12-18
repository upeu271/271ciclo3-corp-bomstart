/* Motor de los laboratorios interactivos de LP1 · BomStart.
 * Sin dependencias. Funciona publicado en GitHub Pages y abriendo el HTML con doble clic (file://).
 * Componentes: página (tema, navegación, progreso), recorrido animado en SVG, editor en vivo, quiz. */
(function () {
  'use strict';

  var SVG = 'http://www.w3.org/2000/svg';
  var PREFIJO = 'lp1-bomstart:';

  var SESIONES = [
    { n: 1, corto: 'S1', titulo: 'Arquitectura web y HTTP', guia: 'S01_Arquitectura_Web_HTTP' },
    { n: 2, corto: 'S2', titulo: 'Landing page con HTML y CSS nativo', guia: 'S02_Landing_HTML_CSS_Responsive' },
    { n: 3, corto: 'S3', titulo: 'JavaScript, DOM y eventos', guia: 'S03_JavaScript_DOM_Eventos' },
    { n: 4, corto: 'S4', titulo: 'Formularios y procesamiento de datos', guia: 'S04_Formularios_Procesamiento_Datos' },
    { n: 5, corto: 'S5', titulo: 'Repaso y evaluación de la Unidad I', guia: 'S05_Evaluacion_Unidad_1' },
    { n: 6, corto: 'S6', titulo: 'Frameworks, Bootstrap y Spring Boot', guia: 'S06_Frameworks_Bootstrap_Spring_Boot' },
    { n: 7, corto: 'S7', titulo: 'CRUD con DAO en Spring Boot', guia: 'S07_CRUD_DAO_Spring_Boot' },
    { n: 8, corto: 'S8', titulo: 'Validación y manejo de errores', guia: 'S08_Validacion_Errores' },
    { n: 9, corto: 'S9', titulo: 'Objetos relacionados', guia: 'S09_Objetos_Relacionados' },
    { n: 10, corto: 'S10', titulo: 'Cabecera–detalle y reportes', guia: 'S10_Cabecera_Detalle_Reportes' },
    { n: 11, corto: 'S11', titulo: 'Otros frameworks MVC', guia: 'S11_Otros_Frameworks_MVC' },
    { n: 12, corto: 'S12', titulo: 'Evaluación U2', guia: 'S12_Evaluacion_Unidad_2' },
    { n: 13, corto: 'S13', titulo: 'Autenticación y sesiones', guia: 'S13_Autenticacion_Sesiones' },
    { n: 14, corto: 'S14', titulo: 'Integración y pruebas', guia: 'S14_Integracion_Pruebas' },
    { n: 15, corto: 'S15', titulo: 'Evaluación U3', guia: 'S15_Evaluacion_Unidad_3' },
    { n: 16, corto: 'S16', titulo: 'Cierre y continuación', guia: 'S16_Continuacion_Evaluacion' }
  ];

  // ---------- Almacenamiento seguro (localStorage puede estar bloqueado) ----------
  var memoria = {};
  var almacen = {
    leer: function (clave, porDefecto) {
      try {
        var v = window.localStorage.getItem(PREFIJO + clave);
        return v === null ? porDefecto : JSON.parse(v);
      } catch (e) { return clave in memoria ? memoria[clave] : porDefecto; }
    },
    guardar: function (clave, valor) {
      memoria[clave] = valor;
      try { window.localStorage.setItem(PREFIJO + clave, JSON.stringify(valor)); } catch (e) { /* solo memoria */ }
    }
  };

  function nn(n) { return String(n).padStart(2, '0'); }

  // ---------- Progreso: 60 % recorridos + 40 % quiz ----------
  var progreso = {
    de: function (n) { return almacen.leer('s' + nn(n), { vistos: {}, totales: {}, quiz: null }); },
    actualizar: function (n, cambio) { var p = progreso.de(n); cambio(p); almacen.guardar('s' + nn(n), p); return p; },
    porcentaje: function (n) {
      var p = progreso.de(n), vistos = 0, total = 0;
      Object.keys(p.totales).forEach(function (k) { total += p.totales[k]; vistos += (p.vistos[k] || []).length; });
      var rec = total ? vistos / total : 0;
      var qz = p.quiz && p.quiz.total ? p.quiz.correctas / p.quiz.total : 0;
      return Math.round((rec * 0.6 + qz * 0.4) * 100);
    }
  };

  // ---------- Utilidades DOM ----------
  function el(etiqueta, attrs, hijos) {
    var e = document.createElement(etiqueta);
    Object.keys(attrs || {}).forEach(function (k) {
      if (k === 'html') e.innerHTML = attrs[k];
      else if (k === 'texto') e.textContent = attrs[k];
      else if (k.indexOf('on') === 0) e.addEventListener(k.slice(2), attrs[k]);
      else e.setAttribute(k, attrs[k]);
    });
    (hijos || []).forEach(function (h) { if (h) e.append(h); });
    return e;
  }
  function svg(etiqueta, attrs) {
    var e = document.createElementNS(SVG, etiqueta);
    Object.keys(attrs || {}).forEach(function (k) { e.setAttribute(k, attrs[k]); });
    return e;
  }
  function escapar(t) { var d = document.createElement('div'); d.textContent = String(t); return d.innerHTML; }

  /** Resaltado mínimo de código (html, css, js, http, json) para los ejemplos de los labs. */
  function resaltar(codigo, lenguaje) {
    // Una sola pasada por lenguaje: así el resaltado nunca se aplica sobre sus propias etiquetas <span>.
    var t = escapar(codigo).replace(/"/g, '&quot;');
    function sp(c, x) { return '<span class="' + c + '">' + x + '</span>'; }
    if (lenguaje === 'html') {
      return t.replace(/(&lt;!--[\s\S]*?--&gt;)|(&lt;\/?)([a-zA-Z][a-zA-Z0-9-]*)|(\s)([a-zA-Z_:@.-]+)=(&quot;[\s\S]*?&quot;)/g,
        function (m, com, ab, tag, esp, attr, val) {
          if (com) return sp('c', com);
          if (tag) return ab + sp('t', tag);
          return esp + sp('a', attr) + '=' + sp('s', val);
        });
    }
    if (lenguaje === 'js' || lenguaje === 'css' || lenguaje === 'json') {
      return t.replace(/(\/\/[^\n]*|\/\*[\s\S]*?\*\/)|('[^'\n]*'|`[^`]*`|&quot;(?:(?!&quot;).)*?&quot;)|\b(const|let|var|function|return|if|else|async|await|new|for|of|true|false|null|try|catch|throw|class|import|export)\b/g,
        function (m, com, str, kw) { return com ? sp('c', com) : str ? sp('s', str) : sp('k', kw); });
    }
    if (lenguaje === 'http') {
      return t.replace(/^(GET|POST|PUT|DELETE|PATCH|HTTP\/[0-9.]+)|^([A-Za-z-]+):/gm,
        function (m, inicio, cab) { return inicio ? sp('k', inicio) : sp('a', cab) + ':'; });
    }
    return t;
  }

  // ---------- Página: barra, tema, navegación entre sesiones ----------
  function iniciarPagina(opciones) {
    var n = opciones.sesion;
    var tema = almacen.leer('tema', window.matchMedia && matchMedia('(prefers-color-scheme: dark)').matches ? 'oscuro' : 'claro');
    document.documentElement.setAttribute('data-tema', tema);

    var nav = document.querySelector('[data-nav-sesiones]');
    if (nav) {
      SESIONES.forEach(function (s) {
        var a = el('a', { href: '../s' + nn(s.n) + '/index.html', texto: s.corto, title: s.titulo });
        if (s.n === n) a.setAttribute('aria-current', 'page');
        nav.append(a);
      });
    }
    var boton = document.querySelector('[data-accion="tema"]');
    function pintarBoton() {
      var oscuro = document.documentElement.getAttribute('data-tema') === 'oscuro';
      if (boton) { boton.textContent = oscuro ? '☀️ Claro' : '🌙 Oscuro'; boton.setAttribute('aria-pressed', String(oscuro)); }
    }
    if (boton) boton.addEventListener('click', function () {
      var nuevo = document.documentElement.getAttribute('data-tema') === 'oscuro' ? 'claro' : 'oscuro';
      document.documentElement.setAttribute('data-tema', nuevo);
      almacen.guardar('tema', nuevo);
      pintarBoton();
    });
    pintarBoton();

    var sesion = SESIONES.filter(function (s) { return s.n === n; })[0];
    document.querySelectorAll('[data-enlace="guia"]').forEach(function (a) {
      if (sesion) a.href = '../../sesiones/' + sesion.guia + '/';
    });
  }

  // ---------- Recorrido animado (diagrama SVG paso a paso) ----------
  /* config = {
   *   id: 'http', ancho: 900, alto: 320,
   *   nodos: [{ id, x, y, w, h, texto, icono }],
   *   aristas: [{ id, de, a, texto }],
   *   pasos: [{ titulo, html, activos: [ids], aristas: [ids], paquete: { arista, texto, color, invertir } }]
   * } */
  function recorrido(contenedor, config, n) {
    var paso = 0, timer = null, animacion = null;
    var marco = el('div', { class: 'diagrama-marco', role: 'region', tabindex: '0', 'aria-label': 'Diagrama animado; desliza en pantallas pequeñas' });
    var lienzo = svg('svg', { class: 'diagrama', viewBox: '0 0 ' + config.ancho + ' ' + config.alto, role: 'img', 'aria-label': config.descripcion || 'Diagrama' });
    var defs = svg('defs');
    var marcador = svg('marker', { id: 'punta-' + config.id, viewBox: '0 0 10 10', refX: '9', refY: '5', markerWidth: '7', markerHeight: '7', orient: 'auto-start-reverse' });
    marcador.append(svg('path', { d: 'M0,0 L10,5 L0,10 z', fill: 'currentColor' }));
    defs.append(marcador); lienzo.append(defs);
    var capaAristas = svg('g'), capaNodos = svg('g'), capaPaquete = svg('g');
    lienzo.append(capaAristas, capaNodos, capaPaquete);
    marco.append(lienzo);

    var nodos = {};
    config.nodos.forEach(function (nd) { nodos[nd.id] = nd; });

    function borde(nd, hacia) {
      var cx = nd.x + nd.w / 2, cy = nd.y + nd.h / 2;
      var dx = hacia.x - cx, dy = hacia.y - cy;
      if (!dx && !dy) return { x: cx, y: cy };
      var sx = (nd.w / 2) / Math.abs(dx || 1e-6), sy = (nd.h / 2) / Math.abs(dy || 1e-6);
      var s = Math.min(sx, sy);
      return { x: cx + dx * s, y: cy + dy * s };
    }
    function centro(nd) { return { x: nd.x + nd.w / 2, y: nd.y + nd.h / 2 }; }

    var aristas = {};
    config.aristas.forEach(function (ar) {
      var A = nodos[ar.de], B = nodos[ar.a];
      var desp = ar.desplazamiento || 0;
      var ca = centro(A), cb = centro(B);
      // desplazamiento perpendicular para dibujar ida y vuelta en paralelo
      var len = Math.hypot(cb.x - ca.x, cb.y - ca.y) || 1;
      var px = -(cb.y - ca.y) / len * desp, py = (cb.x - ca.x) / len * desp;
      var p1 = borde(A, { x: cb.x + px, y: cb.y + py }), p2 = borde(B, { x: ca.x + px, y: ca.y + py });
      p1 = { x: p1.x + px, y: p1.y + py }; p2 = { x: p2.x + px, y: p2.y + py };
      var linea = svg('line', { class: 'arista', x1: p1.x, y1: p1.y, x2: p2.x, y2: p2.y, 'marker-end': 'url(#punta-' + config.id + ')' });
      capaAristas.append(linea);
      if (ar.texto) {
        var t = svg('text', { class: 'arista-texto', x: (p1.x + p2.x) / 2 + px * 0.6, y: (p1.y + p2.y) / 2 + py * 0.6 - 6, 'text-anchor': 'middle' });
        t.textContent = ar.texto; capaAristas.append(t);
      }
      aristas[ar.id] = { linea: linea, p1: p1, p2: p2 };
    });

    var gruposNodo = {};
    config.nodos.forEach(function (nd) {
      var g = svg('g', { class: 'nodo' });
      g.append(svg('rect', { x: nd.x, y: nd.y, width: nd.w, height: nd.h, rx: 12 }));
      var lineas = String(nd.texto).split('\n');
      var baseY = nd.y + nd.h / 2 + (nd.icono ? 14 : 5) - (lineas.length - 1) * 8;
      if (nd.icono) {
        var ic = svg('text', { class: 'icono', x: nd.x + nd.w / 2, y: nd.y + nd.h / 2 - 8 - (lineas.length - 1) * 8, 'text-anchor': 'middle' });
        ic.textContent = nd.icono; g.append(ic);
      }
      lineas.forEach(function (l, i) {
        var tx = svg('text', { x: nd.x + nd.w / 2, y: baseY + i * 16, 'text-anchor': 'middle' });
        tx.textContent = l; g.append(tx);
      });
      capaNodos.append(g); gruposNodo[nd.id] = g;
    });

    var panel = el('div', { class: 'paso-panel', 'aria-live': 'polite' });
    var puntos = el('div', { class: 'puntos', role: 'tablist', 'aria-label': 'Pasos' });
    var anterior = el('button', { class: 'boton chico', type: 'button', texto: '← Anterior' });
    var reproducir = el('button', { class: 'boton chico', type: 'button', texto: '▶ Reproducir' });
    var siguiente = el('button', { class: 'boton primario chico', type: 'button', texto: 'Siguiente →' });
    var controles = el('div', { class: 'controles-paso' }, [anterior, reproducir, siguiente, puntos]);
    contenedor.append(marco, panel, controles);

    var botonesPunto = config.pasos.map(function (p, i) {
      var b = el('button', { type: 'button', 'aria-label': 'Paso ' + (i + 1) + ': ' + p.titulo });
      b.addEventListener('click', function () { parar(); ir(i); });
      puntos.append(b); return b;
    });

    if (n) progreso.actualizar(n, function (p) { p.totales[config.id] = config.pasos.length; p.vistos[config.id] = p.vistos[config.id] || []; });

    function animarPaquete(def) {
      if (animacion) cancelAnimationFrame(animacion);
      capaPaquete.innerHTML = '';
      if (!def) return;
      var ar = aristas[def.arista]; if (!ar) return;
      var a = def.invertir ? ar.p2 : ar.p1, b = def.invertir ? ar.p1 : ar.p2;
      var g = svg('g', { class: 'paquete' });
      g.append(svg('circle', { r: 9, fill: def.color || '#f5a524' }));
      var t = svg('text', { x: 14, y: -12 }); t.textContent = def.texto || ''; g.append(t);
      capaPaquete.append(g);
      var dur = def.duracion || 1300, inicio = null;
      var reducir = window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches;
      function cuadro(ts) {
        if (!inicio) inicio = ts;
        var k = reducir ? 1 : Math.min(1, (ts - inicio) / dur);
        var e = k < .5 ? 2 * k * k : 1 - Math.pow(-2 * k + 2, 2) / 2;
        g.setAttribute('transform', 'translate(' + (a.x + (b.x - a.x) * e) + ',' + (a.y + (b.y - a.y) * e) + ')');
        if (k < 1) animacion = requestAnimationFrame(cuadro);
        else if (def.repetir) { inicio = null; animacion = requestAnimationFrame(cuadro); }
      }
      animacion = requestAnimationFrame(cuadro);
    }

    function ir(i) {
      paso = Math.max(0, Math.min(config.pasos.length - 1, i));
      var p = config.pasos[paso];
      Object.keys(gruposNodo).forEach(function (id) { gruposNodo[id].classList.toggle('activo', (p.activos || []).indexOf(id) >= 0); });
      Object.keys(aristas).forEach(function (id) { aristas[id].linea.classList.toggle('activa', (p.aristas || []).indexOf(id) >= 0); });
      animarPaquete(p.paquete);
      panel.innerHTML = '';
      panel.append(el('h3', {}, [el('span', { class: 'numero', texto: String(paso + 1) }), el('span', { texto: p.titulo })]));
      var cuerpo = el('div', { class: 'aparecer', html: p.html }); panel.append(cuerpo);
      if (n) progreso.actualizar(n, function (pr) { var v = pr.vistos[config.id] || []; if (v.indexOf(paso) < 0) v.push(paso); pr.vistos[config.id] = v; });
      var vistos = n ? (progreso.de(n).vistos[config.id] || []) : [];
      botonesPunto.forEach(function (b, k) { b.classList.toggle('actual', k === paso); b.classList.toggle('visto', vistos.indexOf(k) >= 0); });
      anterior.disabled = paso === 0; siguiente.disabled = paso === config.pasos.length - 1;
      if (config.alCambiar) config.alCambiar(paso, p);
    }
    function parar() { if (timer) { clearInterval(timer); timer = null; reproducir.textContent = '▶ Reproducir'; } }
    anterior.addEventListener('click', function () { parar(); ir(paso - 1); });
    siguiente.addEventListener('click', function () { parar(); ir(paso + 1); });
    reproducir.addEventListener('click', function () {
      if (timer) return parar();
      reproducir.textContent = '⏸ Pausar';
      if (paso === config.pasos.length - 1) ir(0);
      timer = setInterval(function () { if (paso >= config.pasos.length - 1) parar(); else ir(paso + 1); }, config.intervalo || 3800);
    });
    marco.addEventListener('keydown', function (e) {
      if (e.key === 'ArrowRight') { parar(); ir(paso + 1); e.preventDefault(); }
      if (e.key === 'ArrowLeft') { parar(); ir(paso - 1); e.preventDefault(); }
    });
    ir(0);
    return { ir: ir, parar: parar };
  }

  // ---------- Editor en vivo (HTML/CSS/JS con vista previa y consola) ----------
  var PUENTE_CONSOLA = '<script>(function(){function env(t,a){try{parent.postMessage({lp1consola:true,id:__ID__,tipo:t,texto:[].map.call(a,function(x){try{return typeof x==="object"?JSON.stringify(x):String(x)}catch(e){return String(x)}}).join(" ")},"*")}catch(e){}}' +
    'console.log=function(){env("log",arguments)};console.error=function(){env("error",arguments)};console.warn=function(){env("warn",arguments)};' +
    'window.addEventListener("error",function(e){env("error",[e.message])});})();<\/script>';
  var contadorEditores = 0;

  function editor(contenedor, opciones) {
    var id = ++contadorEditores;
    var archivos = { html: opciones.html || '', css: opciones.css || '', js: opciones.js || '' };
    var originales = JSON.parse(JSON.stringify(archivos));
    var visibles = opciones.pestanas || ['html', 'css', 'js'];
    var actual = visibles[0];
    var pestanas = el('div', { class: 'pestanas', role: 'tablist' });
    var area = el('textarea', { spellcheck: 'false', 'aria-label': 'Código', autocapitalize: 'off' });
    var botonesTab = {};
    visibles.forEach(function (tipo) {
      var nombre = { html: 'index.html', css: 'estilos.css', js: 'app.js' }[tipo];
      var b = el('button', { type: 'button', role: 'tab', texto: nombre, 'aria-selected': String(tipo === actual) });
      b.addEventListener('click', function () { archivos[actual] = area.value; actual = tipo; area.value = archivos[tipo]; marcar(); });
      pestanas.append(b); botonesTab[tipo] = b;
    });
    function marcar() { Object.keys(botonesTab).forEach(function (k) { botonesTab[k].setAttribute('aria-selected', String(k === actual)); }); }
    area.value = archivos[actual];

    var vista = el('iframe', { title: 'Vista previa', sandbox: 'allow-scripts allow-modals allow-forms' });
    var reiniciar = el('button', { class: 'boton chico', type: 'button', texto: '↺ Restaurar' });
    var cabeceraVista = el('div', { class: 'vista-titulo' }, [el('span', { texto: 'Vista previa (se actualiza al escribir)' }), reiniciar]);
    var consola = el('div', { class: 'consola', 'aria-live': 'polite', 'aria-label': 'Consola' });
    var izquierda = el('div', {}, [pestanas, area]);
    var derecha = el('div', {}, [cabeceraVista, vista, opciones.consola === false ? null : consola]);
    contenedor.append(el('div', { class: 'editor' }, [izquierda, derecha]));

    window.addEventListener('message', function (e) {
      if (!e.data || !e.data.lp1consola || e.data.id !== id) return;
      var linea = el('div', { class: e.data.tipo === 'error' ? 'err' : '', texto: (e.data.tipo === 'error' ? '✖ ' : '› ') + e.data.texto });
      consola.append(linea); consola.scrollTop = consola.scrollHeight;
      if (opciones.alMensaje) opciones.alMensaje(e.data);
    });

    var espera = null;
    function ejecutar() {
      archivos[actual] = area.value;
      consola.innerHTML = '';
      var doc = '<!DOCTYPE html><html lang="es"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">' +
        PUENTE_CONSOLA.replace('__ID__', id) + (opciones.cabecera || '') + '<style>' + archivos.css + '</style></head><body>' + archivos.html +
        '<script>' + archivos.js.replace(/<\/script>/g, '<\\/script>') + '<\/script></body></html>';
      vista.srcdoc = doc;
      if (opciones.alEjecutar) opciones.alEjecutar(archivos);
    }
    area.addEventListener('input', function () { clearTimeout(espera); espera = setTimeout(ejecutar, 450); });
    area.addEventListener('keydown', function (e) {
      if (e.key === 'Tab') { e.preventDefault(); var s = area.selectionStart; area.setRangeText('  ', s, area.selectionEnd, 'end'); }
    });
    reiniciar.addEventListener('click', function () { archivos = JSON.parse(JSON.stringify(originales)); area.value = archivos[actual]; ejecutar(); });
    ejecutar();
    return {
      ejecutar: ejecutar,
      archivos: function () { archivos[actual] = area.value; return archivos; },
      poner: function (tipo, codigo) { archivos[tipo] = codigo; if (tipo === actual) area.value = codigo; ejecutar(); },
      iframe: vista
    };
  }

  // ---------- Quiz ----------
  /* preguntas = [{ p: 'texto', o: ['a','b','c'], c: 1, e: 'explicación' }] */
  function quiz(contenedor, preguntas, n) {
    var respondidas = 0, correctas = 0;
    var marcador = el('p', { class: 'puntaje', 'aria-live': 'polite' });
    function actualizar() {
      marcador.textContent = 'Puntaje: ' + correctas + ' / ' + preguntas.length + (respondidas === preguntas.length ? (correctas === preguntas.length ? ' · ¡Excelente! 🎉' : ' · Repasa las explicaciones y vuelve a intentarlo.') : '');
      if (n && respondidas === preguntas.length) progreso.actualizar(n, function (p) { if (!p.quiz || correctas >= p.quiz.correctas) p.quiz = { correctas: correctas, total: preguntas.length }; });
    }
    preguntas.forEach(function (q, i) {
      var caja = el('div', { class: 'pregunta' });
      caja.append(el('p', { html: (i + 1) + '. ' + q.p }));
      var opciones = el('div', { class: 'opciones' });
      var exp = el('div', { class: 'explicacion', 'aria-live': 'polite' });
      // Se mezclan las opciones para que la correcta no quede siempre en el mismo lugar
      var orden = q.o.map(function (x, k) { return k; });
      for (var m = orden.length - 1; m > 0; m--) { var r = Math.floor(Math.random() * (m + 1)); var t = orden[m]; orden[m] = orden[r]; orden[r] = t; }
      orden.forEach(function (k) {
        var texto = q.o[k];
        var b = el('button', { type: 'button', html: texto, 'data-k': k });
        b.addEventListener('click', function () {
          opciones.querySelectorAll('button').forEach(function (x) { x.disabled = true; if (+x.dataset.k === q.c) x.classList.add('correcta'); });
          if (k === q.c) correctas++; else b.classList.add('incorrecta');
          respondidas++;
          exp.innerHTML = (k === q.c ? '<strong class="ok">Correcto.</strong> ' : '<strong class="mal">No es así.</strong> ') + q.e;
          actualizar();
        });
        opciones.append(b);
      });
      caja.append(opciones, exp); contenedor.append(caja);
    });
    var otra = el('button', { class: 'boton chico', type: 'button', texto: '↺ Reiniciar quiz' });
    otra.addEventListener('click', function () { contenedor.innerHTML = ''; quiz(contenedor, preguntas, n); });
    contenedor.append(marcador, otra);
    actualizar();
  }

  window.LP1 = {
    SESIONES: SESIONES, almacen: almacen, progreso: progreso, nn: nn,
    el: el, svg: svg, escapar: escapar, resaltar: resaltar,
    iniciarPagina: iniciarPagina, recorrido: recorrido, editor: editor, quiz: quiz
  };
})();
