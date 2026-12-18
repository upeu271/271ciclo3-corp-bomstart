/**
 * Comportamiento común de todas las páginas (S3):
 * - abre y cierra el menú en el celular,
 * - marca el enlace de la página actual,
 * - hace aparecer con animación los bloques .revelar al hacer scroll.
 */
(function () {
  const boton = document.querySelector('.boton-menu');
  const menu = document.getElementById('menu');

  if (boton && menu) {
    boton.addEventListener('click', () => {
      const abierto = menu.classList.toggle('abierto');
      boton.setAttribute('aria-expanded', String(abierto));
      boton.textContent = abierto ? '✕' : '☰';
    });
  }

  // El <body data-pagina="productos"> dice qué enlace marcar
  const pagina = document.body.dataset.pagina;
  document.querySelectorAll('[data-ruta]').forEach((enlace) => {
    if (enlace.dataset.ruta === pagina) enlace.setAttribute('aria-current', 'page');
  });

  // IntersectionObserver avisa cuando un elemento entra en la pantalla
  const bloques = document.querySelectorAll('.revelar');
  if ('IntersectionObserver' in window) {
    const observador = new IntersectionObserver((entradas) => {
      entradas.forEach((entrada) => {
        if (entrada.isIntersecting) {
          entrada.target.classList.add('visible');
          observador.unobserve(entrada.target);
        }
      });
    }, { threshold: 0.15 });
    bloques.forEach((b) => observador.observe(b));
  } else {
    bloques.forEach((b) => b.classList.add('visible'));
  }
})();
