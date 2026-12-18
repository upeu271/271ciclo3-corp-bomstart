/**
 * Login (interfaz, S2-S3). Solo valida el formulario en el cliente.
 * La autenticación real (usuarios, hash de contraseñas, sesiones) llega en la Unidad 3, en el servidor.
 */
(function () {
  const formulario = document.getElementById('form-login');
  const verClave = document.getElementById('ver-clave');
  const reglas = {
    usuario: (v) => (/^[a-z0-9._]{4,20}$/.test(v) ? '' : 'De 4 a 20 caracteres: minúsculas, números, punto o guion bajo.'),
    clave: (v) => (v.length >= 8 ? '' : 'La contraseña tiene al menos 8 caracteres.'),
  };
  const validarTodo = Validaciones.activar(formulario, reglas);

  verClave.addEventListener('click', () => {
    const campo = formulario.clave;
    const mostrar = campo.type === 'password';
    campo.type = mostrar ? 'text' : 'password';
    verClave.textContent = mostrar ? '🙈' : '👁';
    verClave.setAttribute('aria-label', mostrar ? 'Ocultar contraseña' : 'Mostrar contraseña');
  });

  formulario.addEventListener('submit', (evento) => {
    evento.preventDefault();
    if (!validarTodo()) return;
    UI.avisar('Formulario válido. En la Unidad 3 este envío irá al servidor para iniciar sesión.', 'info');
  });
})();
