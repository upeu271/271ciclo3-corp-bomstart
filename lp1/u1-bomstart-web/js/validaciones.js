/**
 * Validación de formularios del lado del cliente (S3).
 *
 * Combina la validación nativa de HTML5 (required, min, pattern...) con reglas propias.
 * Ojo: el cliente valida para ayudar al usuario; el servidor (Unidad 2) vuelve a validar
 * porque cualquiera puede saltarse el JavaScript.
 */
const Validaciones = {
  /**
   * Reglas propias por campo. Cada regla recibe el valor y el formulario y devuelve
   * un mensaje de error, o '' si el valor es válido.
   */
  reglasProducto: {
    codigo: (v) => (/^[A-Z]{3}-\d{3}$/.test(v) ? '' : 'Usa el formato AAA-000, por ejemplo BEB-003.'),
    nombre: (v) => (v.trim().length >= 3 ? '' : 'Escribe al menos 3 caracteres.'),
    precio: (v) => (Number(v) > 0 ? '' : 'El precio debe ser mayor que 0.'),
    stock: (v) => (Number.isInteger(Number(v)) && Number(v) >= 0 ? '' : 'El stock es un entero desde 0.'),
    categoriaId: (v) => (v ? '' : 'Elige una categoría.'),
  },

  /** Valida un campo, marca su estado con las clases es-valido / es-invalido y devuelve true si es válido. */
  validarCampo(campo, reglas) {
    let mensaje = '';
    const v = campo.validity; // validación nativa de HTML5 primero, con mensajes en español
    if (v.valueMissing) mensaje = 'Este campo es obligatorio.';
    else if (v.typeMismatch) mensaje = 'El formato no es válido.';
    else if (v.rangeUnderflow) mensaje = `El mínimo es ${campo.min}.`;
    else if (v.rangeOverflow) mensaje = `El máximo es ${campo.max}.`;
    else if (v.stepMismatch) mensaje = 'El valor no respeta el incremento permitido.';
    else if (v.tooLong) mensaje = `Máximo ${campo.maxLength} caracteres.`;
    else if (reglas[campo.name]) mensaje = reglas[campo.name](campo.value, campo.form);
    campo.classList.toggle('es-invalido', mensaje !== '');
    campo.classList.toggle('es-valido', mensaje === '');
    campo.setAttribute('aria-invalid', String(mensaje !== ''));
    const ayuda = campo.closest('.campo')?.querySelector('.ayuda-error');
    if (ayuda) ayuda.textContent = mensaje;
    return mensaje === '';
  },

  /** Valida en vivo (evento input y blur) y al enviar. Devuelve una función que valida todo. */
  activar(formulario, reglas) {
    // Solo se validan los campos obligatorios o con regla propia (un checkbox opcional no se marca).
    const campos = [...formulario.querySelectorAll('input, select, textarea')]
      .filter((c) => c.name && c.type !== 'hidden' && (c.required || reglas[c.name]));
    campos.forEach((campo) => {
      campo.addEventListener('blur', () => Validaciones.validarCampo(campo, reglas));
      campo.addEventListener('input', () => {
        if (campo.classList.contains('es-invalido') || campo.classList.contains('es-valido')) {
          Validaciones.validarCampo(campo, reglas);
        }
      });
    });
    return () => campos.map((c) => Validaciones.validarCampo(c, reglas)).every(Boolean);
  },

  /** Quita las marcas de validación (al limpiar o abrir el formulario). */
  limpiar(formulario) {
    formulario.querySelectorAll('.es-valido, .es-invalido').forEach((c) => c.classList.remove('es-valido', 'es-invalido'));
    formulario.querySelectorAll('.ayuda-error').forEach((a) => { a.textContent = ''; });
  },
};
