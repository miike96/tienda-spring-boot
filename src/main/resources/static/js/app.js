// ══════════════════════════════════════════════════════
//  ESTADO GLOBAL
// ══════════════════════════════════════════════════════

/** Listado completo de productos cargado desde la API. @type {Array} */
let allProductos = [];

/** Listado completo de pedidos cargado desde la API. @type {Array} */
let allPedidos   = [];

/**
 * Carrito de compra en memoria.
 * Clave: id del producto. Valor: { producto, cantidad }.
 * @type {Object.<number, {producto: Object, cantidad: number}>}
 */
let cart = {};

/**
 * Usuario autenticado actualmente.
 * @type {{authenticated: boolean, username: string|null, roles: string, isAdmin: boolean}|null}
 */
let currentUser = null;

/** Instancia del mapa Leaflet. Se inicializa al abrir el tab por primera vez. @type {Object|null} */
let leafletMap  = null;

/** Instancias de Chart.js (una por gráfico) para poder destruirlas antes de redibujar. */
let chartCateg  = null;
let chartStock  = null;
let chartVentas = null;

/** Categorías disponibles en BD; se cargan al abrir el panel de admin. @type {Array} */
let categoriasDisponibles = [];

/** Coordenadas geográficas de ciudades españolas para el mapa Leaflet. */
const COORDS = {
  "Madrid":     [40.4168, -3.7038], "Barcelona": [41.3851,  2.1734],
  "Valencia":   [39.4699, -0.3763], "Sevilla":   [37.3891, -5.9845],
  "Bilbao":     [43.2627, -2.9253], "Zaragoza":  [41.6488, -0.8891],
  "Málaga":     [36.7213, -4.4214], "Murcia":    [37.9922, -1.1308],
  "Alicante":   [38.3452, -0.4810], "Córdoba":   [37.8882, -4.7794],
  "Valladolid": [41.6523, -4.7245], "Palma":     [39.5696,  2.6502]
};

// ══════════════════════════════════════════════════════
//  SIDEBAR
// ══════════════════════════════════════════════════════

/** Abre el sidebar deslizante y bloquea el scroll del body. */
function openSidebar() {
  document.getElementById('sidebar').classList.add('open');
  document.getElementById('sidebarBackdrop').classList.add('open');
  document.body.style.overflow = 'hidden';
}

/** Cierra el sidebar y restaura el scroll del body. */
function closeSidebar() {
  document.getElementById('sidebar').classList.remove('open');
  document.getElementById('sidebarBackdrop').classList.remove('open');
  document.body.style.overflow = '';
}

/**
 * Actualiza los contadores de estadísticas del sidebar
 * (productos, pedidos, categorías y total de ventas).
 * Solo se muestra para ROLE_ADMIN; para el resto la sección está oculta.
 */
function updateSidebarStats() {
  const cats   = new Set(allProductos.map(p => p.categoriaNombre).filter(Boolean));
  const ventas = allPedidos.reduce((s, p) => s + parseFloat(p.total || 0), 0);
  document.getElementById('sb-productos').textContent  = allProductos.length;
  document.getElementById('sb-pedidos').textContent    = allPedidos.length;
  document.getElementById('sb-categorias').textContent = cats.size;
  document.getElementById('sb-ventas').textContent     = ventas.toFixed(2) + ' €';
}

/**
 * Actualiza la sección de perfil de usuario en el pie del sidebar:
 * avatar, nombre, rol y visibilidad del botón de logout/login.
 */
function updateSidebarUser() {
  const u         = currentUser;
  const loggedIn  = u?.authenticated;
  const avatar    = document.getElementById('sb-avatar');
  const username  = document.getElementById('sb-username');
  const role      = document.getElementById('sb-role');
  const logoutBtn = document.getElementById('sb-logout-btn');
  const loginBtn  = document.getElementById('sb-login-btn');

  if (loggedIn) {
    avatar.textContent   = u.username[0].toUpperCase();
    username.textContent = u.username;
    role.textContent     = u.isAdmin ? STRINGS.sidebar.rolAdmin : STRINGS.sidebar.rolUsuario;
    if (logoutBtn) logoutBtn.style.display = '';
    if (loginBtn)  loginBtn.style.display  = 'none';
  } else {
    avatar.textContent   = '👤';
    username.textContent = STRINGS.sidebar.nombreInvitado;
    role.textContent     = STRINGS.sidebar.rolInvitado;
    if (logoutBtn) logoutBtn.style.display = 'none';
    if (loginBtn)  loginBtn.style.display  = '';
  }
}

/**
 * Marca como activo el enlace del sidebar correspondiente al tab visible.
 * @param {string} tab - Nombre del tab activo (ej. 'productos', 'dashboard').
 */
function updateSidebarActiveLink(tab) {
  document.querySelectorAll('[data-sidebar-tab]').forEach(el => {
    el.classList.toggle('active', el.dataset.sidebarTab === tab);
  });
}

// ══════════════════════════════════════════════════════
//  TEMA (MODO OSCURO / CLARO)
// ══════════════════════════════════════════════════════

/**
 * Sincroniza los iconos del botón de tema en la navbar y en el sidebar
 * con el tema activo ('dark' | 'light').
 * @param {string} theme - Tema actual.
 */
function updateThemeIcons(theme) {
  const dark    = theme === 'dark';
  const navBtn  = document.getElementById('theme-toggle');
  const sbIcon  = document.getElementById('sidebar-theme-icon');
  const sbLabel = document.getElementById('sidebar-theme-label');
  if (navBtn)  navBtn.innerHTML    = dark ? '<i class="fa-solid fa-sun"></i>' : '<i class="fa-solid fa-moon"></i>';
  if (sbIcon)  sbIcon.className    = dark ? 'fa-solid fa-sun' : 'fa-solid fa-moon';
  if (sbLabel) sbLabel.textContent = dark ? STRINGS.sidebar.temaClaro : STRINGS.sidebar.temaOscuro;
}

/** Alterna entre modo claro y oscuro y guarda la preferencia en localStorage. */
function toggleTheme() {
  const html = document.documentElement;
  const next = html.getAttribute('data-bs-theme') === 'dark' ? 'light' : 'dark';
  html.setAttribute('data-bs-theme', next);
  localStorage.setItem('tienda-theme', next);
  updateThemeIcons(next);
}

// Aplica el tema guardado en localStorage antes de que el DOM esté completo
// para evitar el parpadeo de tema al cargar la página.
(function () {
  const saved = localStorage.getItem('tienda-theme') || 'light';
  document.documentElement.setAttribute('data-bs-theme', saved);
  document.addEventListener('DOMContentLoaded', () => updateThemeIcons(saved));
})();

// ══════════════════════════════════════════════════════
//  AUTENTICACIÓN
// ══════════════════════════════════════════════════════

/**
 * Consulta al backend el usuario de la sesión activa (/api/auth/me)
 * y actualiza `currentUser`. Si la petición falla, trata al usuario como invitado.
 * Llama a `updateAuthUI()` tras actualizar el estado.
 */
async function checkAuth() {
  try {
    const res  = await fetch('/api/auth/me');
    const data = await res.json();
    currentUser = {
      authenticated: data.authenticated === true,
      username:      data.username || null,
      roles:         data.roles    || '',
      isAdmin:       (data.roles || '').includes('ROLE_ADMIN')
    };
  } catch {
    currentUser = { authenticated: false, username: null, roles: '', isAdmin: false };
  }
  updateAuthUI();
}

/**
 * Actualiza toda la interfaz según el rol del usuario actual.
 *
 * Tabla de visibilidad:
 * - INVITADO  → solo "Productos" (catálogo de solo lectura)
 * - ROLE_USER → "Productos" + "Tienda / Pago"
 * - ROLE_ADMIN → todo (Dashboard, Mapa, Pedidos, Tienda, Productos, Admin)
 */
function updateAuthUI() {
  const loggedIn = currentUser?.authenticated;
  const isAdmin  = currentUser?.isAdmin;

  // ── Navbar: badge de usuario y botón Entrar ──────────
  const badge = document.getElementById('nav-username');
  if (loggedIn) {
    badge.textContent = currentUser.username;
    badge.classList.remove('d-none');
  } else {
    badge.classList.add('d-none');
  }
  document.getElementById('btn-login-nav').classList.toggle('d-none', loggedIn);
  document.getElementById('btn-cart-nav').classList.toggle('d-none', !loggedIn);

  // ── Navbar: tabs solo para ROLE_ADMIN ────────────────
  document.getElementById('li-tab-dashboard').classList.toggle('d-none', !isAdmin);
  document.getElementById('li-tab-mapa').classList.toggle('d-none', !isAdmin);
  document.getElementById('li-tab-pedidos').classList.toggle('d-none', !isAdmin);
  document.getElementById('nav-admin-tab').classList.toggle('d-none', !isAdmin);

  // ── Navbar: tab Tienda solo para autenticados ────────
  document.getElementById('li-tab-pago').classList.toggle('d-none', !loggedIn);

  // ── Portal de pago: banner invitado vs. formulario ───
  const guestBanner = document.getElementById('guest-banner');
  const portalCard  = document.querySelector('#tab-pago .portal-card');
  if (guestBanner && portalCard) {
    guestBanner.classList.toggle('d-none', loggedIn);
    portalCard.classList.toggle('d-none', !loggedIn);
  }

  // ── Sidebar: perfil de usuario ───────────────────────
  updateSidebarUser();

  // ── Sidebar: links solo para ROLE_ADMIN ─────────────
  ['dashboard', 'mapa', 'pedidos'].forEach(tab => {
    document.querySelector(`[data-sidebar-tab="${tab}"]`)?.classList.toggle('d-none', !isAdmin);
  });
  document.getElementById('sidebar-admin-link').classList.toggle('d-none', !isAdmin);

  // ── Sidebar: link Tienda solo para autenticados ──────
  document.querySelector('[data-sidebar-tab="pago"]')?.classList.toggle('d-none', !loggedIn);

  // ── Sidebar: estadísticas de negocio (solo admin) ────
  document.getElementById('sb-stats-section')?.classList.toggle('d-none', !isAdmin);
}

/**
 * Cierra la sesión del usuario contra el backend y redirige al login.
 * Usa fetch con método POST sobre /api/auth/logout (gestionado por Spring Security).
 */
async function doLogout() {
  await fetch('/api/auth/logout', { method: 'POST' }).catch(() => {});
  window.location.href = '/login.html';
}

// ══════════════════════════════════════════════════════
//  NAVEGACIÓN ENTRE TABS
// ══════════════════════════════════════════════════════

/**
 * Muestra el panel de contenido del tab indicado y oculta el resto.
 * Además activa el enlace correspondiente en navbar y sidebar,
 * y dispara la carga diferida de datos (mapa, tabla de productos, etc.).
 * @param {string} name - Identificador del tab ('dashboard', 'productos', 'pago', etc.).
 */
function switchTab(name) {
  document.querySelectorAll('[data-tab]').forEach(l => l.classList.remove('active'));
  document.querySelector(`[data-tab="${name}"]`)?.classList.add('active');
  updateSidebarActiveLink(name);
  document.querySelectorAll('[id^="tab-"]').forEach(t => t.style.display = 'none');
  document.getElementById('tab-' + name).style.display = 'block';

  if (name === 'mapa'     && !leafletMap) iniciarMapa();
  if (name === 'productos') renderTablaProductos();
  if (name === 'pedidos')   renderTablaPedidos();
  if (name === 'pago')      renderShopProducts();
  if (name === 'admin')     renderAdminProductos();
}

// Registra el listener de clic en todos los tabs de la navbar.
document.querySelectorAll('[data-tab]').forEach(link => {
  link.addEventListener('click', e => {
    e.preventDefault();
    switchTab(link.dataset.tab);
  });
});

// ══════════════════════════════════════════════════════
//  CARGA DE DATOS
// ══════════════════════════════════════════════════════

/**
 * Carga en paralelo estadísticas, productos y pedidos desde la API.
 * Una vez obtenidos, actualiza todas las vistas (stat cards, gráficos, tablas, sidebar).
 */
async function cargarTodo() {
  try {
    const [statsRes, prodRes, pedRes] = await Promise.all([
      fetch('/api/stats'),
      fetch('/api/productos'),
      fetch('/api/pedidos')
    ]);
    const stats  = await statsRes.json();
    allProductos = await prodRes.json();
    allPedidos   = await pedRes.json();

    renderStats(stats);
    renderChartCategoria(stats.productosPorCategoria);
    renderChartStock(stats.productosConStock, stats.productosAgotados);
    renderChartVentas(stats.ventasPorCiudad);
    renderTablaProductos();
    renderTablaPedidos();
    updateSidebarStats();
  } catch (err) {
    console.error('Error cargando datos:', err);
  }
}

/**
 * Carga el listado de categorías desde la API y lo guarda en `categoriasDisponibles`.
 * Se llama bajo demanda (al abrir el modal de producto por primera vez).
 */
async function cargarCategorias() {
  try {
    const res = await fetch('/api/categorias');
    categoriasDisponibles = await res.json();
  } catch { /* silencio */ }
}

// ══════════════════════════════════════════════════════
//  STAT CARDS
// ══════════════════════════════════════════════════════

/**
 * Rellena las tarjetas de estadísticas del dashboard
 * con los totales recibidos del endpoint /api/stats.
 * @param {{totalProductos: number, totalPedidos: number, totalVentas: number, productosAgotados: number}} stats
 */
function renderStats(stats) {
  document.getElementById('stat-productos').textContent = stats.totalProductos;
  document.getElementById('stat-pedidos').textContent   = stats.totalPedidos;
  document.getElementById('stat-ventas').textContent    = stats.totalVentas.toFixed(2) + ' €';
  document.getElementById('stat-agotados').textContent  = stats.productosAgotados;
}

// ══════════════════════════════════════════════════════
//  GRÁFICOS
// ══════════════════════════════════════════════════════

/**
 * Dibuja (o redibuja) el gráfico de barras de productos por categoría.
 * Destruye la instancia anterior si existe para evitar fugas de memoria.
 * @param {Array<{categoria: string, cantidad: number}>} data
 */
function renderChartCategoria(data) {
  if (chartCateg) chartCateg.destroy();
  const ctx = document.getElementById('chartCategoria').getContext('2d');
  chartCateg = new Chart(ctx, {
    type: 'bar',
    data: {
      labels: data.map(d => d.categoria),
      datasets: [{
        label: 'Productos',
        data: data.map(d => d.cantidad),
        backgroundColor: ['#5c6bc0', '#26a69a', '#ff7043'],
        borderRadius: 8
      }]
    },
    options: { plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true, ticks: { stepSize: 1 } } } }
  });
}

/**
 * Dibuja (o redibuja) el gráfico de tipo donut con el estado del stock.
 * @param {number} conStock   - Número de productos con stock > 0.
 * @param {number} agotados   - Número de productos con stock = 0.
 */
function renderChartStock(conStock, agotados) {
  if (chartStock) chartStock.destroy();
  const ctx = document.getElementById('chartStock').getContext('2d');
  chartStock = new Chart(ctx, {
    type: 'doughnut',
    data: {
      labels: ['Con stock', 'Sin stock'],
      datasets: [{ data: [conStock, agotados], backgroundColor: ['#26a69a', '#ff7043'], hoverOffset: 8 }]
    },
    options: { plugins: { legend: { position: 'bottom' } }, cutout: '65%' }
  });
}

/**
 * Dibuja (o redibuja) el gráfico de barras doble de ventas por ciudad
 * (importe en € en el eje Y izquierdo, número de pedidos en el eje Y derecho).
 * @param {Array<{ciudad: string, totalImporte: string, totalPedidos: number}>} ciudades
 */
function renderChartVentas(ciudades) {
  if (chartVentas) chartVentas.destroy();
  const ctx = document.getElementById('chartVentas').getContext('2d');
  chartVentas = new Chart(ctx, {
    type: 'bar',
    data: {
      labels: ciudades.map(c => c.ciudad),
      datasets: [
        { label: 'Importe (€)', data: ciudades.map(c => parseFloat(c.totalImporte).toFixed(2)), backgroundColor: '#5c6bc0', borderRadius: 6, yAxisID: 'y'  },
        { label: 'Pedidos',     data: ciudades.map(c => c.totalPedidos), backgroundColor: '#26a69a', borderRadius: 6, yAxisID: 'y1' }
      ]
    },
    options: {
      plugins: { legend: { position: 'top' } },
      scales: {
        y:  { beginAtZero: true, position: 'left',  title: { display: true, text: '€' } },
        y1: { beginAtZero: true, position: 'right', title: { display: true, text: 'Pedidos' }, grid: { drawOnChartArea: false } }
      }
    }
  });
}

// ══════════════════════════════════════════════════════
//  MAPA LEAFLET
// ══════════════════════════════════════════════════════

/**
 * Inicializa el mapa Leaflet con OpenStreetMap como capa base
 * y dibuja un círculo proporcional al número de pedidos por ciudad.
 * También rellena la tabla de ranking de ciudades.
 * Solo se llama la primera vez que se abre el tab 'mapa'.
 */
async function iniciarMapa() {
  leafletMap = L.map('map').setView([40.0, -3.5], 6);
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { attribution: '© OpenStreetMap' }).addTo(leafletMap);

  const stats    = await fetch('/api/stats').then(r => r.json());
  const ciudades = stats.ventasPorCiudad;
  if (!ciudades?.length) return;

  const maxPedidos = Math.max(...ciudades.map(c => c.totalPedidos));
  ciudades.forEach(c => {
    const coords = COORDS[c.ciudad];
    if (!coords) return;
    const radio = 15 + (c.totalPedidos / maxPedidos) * 35;
    L.circleMarker(coords, { radius: radio, fillColor: '#5c6bc0', color: '#fff', weight: 2, fillOpacity: .75 })
     .addTo(leafletMap)
     .bindPopup(`<strong>${c.ciudad}</strong><br>📦 ${c.totalPedidos} pedidos<br>💶 ${parseFloat(c.totalImporte).toFixed(2)} €`);
  });

  const tbody = document.getElementById('tabla-ciudades');
  ciudades.forEach((c, i) => {
    tbody.innerHTML += `
      <tr>
        <td><span class="badge bg-secondary">${i + 1}</span></td>
        <td>${c.ciudad}</td><td>${c.totalPedidos}</td>
        <td>${parseFloat(c.totalImporte).toFixed(2)} €</td>
      </tr>`;
  });
}

// ══════════════════════════════════════════════════════
//  TABLA PRODUCTOS
// ══════════════════════════════════════════════════════

/**
 * Renderiza la tabla de catálogo de productos (tab "Productos").
 * Aplica el filtro del campo de búsqueda si tiene texto.
 * Esta vista es de solo lectura para todos los roles.
 */
function renderTablaProductos() {
  const q     = document.getElementById('search-producto')?.value?.toLowerCase() || '';
  const tbody = document.getElementById('tabla-productos');
  tbody.innerHTML = '';
  allProductos
    .filter(p => p.nombre.toLowerCase().includes(q))
    .forEach(p => {
      tbody.innerHTML += `
        <tr id="prod-row-${p.id}">
          <td class="text-muted">${p.id}</td>
          <td class="fw-semibold">${p.nombre}</td>
          <td><span class="badge bg-body-secondary text-body">${p.categoriaNombre || '—'}</span></td>
          <td>${parseFloat(p.precio).toFixed(2)} €</td>
          <td>${p.stock}</td>
          <td>${stockBadge(p.stock)}</td>
        </tr>`;
    });
}

/**
 * Devuelve un badge HTML coloreado según el nivel de stock.
 * - 0 unidades → rojo "Agotado"
 * - < 5        → amarillo "Bajo (n)"
 * - ≥ 5        → verde "OK (n)"
 * @param {number} stock
 * @returns {string} HTML del badge.
 */
function stockBadge(stock) {
  if (stock === 0) return `<span class="badge badge-CANCELADO">${STRINGS.stock.agotado}</span>`;
  if (stock < 5)   return `<span class="badge badge-PENDIENTE">${STRINGS.stock.bajo} (${stock})</span>`;
  return               `<span class="badge badge-CONFIRMADO">${STRINGS.stock.ok} (${stock})</span>`;
}

/** Filtra la tabla de productos al escribir en el campo de búsqueda. */
function filtrarProductos() { renderTablaProductos(); }

// ══════════════════════════════════════════════════════
//  TABLA PEDIDOS
// ══════════════════════════════════════════════════════

/**
 * Renderiza la tabla con el historial completo de pedidos (más recientes primero).
 * Solo visible para ROLE_ADMIN.
 */
function renderTablaPedidos() {
  const tbody = document.getElementById('tabla-pedidos');
  tbody.innerHTML = '';
  document.getElementById('pedidos-count').textContent = allPedidos.length + ' pedidos';
  allPedidos.slice().reverse().forEach(p => {
    const fecha = new Date(p.fechaPedido).toLocaleDateString('es-ES',
      { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });
    tbody.innerHTML += `
      <tr>
        <td class="text-muted">${p.id}</td>
        <td class="fw-semibold">${p.clienteNombre}</td>
        <td><i class="fa-solid fa-location-dot me-1 text-muted"></i>${p.clienteCiudad || '—'}</td>
        <td class="small text-muted">${fecha}</td>
        <td>${p.lineas.length} art.</td>
        <td class="fw-semibold">${parseFloat(p.total).toFixed(2)} €</td>
        <td><span class="badge badge-${p.estado}" style="font-size:.75rem;padding:.3em .6em">${p.estado}</span></td>
      </tr>`;
  });
}

// ══════════════════════════════════════════════════════
//  CARRITO
// ══════════════════════════════════════════════════════

/**
 * Sincroniza la vista del carrito en dos lugares:
 * 1. Panel inline del portal de pago (paso 1).
 * 2. Offcanvas de la navbar.
 * Calcula el total y actualiza el badge de cantidad.
 */
function renderCart() {
  const items = Object.values(cart);
  const total = items.reduce((s, i) => s + i.cantidad * parseFloat(i.producto.precio), 0);

  // ── Carrito inline (paso 1 del portal) ──────────────
  const cartDiv  = document.getElementById('cart-items');
  const btnStep2 = document.getElementById('btn-step2');
  if (items.length === 0) {
    cartDiv.innerHTML = `<p class="text-muted small mb-1">${STRINGS.carrito.vacio}</p>`;
    document.getElementById('cart-total').textContent = '0.00';
    if (btnStep2) btnStep2.disabled = true;
  } else {
    cartDiv.innerHTML = items.map(i => `
      <div class="cart-item d-flex justify-content-between align-items-center">
        <span class="small">${i.producto.nombre}</span>
        <span class="small text-muted">${i.cantidad} × ${parseFloat(i.producto.precio).toFixed(2)} €</span>
      </div>`).join('');
    document.getElementById('cart-total').textContent = total.toFixed(2);
    if (btnStep2) btnStep2.disabled = false;
  }

  // ── Offcanvas de la navbar ───────────────────────────
  const badge      = document.getElementById('cart-badge');
  const navBody    = document.getElementById('nav-cart-body');
  const navTotal   = document.getElementById('nav-cart-total');
  const totalItems = items.reduce((s, i) => s + i.cantidad, 0);

  badge.style.display = totalItems > 0 ? 'flex' : 'none';
  badge.textContent   = totalItems > 9 ? '9+' : totalItems;

  navBody.innerHTML = items.length === 0
    ? STRINGS.carrito.vacioPanel
    : items.map(i => `
      <div class="cart-offcanvas-item d-flex justify-content-between align-items-center">
        <div>
          <div class="fw-semibold small">${i.producto.nombre}</div>
          <div class="text-muted" style="font-size:.8rem">${i.cantidad} × ${parseFloat(i.producto.precio).toFixed(2)} €</div>
        </div>
        <div class="fw-bold">${(i.cantidad * parseFloat(i.producto.precio)).toFixed(2)} €</div>
      </div>`).join('');

  navTotal.textContent = total.toFixed(2);
}

/** Cierra el offcanvas del carrito y navega al tab de pago. */
function irAlPago() {
  bootstrap.Offcanvas.getInstance(document.getElementById('cartOffcanvas'))?.hide();
  switchTab('pago');
  renderShopProducts();
}

// ══════════════════════════════════════════════════════
//  PORTAL DE PAGO — PASO 1 (selección de productos)
// ══════════════════════════════════════════════════════

/**
 * Renderiza la cuadrícula de tarjetas de producto para el portal de compra.
 * Los productos agotados se muestran desactivados (sin controles de cantidad).
 */
function renderShopProducts() {
  const container = document.getElementById('shop-products');
  container.innerHTML = '';
  allProductos.forEach(p => {
    const agotado = p.stock === 0;
    container.innerHTML += `
      <div class="col-6 col-md-4 col-xl-3">
        <div class="product-card-shop p-2 h-100 ${agotado ? 'opacity-50' : ''}">
          <div class="text-center mb-1"><span class="fs-2">${iconoCategoria(p.categoriaNombre)}</span></div>
          <div class="fw-semibold small">${p.nombre}</div>
          <div class="text-muted small">${parseFloat(p.precio).toFixed(2)} €</div>
          ${agotado
            ? `<span class="badge bg-danger small mt-1">${STRINGS.stock.agotado}</span>`
            : `<div class="d-flex align-items-center gap-2 mt-2">
                <span class="qty-btn" onclick="cambiarQty(${p.id},-1)">−</span>
                <span id="qty-${p.id}" class="fw-bold">${cart[p.id]?.cantidad || 0}</span>
                <span class="qty-btn" onclick="cambiarQty(${p.id},+1)">+</span>
               </div>`}
        </div>
      </div>`;
  });
}

/**
 * Devuelve un emoji representativo de la categoría del producto.
 * @param {string|null} cat - Nombre de la categoría.
 * @returns {string} Emoji.
 */
function iconoCategoria(cat) {
  if (!cat) return '📦';
  const c = cat.toLowerCase();
  if (c.includes('ropa'))  return '👕';
  if (c.includes('tecno')) return '💻';
  if (c.includes('libro')) return '📚';
  return '📦';
}

/**
 * Incrementa o decrementa la cantidad de un producto en el carrito.
 * Respeta el límite de stock disponible y elimina la entrada cuando llega a 0.
 * @param {number} id    - ID del producto.
 * @param {number} delta - Cambio de cantidad (+1 o -1).
 */
function cambiarQty(id, delta) {
  const p      = allProductos.find(p => p.id === id);
  if (!p) return;
  const actual = cart[id]?.cantidad || 0;
  const nueva  = Math.max(0, actual + delta);
  if (nueva > p.stock) return;
  if (nueva === 0) { delete cart[id]; } else { cart[id] = { producto: p, cantidad: nueva }; }
  const el = document.getElementById('qty-' + id);
  if (el) el.textContent = nueva;
  renderCart();
}

// ══════════════════════════════════════════════════════
//  PORTAL DE PAGO — PASO 2
// ══════════════════════════════════════════════════════

/**
 * Avanza al paso 2 del portal de pago:
 * muestra el resumen del pedido y el formulario de datos del cliente.
 */
function irStep2() {
  document.getElementById('step1').style.display = 'none';
  document.getElementById('step2').style.display = 'block';
  document.getElementById('step1-ind').classList.replace('active', 'done');
  document.getElementById('step2-ind').classList.add('active');

  const items = Object.values(cart);
  const total = items.reduce((s, i) => s + i.cantidad * parseFloat(i.producto.precio), 0);
  document.getElementById('step2-summary').innerHTML = items.map(i =>
    `<div class="d-flex justify-content-between small">
       <span>${i.cantidad}× ${i.producto.nombre}</span>
       <span>${(i.cantidad * parseFloat(i.producto.precio)).toFixed(2)} €</span>
     </div>`).join('');
  document.getElementById('step2-total').textContent = total.toFixed(2) + ' €';
}

/** Retrocede al paso 1 del portal de pago. */
function irStep1() {
  document.getElementById('step2').style.display = 'none';
  document.getElementById('step1').style.display = 'block';
  document.getElementById('step2-ind').classList.remove('active');
  document.getElementById('step1-ind').classList.replace('done', 'active');
}

/**
 * Muestra u oculta los paneles de pago con tarjeta o por transferencia
 * según el radio button seleccionado.
 */
function togglePagoUI() {
  const tipo = document.querySelector('input[name="tipoPago"]:checked').value;
  document.getElementById('ui-tarjeta').style.display       = tipo === 'TARJETA'       ? 'block' : 'none';
  document.getElementById('ui-transferencia').style.display = tipo === 'TRANSFERENCIA' ? 'block' : 'none';
}

/**
 * Formatea el input del número de tarjeta añadiendo espacios cada 4 dígitos
 * y limitando a 19 caracteres (16 dígitos + 3 espacios).
 * @param {HTMLInputElement} input
 */
function formatCard(input) {
  input.value = input.value.replace(/\D/g, '').replace(/(.{4})/g, '$1 ').trim().substring(0, 19);
}

// ══════════════════════════════════════════════════════
//  PORTAL DE PAGO — CONFIRMAR
// ══════════════════════════════════════════════════════

/**
 * Envía el pedido al backend (/api/pedidos) y luego registra el pago (/api/pagos/procesar).
 * Muestra el paso 3 con un spinner mientras procesa y el resultado (éxito o error) al terminar.
 * Requiere que el usuario esté autenticado (Spring Security protege los endpoints POST).
 */
async function confirmarPago() {
  const nombre = document.getElementById('pay-nombre').value?.trim();
  const ciudad = document.getElementById('pay-ciudad').value;
  const tipo   = document.querySelector('input[name="tipoPago"]:checked').value;

  if (!nombre || !ciudad) { alert(STRINGS.pago.errorNombreCiudad); return; }

  const lineas = Object.values(cart).map(i => ({ productoId: i.producto.id, cantidad: i.cantidad }));
  const total  = Object.values(cart).reduce((s, i) => s + i.cantidad * parseFloat(i.producto.precio), 0);

  document.getElementById('step2').style.display = 'none';
  document.getElementById('step2-ind').classList.replace('active', 'done');
  document.getElementById('step3-ind').classList.add('active');
  document.getElementById('step3').style.display = 'block';
  document.getElementById('resultado-pago').innerHTML =
    `<div class="spinner-border text-primary mb-3" style="width:3rem;height:3rem"></div>
     <p class="text-muted">${STRINGS.pago.procesando}</p>`;

  try {
    const pedidoRes = await fetch('/api/pedidos', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ clienteNombre: nombre, clienteCiudad: ciudad, lineas })
    });
    if (!pedidoRes.ok) throw new Error(await pedidoRes.text());
    const pedido = await pedidoRes.json();

    await fetch(`/api/pagos/procesar?cliente=${encodeURIComponent(nombre)}&importe=${total.toFixed(2)}&tipo=${tipo}`, { method: 'POST' });

    document.getElementById('resultado-pago').innerHTML = `
      <div class="success-animation mb-3">
        <i class="fa-solid fa-circle-check" style="font-size:5rem;color:#26a69a"></i>
      </div>
      <h4 class="fw-bold text-success">${STRINGS.pago.exitoTitulo}</h4>
      <p class="text-muted">Pedido #${pedido.id} confirmado para <strong>${nombre}</strong> desde <strong>${ciudad}</strong></p>
      <div class="alert alert-light border d-inline-block text-start mt-2 mb-3">
        <div>Método: <strong>${tipo}</strong></div>
        <div>Total cobrado: <strong>${total.toFixed(2)} €</strong></div>
        <div>Estado: <span class="badge badge-CONFIRMADO">CONFIRMADO</span></div>
      </div><br>
      <button class="btn btn-primary" onclick="reiniciarPortal()">${STRINGS.pago.exitoBoton}</button>`;

    allPedidos   = await fetch('/api/pedidos').then(r => r.json());
    allProductos = await fetch('/api/productos').then(r => r.json());

  } catch (err) {
    document.getElementById('resultado-pago').innerHTML = `
      <i class="fa-solid fa-circle-xmark" style="font-size:5rem;color:#ef5350"></i>
      <h4 class="fw-bold text-danger mt-3">${STRINGS.pago.errorTitulo}</h4>
      <p class="text-muted">${err.message}</p>
      <button class="btn btn-outline-secondary" onclick="irStep2()">${STRINGS.pago.errorReintentar}</button>`;
  }
}

/**
 * Reinicia el portal de pago al estado inicial:
 * vacía el carrito, vuelve al paso 1 y recarga la cuadrícula de productos.
 */
function reiniciarPortal() {
  cart = {};
  renderCart();
  document.getElementById('step3').style.display = 'none';
  document.getElementById('step1').style.display = 'block';
  ['step1-ind', 'step2-ind', 'step3-ind'].forEach(id => {
    const el = document.getElementById(id);
    el.classList.remove('active', 'done');
  });
  document.getElementById('step1-ind').classList.add('active');
  renderShopProducts();
}

// ══════════════════════════════════════════════════════
//  PANEL DE ADMINISTRACIÓN
// ══════════════════════════════════════════════════════

/**
 * Renderiza la tabla de administración de productos con botones de editar y eliminar.
 * Solo accesible para ROLE_ADMIN (protegido en backend y oculto en frontend).
 */
function renderAdminProductos() {
  const tbody = document.getElementById('tabla-admin');
  tbody.innerHTML = '';
  allProductos.forEach(p => {
    tbody.innerHTML += `
      <tr>
        <td class="text-muted">${p.id}</td>
        <td class="fw-semibold">${p.nombre}</td>
        <td><span class="badge bg-body-secondary text-body">${p.categoriaNombre || '—'}</span></td>
        <td>${parseFloat(p.precio).toFixed(2)} €</td>
        <td>${stockBadge(p.stock)}</td>
        <td class="text-end admin-table-actions">
          <button class="btn btn-outline-primary btn-sm admin-action-btn me-1" onclick="openProductModal(${p.id})">
            <i class="fa-solid fa-pen"></i>
          </button>
          <button class="btn btn-outline-danger btn-sm admin-action-btn" onclick="confirmarBorrar(${p.id},'${p.nombre.replace(/'/g, "\\'")}')">
            <i class="fa-solid fa-trash"></i>
          </button>
        </td>
      </tr>`;
  });
}

/**
 * Abre el modal de producto en modo "Editar" (si se pasa un id)
 * o en modo "Añadir" (si no se pasa id).
 * Carga las categorías bajo demanda si aún no están en memoria.
 * @param {number|null} [id] - ID del producto a editar, o undefined para alta nueva.
 */
async function openProductModal(id) {
  if (!categoriasDisponibles.length) await cargarCategorias();

  const select = document.getElementById('form-categoria');
  select.innerHTML = '<option value="">Sin categoría</option>' +
    categoriasDisponibles.map(c => `<option value="${c.id}">${c.nombre}</option>`).join('');

  const errDiv = document.getElementById('form-error');
  errDiv.style.display = 'none';

  if (id) {
    const p = allProductos.find(p => p.id === id);
    if (!p) return;
    document.getElementById('productoModalTitle').textContent = STRINGS.admin.modalTituloEditar;
    document.getElementById('form-producto-id').value   = p.id;
    document.getElementById('form-nombre').value        = p.nombre;
    document.getElementById('form-descripcion').value   = p.descripcion || '';
    document.getElementById('form-precio').value        = parseFloat(p.precio).toFixed(2);
    document.getElementById('form-stock').value         = p.stock;
    const catOpt = [...select.options].find(o => o.text === p.categoriaNombre);
    if (catOpt) catOpt.selected = true;
  } else {
    document.getElementById('productoModalTitle').textContent = STRINGS.admin.modalTituloNuevo;
    document.getElementById('form-producto-id').value   = '';
    document.getElementById('form-nombre').value        = '';
    document.getElementById('form-descripcion').value   = '';
    document.getElementById('form-precio').value        = '';
    document.getElementById('form-stock').value         = '';
    select.value = '';
  }

  new bootstrap.Modal(document.getElementById('productoModal')).show();
}

/**
 * Recoge los datos del formulario del modal, los valida en el cliente
 * y los envía al backend (POST para alta, PUT para edición).
 * Tras guardar, cierra el modal y refresca las tablas de productos.
 */
async function submitProductoForm() {
  const id          = document.getElementById('form-producto-id').value;
  const nombre      = document.getElementById('form-nombre').value.trim();
  const descripcion = document.getElementById('form-descripcion').value.trim();
  const precio      = parseFloat(document.getElementById('form-precio').value);
  const stock       = parseInt(document.getElementById('form-stock').value, 10);
  const categoriaId = document.getElementById('form-categoria').value || null;
  const errDiv      = document.getElementById('form-error');

  errDiv.style.display = 'none';
  if (!nombre)                       { errDiv.textContent = STRINGS.admin.errorNombreObligatorio; errDiv.style.display = 'block'; return; }
  if (isNaN(precio) || precio <= 0)  { errDiv.textContent = STRINGS.admin.errorPrecioInvalido;    errDiv.style.display = 'block'; return; }
  if (isNaN(stock)  || stock < 0)    { errDiv.textContent = STRINGS.admin.errorStockNegativo;     errDiv.style.display = 'block'; return; }

  const body   = { nombre, descripcion, precio, stock, categoriaId: categoriaId ? parseInt(categoriaId) : null };
  const url    = id ? `/api/productos/${id}` : '/api/productos';
  const method = id ? 'PUT' : 'POST';

  try {
    const res = await fetch(url, {
      method,
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body)
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      errDiv.textContent = err.mensaje || `Error ${res.status}`;
      errDiv.style.display = 'block';
      return;
    }
    bootstrap.Modal.getInstance(document.getElementById('productoModal'))?.hide();
    allProductos = await fetch('/api/productos').then(r => r.json());
    renderAdminProductos();
    renderTablaProductos();
  } catch {
    errDiv.textContent = STRINGS.admin.errorRed;
    errDiv.style.display = 'block';
  }
}

/**
 * Muestra un diálogo de confirmación y elimina el producto si el usuario acepta.
 * Tras eliminar, refresca las tablas y limpia el carrito si el producto estaba en él.
 * @param {number} id     - ID del producto a eliminar.
 * @param {string} nombre - Nombre del producto (para el mensaje de confirmación).
 */
async function confirmarBorrar(id, nombre) {
  if (!confirm(STRINGS.admin.confirmEliminar(nombre))) return;
  try {
    const res = await fetch(`/api/productos/${id}`, { method: 'DELETE' });
    if (!res.ok) { alert(STRINGS.admin.errorEliminarProducto); return; }
    allProductos = await fetch('/api/productos').then(r => r.json());
    renderAdminProductos();
    renderTablaProductos();
    if (cart[id]) { delete cart[id]; renderCart(); }
  } catch {
    alert(STRINGS.admin.errorRed);
  }
}

// ══════════════════════════════════════════════════════
//  CHATBOT
// ══════════════════════════════════════════════════════

/** Estado de visibilidad del panel del chatbot. */
let chatOpen = false;

/**
 * Abre o cierra el panel flotante del chatbot.
 * Si es la primera apertura, añade el mensaje de bienvenida del bot.
 */
function toggleChatbot() {
  chatOpen = !chatOpen;
  document.getElementById('chatbot-panel').classList.toggle('open', chatOpen);
  if (chatOpen && document.getElementById('chatbot-messages').children.length === 0) {
    addBotMsg(STRINGS.chatbot.saludoInicial);
  }
  if (chatOpen) setTimeout(() => document.getElementById('chatbot-input').focus(), 200);
}

/**
 * Añade un mensaje del bot al hilo de chat con su burbuja correspondiente.
 * Acepta HTML para poder incluir enlaces y formato.
 * @param {string} html - Contenido HTML del mensaje.
 */
function addBotMsg(html) {
  const msgs = document.getElementById('chatbot-messages');
  const div  = document.createElement('div');
  div.className = 'chat-msg bot';
  div.innerHTML = `<div class="chat-bubble">${html}</div>`;
  msgs.appendChild(div);
  msgs.scrollTop = msgs.scrollHeight;
}

/**
 * Añade un mensaje del usuario al hilo de chat, escapando el HTML
 * para prevenir inyección de código.
 * @param {string} text - Texto plano del mensaje.
 */
function addUserMsg(text) {
  const msgs = document.getElementById('chatbot-messages');
  const div  = document.createElement('div');
  div.className = 'chat-msg user';
  div.innerHTML = `<div class="chat-bubble">${escHtml(text)}</div>`;
  msgs.appendChild(div);
  msgs.scrollTop = msgs.scrollHeight;
}

/**
 * Escapa los caracteres especiales HTML para evitar XSS al mostrar
 * texto introducido por el usuario en el DOM.
 * @param {string} s - Texto a escapar.
 * @returns {string} Texto seguro para insertar como innerHTML.
 */
function escHtml(s) {
  return s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
}

/** Lee el input del chatbot, añade el mensaje del usuario y obtiene la respuesta del bot. */
function sendChat() {
  const input = document.getElementById('chatbot-input');
  const msg   = input.value.trim();
  if (!msg) return;
  input.value = '';
  addUserMsg(msg);
  setTimeout(() => addBotMsg(botRespond(msg)), 350);
}

/**
 * Genera la respuesta del bot basándose en palabras clave del mensaje.
 * Busca en `allProductos` para responder sobre precios, stock y categorías.
 * @param {string} msg - Mensaje del usuario (texto plano).
 * @returns {string} Respuesta en HTML.
 */
function botRespond(msg) {
  const m = msg.toLowerCase();

  if (/^(hola|buenas|hey|buenos días|qué tal)/.test(m))  return STRINGS.chatbot.saludo;
  if (/gracias|de nada|ok|genial|perfecto/.test(m))        return STRINGS.chatbot.gracias;

  if (/categor|secciones|tipos de producto/.test(m)) {
    const cats = [...new Set(allProductos.map(p => p.categoriaNombre).filter(Boolean))];
    return `Tenemos estas categorías: ${cats.map(c => `<strong>${c}</strong>`).join(', ')}. ¿Te interesa alguna?`;
  }

  if (/ropa|camiseta|sudadera|taza|moda/.test(m))                           return listaCat('Ropa');
  if (/tecno|gadget|ratón|raton|teclado|auricular|hub|usb|periféric/.test(m)) return listaCat('Tecnología');
  if (/libro|book|leer|clean|effective|spring in|designing|martin|bloch/.test(m)) return listaCat('Libros');

  if (/precio|cuesta|costar|vale|cuánto/.test(m)) {
    const matches = buscarProductos(m);
    if (!matches.length) return STRINGS.chatbot.sinResultadoPrecio;
    return matches.map(p =>
      `📦 <strong>${p.nombre}</strong>: <strong>${parseFloat(p.precio).toFixed(2)} €</strong> ` +
      `<a href="#" onclick="irAProducto(${p.id});return false;">Ver producto</a>`
    ).join('<br>');
  }

  if (/stock|disponible|tienes|hay|queda|quiero comprar/.test(m)) {
    const matches = buscarProductos(m);
    if (!matches.length) return STRINGS.chatbot.sinResultadoStock;
    return matches.map(p => {
      const s = p.stock === 0
        ? `❌ <strong>${STRINGS.stock.agotado}</strong>`
        : `✅ <strong>${p.stock} unidades</strong> disponibles`;
      return `${p.nombre}: ${s} — ${parseFloat(p.precio).toFixed(2)} € <a href="#" onclick="irAProducto(${p.id});return false;">Ver</a>`;
    }).join('<br>');
  }

  if (/todo|todos|catálogo|catalogo|producto/.test(m))
    return STRINGS.chatbot.verCatalogo(allProductos.length);

  const matches = buscarProductos(m);
  if (matches.length) {
    return matches.map(p =>
      `📦 <strong>${p.nombre}</strong> — ${parseFloat(p.precio).toFixed(2)} € | ` +
      (p.stock === 0 ? STRINGS.stock.agotado : `${p.stock} en stock`) +
      ` <a href="#" onclick="irAProducto(${p.id});return false;">Ver</a>`
    ).join('<br>');
  }

  return STRINGS.chatbot.sinResultado;
}

/**
 * Busca productos cuyo nombre contenga alguna de las palabras del mensaje
 * (ignorando palabras de menos de 3 caracteres). Devuelve máximo 3 resultados.
 * @param {string} msg - Mensaje del usuario en minúsculas.
 * @returns {Array} Productos coincidentes.
 */
function buscarProductos(msg) {
  const words = msg.split(/\s+/).filter(w => w.length > 2);
  return allProductos
    .filter(p => words.some(w => p.nombre.toLowerCase().includes(w)))
    .slice(0, 3);
}

/**
 * Genera la respuesta del chatbot para una categoría concreta,
 * listando todos los productos de esa categoría con su precio y estado de stock.
 * @param {string} cat - Nombre de la categoría a mostrar.
 * @returns {string} HTML con el listado de productos.
 */
function listaCat(cat) {
  const prods = allProductos.filter(p => p.categoriaNombre?.toLowerCase().includes(cat.toLowerCase()));
  if (!prods.length) return STRINGS.chatbot.sinCat(cat);
  return STRINGS.chatbot.headerCat(cat) + prods.map(p =>
    `${p.stock === 0 ? '❌' : '✅'} <strong>${p.nombre}</strong> — ${parseFloat(p.precio).toFixed(2)} € ` +
    `<a href="#" onclick="irAProducto(${p.id});return false;">Ver</a>`
  ).join('<br>');
}

/**
 * Navega al tab de productos, resalta la fila del producto indicado
 * con un destello de color y hace scroll hasta ella.
 * @param {number} id - ID del producto a resaltar.
 */
function irAProducto(id) {
  switchTab('productos');
  toggleChatbot();
  setTimeout(() => {
    const row = document.getElementById('prod-row-' + id);
    if (row) {
      row.scrollIntoView({ behavior: 'smooth', block: 'center' });
      row.style.transition = 'background .3s';
      row.style.background = 'rgba(92,107,192,.18)';
      setTimeout(() => { row.style.background = ''; }, 2000);
    }
  }, 100);
}

// ══════════════════════════════════════════════════════
//  ARRANQUE
// ══════════════════════════════════════════════════════

/**
 * Punto de entrada de la aplicación.
 * Orden de ejecución:
 * 1. Comprueba la sesión y actualiza la UI según el rol.
 * 2. Carga todos los datos desde la API.
 * 3. Si es admin, precarga las categorías para el panel de gestión.
 * 4. Navega al tab por defecto según el rol:
 *    - ROLE_ADMIN → Dashboard (métricas de negocio)
 *    - ROLE_USER  → Productos (catálogo para comprar)
 *    - Invitado   → Productos (catálogo de solo lectura)
 */
(async function init() {
  await checkAuth();
  await cargarTodo();
  if (currentUser.isAdmin) await cargarCategorias();
  renderCart();
  updateSidebarStats();

  if (currentUser.isAdmin) {
    switchTab('dashboard');
  } else {
    switchTab('productos');
  }
})();
