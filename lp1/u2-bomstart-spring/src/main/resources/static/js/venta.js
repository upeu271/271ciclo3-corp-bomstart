// S10: filas dinámicas del detalle de la venta y vista previa del total.
// El servidor vuelve a calcular todo con los precios de la base de datos: esto es solo ayuda visual.
document.addEventListener('DOMContentLoaded', () => {
  const cuerpo = document.querySelector('[data-filas]');
  if (!cuerpo) return;
  const soles = (n) => 'S/ ' + n.toFixed(2);

  // Vuelve a numerar los name: detalles[0]..., detalles[1]... (Spring los necesita seguidos)
  function renumerar() {
    cuerpo.querySelectorAll('[data-fila]').forEach((fila, i) => {
      fila.querySelectorAll('[name^="detalles["]').forEach((campo) => {
        campo.name = campo.name.replace(/detalles\[\d+\]/, 'detalles[' + i + ']');
      });
    });
  }

  function calcular() {
    let total = 0;
    cuerpo.querySelectorAll('[data-fila]').forEach((fila) => {
      const opcion = fila.querySelector('[data-producto]').selectedOptions[0];
      const cantidad = parseInt(fila.querySelector('[data-cantidad]').value, 10) || 0;
      const precio = opcion && opcion.dataset.precio ? parseFloat(opcion.dataset.precio) : null;
      const stock = opcion && opcion.dataset.stock ? parseInt(opcion.dataset.stock, 10) : null;
      const info = fila.querySelector('[data-stock-info]');
      fila.querySelector('[data-precio-celda]').textContent = precio === null ? '—' : soles(precio);
      if (precio === null) {
        fila.querySelector('[data-subtotal]').textContent = '—';
        info.textContent = '';
        fila.classList.remove('table-danger');
        return;
      }
      const subtotal = precio * cantidad;
      total += subtotal;
      fila.querySelector('[data-subtotal]').textContent = soles(subtotal);
      const falta = cantidad > stock;
      info.textContent = 'Stock: ' + stock + (falta ? ' · no alcanza' : '');
      fila.classList.toggle('table-danger', falta);
    });
    document.querySelector('[data-total]').textContent = soles(total);
  }

  document.querySelector('[data-agregar-fila]').addEventListener('click', () => {
    const modelo = cuerpo.querySelector('[data-fila]');
    const nueva = modelo.cloneNode(true);
    nueva.querySelector('[data-producto]').value = '';
    nueva.querySelector('[data-cantidad]').value = 1;
    cuerpo.append(nueva);
    renumerar();
    calcular();
    nueva.querySelector('[data-producto]').focus();
  });

  // Delegación de eventos: un solo listener para todas las filas, también las nuevas
  cuerpo.addEventListener('click', (e) => {
    const boton = e.target.closest('[data-quitar-fila]');
    if (!boton) return;
    const filas = cuerpo.querySelectorAll('[data-fila]');
    if (filas.length === 1) { // siempre queda una fila: se limpia en lugar de quitarla
      filas[0].querySelector('[data-producto]').value = '';
      filas[0].querySelector('[data-cantidad]').value = 1;
    } else {
      boton.closest('[data-fila]').remove();
      renumerar();
    }
    calcular();
  });
  cuerpo.addEventListener('input', calcular);
  cuerpo.addEventListener('change', calcular);
  calcular();
});
