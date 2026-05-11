// ══════════════════════════════════════════════════════
//  STRINGS — Todos los textos visibles al usuario
//  Modifica aquí; no toques app.js ni login.js para cambiar mensajes.
// ══════════════════════════════════════════════════════
const STRINGS = {

  // ── Página de login ────────────────────────────────
  login: {
    headerTituloLogin:     'TiendaDev',
    headerSubtituloLogin:  'Panel de gestión · Spring Boot',
    headerTituloRegistro:  'Crear cuenta',
    headerSubtituloRegistro: 'Regístrate para comprar en TiendaDev',
    errorCamposVacios:     'Introduce usuario y contraseña.',
    errorCredenciales:     'Usuario o contraseña incorrectos.',
    errorRed:              'Error de red. Comprueba que la aplicación está activa.',
  },

  // ── Formulario de registro ─────────────────────────
  registro: {
    errorCamposVacios:       'Rellena todos los campos.',
    errorPasswordsNoCoinciden: 'Las contraseñas no coinciden.',
    errorPasswordCorta:      'La contraseña debe tener al menos 6 caracteres.',
    exitoCuentaCreada:       '✅ Cuenta creada. Ahora puedes iniciar sesión.',
    errorRegistro:           'Error al registrar el usuario.',
    errorRed:                'Error de red. Comprueba que la aplicación está activa.',
  },

  // ── Sidebar / perfil de usuario ────────────────────
  sidebar: {
    rolAdmin:       '🔑 Administrador',
    rolUsuario:     '👤 Usuario',
    nombreInvitado: 'Invitado',
    rolInvitado:    'Sin sesión iniciada',
    temaClaro:      'Modo claro',
    temaOscuro:     'Modo oscuro',
  },

  // ── Carrito ────────────────────────────────────────
  carrito: {
    vacio:       'Sin productos seleccionados',
    vacioPanel:  '<p class="text-muted text-center mt-4 small"><i class="fa-solid fa-cart-shopping fa-2x mb-2 d-block opacity-25"></i>Tu carrito está vacío</p>',
  },

  // ── Badges de stock ────────────────────────────────
  stock: {
    agotado: 'Agotado',
    bajo:    'Bajo',
    ok:      'OK',
  },

  // ── Portal de pago ─────────────────────────────────
  pago: {
    errorNombreCiudad: 'Por favor rellena el nombre y la ciudad.',
    procesando:        'Procesando pago...',
    exitoTitulo:       '¡Pago realizado con éxito!',
    exitoBoton:        'Nuevo pedido',
    errorTitulo:       'Error al procesar el pago',
    errorReintentar:   'Intentar de nuevo',
  },

  // ── Panel de administración ────────────────────────
  admin: {
    modalTituloEditar:      'Editar producto',
    modalTituloNuevo:       'Añadir producto',
    errorNombreObligatorio: 'El nombre es obligatorio.',
    errorPrecioInvalido:    'El precio debe ser mayor que 0.',
    errorStockNegativo:     'El stock no puede ser negativo.',
    errorEliminarProducto:  'No se pudo eliminar el producto.',
    confirmEliminar:        nombre => `¿Eliminar "${nombre}"? Esta acción no se puede deshacer.`,
    errorRed:               'Error de red.',
  },

  // ── Chatbot ────────────────────────────────────────
  chatbot: {
    saludoInicial:
      '¡Hola! Soy el asistente de TiendaDev 🤖<br>' +
      'Puedo ayudarte a encontrar productos, consultar precios o comprobar el stock.<br>' +
      '<em>Prueba: "¿Tienes teclados?", "Precio del Clean Code", "Qué categorías hay"...</em>',
    saludo:           '¡Hola! ¿En qué puedo ayudarte? 😊',
    gracias:          '¡Con mucho gusto! ¿Necesitas algo más?',
    sinResultado:     'No encontré lo que buscas. Prueba con términos como "camiseta", "teclado", "libro" o pregunta: "¿Cuánto cuesta el ratón?"',
    sinResultadoPrecio: 'No encontré ningún producto con ese nombre. Intenta con términos más concretos como "teclado" o "clean code".',
    sinResultadoStock:  'No encontré ese producto. Intenta con el nombre completo o parte de él.',
    sinCat:           cat => `No hay productos disponibles en <strong>${cat}</strong>.`,
    headerCat:        cat => `Productos en <strong>${cat}</strong>:<br>`,
    verCatalogo:      n   => `Tenemos <strong>${n} productos</strong> en el catálogo. <a href="#" onclick="switchTab('productos');toggleChatbot();return false;">Ver catálogo completo</a>`,
  },
};
