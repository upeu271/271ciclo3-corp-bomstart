/** Landing: indicadores y categorías destacadas calculados a partir de los datos (S3). */
(async function () {
  const [productos, categorias] = await Promise.all([Api.listar('productos'), Api.listar('categorias')]);
  const activos = productos.filter((p) => p.activo);
  const stockBajo = productos.filter((p) => p.stock < 5);
  const inventario = productos.reduce((s, p) => s + p.precio * p.stock, 0);

  const indicadores = [
    { valor: activos.length, texto: 'productos activos' },
    { valor: categorias.length, texto: 'categorías' },
    { valor: stockBajo.length, texto: 'con stock bajo' },
    { valor: UI.soles(inventario), texto: 'valor del inventario' },
  ];
  document.getElementById('indicadores').innerHTML = indicadores
    .map((i) => `<div class="tarjeta indicador"><strong>${i.valor}</strong><span>${i.texto}</span></div>`)
    .join('');

  const ICONOS = { Abarrotes: '🌾', Bebidas: '🥤', 'Lácteos': '🥛', Limpieza: '🧴' };
  document.getElementById('categorias-destacadas').innerHTML = categorias.map((c) => {
    const n = productos.filter((p) => p.categoriaId === c.id).length;
    return `<a class="tarjeta categoria-destacada" href="categorias.html">
      <span class="icono" aria-hidden="true">${ICONOS[c.nombre] ?? '🏷️'}</span>
      <h3>${UI.escapar(c.nombre)}</h3>
      <p>${n} producto${n === 1 ? '' : 's'}</p>
    </a>`;
  }).join('');
})();
