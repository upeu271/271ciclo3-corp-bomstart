// Confirmación de eliminación con el modal de Bootstrap.
// El botón de cada fila trae data-url y data-nombre; aquí los copiamos al formulario del modal.
document.addEventListener('DOMContentLoaded', () => {
  const modal = document.getElementById('modalEliminar');
  if (!modal) return;
  modal.addEventListener('show.bs.modal', (evento) => {
    const boton = evento.relatedTarget;              // el botón que abrió el modal
    modal.querySelector('[data-form-eliminar]').action = boton.dataset.url;
    modal.querySelector('[data-nombre-eliminar]').textContent = boton.dataset.nombre;
  });
});
