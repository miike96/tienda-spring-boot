// ══════════════════════════════════════════════════════
//  TEMA (MODO OSCURO / CLARO)
// ══════════════════════════════════════════════════════

const html = document.documentElement;

// Aplica el tema guardado antes del primer pintado para evitar parpadeo.
(function applyTheme() {
  const saved = localStorage.getItem('tienda-theme') || 'light';
  html.setAttribute('data-bs-theme', saved);
  document.getElementById('theme-icon').className =
    saved === 'dark' ? 'fa-solid fa-sun' : 'fa-solid fa-moon';
})();

/** Alterna entre modo claro y oscuro y persiste la preferencia en localStorage. */
function toggleTheme() {
  const next = html.getAttribute('data-bs-theme') === 'dark' ? 'light' : 'dark';
  html.setAttribute('data-bs-theme', next);
  localStorage.setItem('tienda-theme', next);
  document.getElementById('theme-icon').className =
    next === 'dark' ? 'fa-solid fa-sun' : 'fa-solid fa-moon';
}

// ══════════════════════════════════════════════════════
//  CAMBIO ENTRE FORMULARIOS (LOGIN ↔ REGISTRO)
// ══════════════════════════════════════════════════════

/**
 * Muestra el formulario de registro y oculta el de login.
 * Actualiza la cabecera dinámica de la tarjeta con el icono y textos del registro.
 */
function mostrarRegistro() {
  document.getElementById('form-login').classList.add('d-none');
  document.getElementById('form-registro').classList.remove('d-none');
  document.getElementById('header-icon').className       = 'fa-solid fa-user-plus';
  document.getElementById('header-title').textContent    = STRINGS.login.headerTituloRegistro;
  document.getElementById('header-subtitle').textContent = STRINGS.login.headerSubtituloRegistro;
  document.getElementById('alert-registro').classList.add('d-none');
  document.getElementById('reg-username').focus();
}

/**
 * Muestra el formulario de login y oculta el de registro.
 * Restaura la cabecera dinámica con el icono y textos de la aplicación.
 */
function mostrarLogin() {
  document.getElementById('form-registro').classList.add('d-none');
  document.getElementById('form-login').classList.remove('d-none');
  document.getElementById('header-icon').className       = 'fa-solid fa-store';
  document.getElementById('header-title').textContent    = STRINGS.login.headerTituloLogin;
  document.getElementById('header-subtitle').textContent = STRINGS.login.headerSubtituloLogin;
  document.getElementById('alert-error').classList.add('d-none');
  document.getElementById('username').focus();
}

// ══════════════════════════════════════════════════════
//  MOSTRAR / OCULTAR CONTRASEÑA
// ══════════════════════════════════════════════════════

/**
 * Alterna la visibilidad del campo de contraseña entre texto plano y oculto.
 * Cambia el icono del ojito según el estado.
 * @param {string} inputId - ID del input de contraseña.
 * @param {string} iconId  - ID del icono <i> del botón.
 */
function togglePass(inputId, iconId) {
  const input = document.getElementById(inputId);
  const icon  = document.getElementById(iconId);
  if (input.type === 'password') {
    input.type     = 'text';
    icon.className = 'fa-solid fa-eye-slash';
  } else {
    input.type     = 'password';
    icon.className = 'fa-solid fa-eye';
  }
}

// ══════════════════════════════════════════════════════
//  LOGIN
// ══════════════════════════════════════════════════════

/**
 * Procesa el formulario de inicio de sesión.
 * Envía las credenciales al endpoint de Spring Security (/api/auth/login)
 * como application/x-www-form-urlencoded (formato que espera formLogin).
 * - Si el login es correcto → redirige a /index.html.
 * - Si falla → muestra el mensaje de error del servidor o uno genérico.
 */
async function doLogin() {
  const username = document.getElementById('username').value.trim();
  const password = document.getElementById('password').value;
  const btn      = document.getElementById('btn-login');
  const errBox   = document.getElementById('alert-error');
  const errMsg   = document.getElementById('error-msg');

  errBox.classList.add('d-none');

  if (!username || !password) {
    errMsg.textContent = STRINGS.login.errorCamposVacios;
    errBox.classList.remove('d-none');
    return;
  }

  btn.classList.add('loading');
  btn.disabled = true;

  const params = new URLSearchParams();
  params.append('username', username);
  params.append('password', password);

  try {
    const res = await fetch('/api/auth/login', { method: 'POST', body: params });

    if (res.ok) {
      window.location.href = '/index.html';
    } else {
      const data = await res.json().catch(() => ({}));
      errMsg.textContent = data.error || STRINGS.login.errorCredenciales;
      errBox.classList.remove('d-none');
      document.getElementById('password').value = '';
      document.getElementById('password').focus();
    }
  } catch {
    errMsg.textContent = STRINGS.login.errorRed;
    errBox.classList.remove('d-none');
  } finally {
    btn.classList.remove('loading');
    btn.disabled = false;
  }
}

// ══════════════════════════════════════════════════════
//  REGISTRO
// ══════════════════════════════════════════════════════

/**
 * Procesa el formulario de registro de un nuevo usuario.
 * Valida los campos en el cliente antes de enviar al servidor.
 * El servidor también valida con @Valid + Bean Validation (doble capa de seguridad).
 * - Si el registro es correcto → muestra mensaje de éxito y vuelve al login.
 * - Si el username ya existe → muestra el error 409 del servidor.
 */
async function doRegistro() {
  const username  = document.getElementById('reg-username').value.trim();
  const password  = document.getElementById('reg-password').value;
  const password2 = document.getElementById('reg-password2').value;
  const btn       = document.getElementById('btn-registro');

  mostrarAlertaRegistro('', '', true); // ocultar alerta previa

  if (!username || !password || !password2) {
    mostrarAlertaRegistro('danger', STRINGS.registro.errorCamposVacios);
    return;
  }
  if (password !== password2) {
    mostrarAlertaRegistro('danger', STRINGS.registro.errorPasswordsNoCoinciden);
    return;
  }
  if (password.length < 6) {
    mostrarAlertaRegistro('danger', STRINGS.registro.errorPasswordCorta);
    return;
  }

  btn.classList.add('loading');
  btn.disabled = true;

  try {
    const res  = await fetch('/api/auth/registro', {
      method:  'POST',
      headers: { 'Content-Type': 'application/json' },
      body:    JSON.stringify({ username, password })
    });
    const data = await res.json();

    if (res.ok) {
      mostrarAlertaRegistro('success', STRINGS.registro.exitoCuentaCreada);
      // Espera 1.8 s, vuelve al login y rellena el usuario para facilitar el acceso.
      setTimeout(() => {
        mostrarLogin();
        document.getElementById('username').value = username;
        document.getElementById('password').focus();
      }, 1800);
    } else {
      mostrarAlertaRegistro('danger', data.error || STRINGS.registro.errorRegistro);
    }
  } catch {
    mostrarAlertaRegistro('danger', STRINGS.registro.errorRed);
  } finally {
    btn.classList.remove('loading');
    btn.disabled = false;
  }
}

// ══════════════════════════════════════════════════════
//  HELPERS
// ══════════════════════════════════════════════════════

/**
 * Muestra u oculta la alerta del formulario de registro.
 * @param {string}  tipo   - Clase Bootstrap ('danger', 'success', etc.).
 * @param {string}  mensaje - Texto a mostrar.
 * @param {boolean} [ocultar=false] - Si es true, solo oculta la alerta.
 */
function mostrarAlertaRegistro(tipo, mensaje, ocultar = false) {
  const box = document.getElementById('alert-registro');
  const msg = document.getElementById('registro-msg');
  if (ocultar) { box.className = 'alert alert-login d-none'; return; }
  box.className    = `alert alert-${tipo} alert-login`;
  msg.textContent  = mensaje;
}

// ══════════════════════════════════════════════════════
//  REDIRECCIÓN AUTOMÁTICA
// ══════════════════════════════════════════════════════

// Si el usuario ya tiene sesión activa al cargar login.html,
// lo redirige directamente al dashboard para evitar una pantalla innecesaria.
fetch('/api/auth/me')
  .then(r => r.json())
  .then(data => { if (data.authenticated) window.location.href = '/index.html'; })
  .catch(() => {});
