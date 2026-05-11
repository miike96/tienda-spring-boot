# TiendaDev — Spring Boot + Oracle XE

Aplicación web MVC completa construida con **Spring Boot 3** y **Oracle XE 21c**.  
Sirve como proyecto de portafolio para demostrar el uso de Spring Security, JPA/Hibernate, arquitectura por capas y un frontend moderno sin frameworks JavaScript.

---

## Tecnologías

| Capa | Tecnología |
|---|---|
| Backend | Java 17 · Spring Boot 3.5 · Spring Security 6 · Spring Data JPA |
| Base de datos | Oracle XE 21c (Docker) · Hibernate ORM |
| Frontend | HTML5 · Bootstrap 5.3 · Chart.js 4 · Leaflet.js |
| Seguridad | BCrypt (factor 12) · RBAC con 3 roles · Bean Validation |
| Build | Maven 3 |

---

## Arquitectura

```
Controlador  ──►  Servicio  ──►  Repositorio (JPA)  ──►  Oracle XE
     │                                                        │
  JSON / HTML                                           Hibernate ORM
```

Patrón MVC estricto: **ninguna consulta en los controladores**, toda la lógica de negocio vive en los servicios.

---

## Roles y permisos

| Pantalla / Acción | Invitado | ROLE_USER | ROLE_ADMIN |
|---|:---:|:---:|:---:|
| Catálogo de productos (solo lectura) | ✅ | ✅ | ✅ |
| Tienda / Portal de pago | ❌ | ✅ | ✅ |
| Dashboard · Mapa · Pedidos | ❌ | ❌ | ✅ |
| Gestión de productos (CRUD) | ❌ | ❌ | ✅ |

---

## Requisitos previos

- **Java 17+** — [Descargar](https://adoptium.net/)
- **Maven 3.9+** — incluido en el proyecto (`./mvnw`)
- **Docker Desktop** — [Descargar](https://www.docker.com/products/docker-desktop/)

---

## 1 · Levantar Oracle XE con Docker

> Solo necesitas hacerlo una vez. El contenedor guarda los datos entre reinicios.

```bash
docker run -d \
  --name oracle-xe \
  -p 1521:1521 \
  -e ORACLE_PASSWORD=Oracle123 \
  gvenzl/oracle-xe:21-slim
```

Espera ~60 segundos a que Oracle arranque (puedes ver el progreso con `docker logs -f oracle-xe`).  
Cuando veas **DATABASE IS READY TO USE** el servidor está listo.

### Verificar la conexión (opcional — con DBeaver o SQL*Plus)

| Parámetro | Valor |
|---|---|
| Host | `localhost` |
| Puerto | `1521` |
| Service name | `XEPDB1` |
| Usuario | `system` |
| Contraseña | `Oracle123` |

---

## 2 · Clonar y ejecutar la aplicación

```bash
# Clonar el repositorio
git clone https://github.com/miike96/tienda-spring-boot.git
cd tienda

# Ejecutar (Maven descarga las dependencias automáticamente)
./mvnw spring-boot:run
```

En Windows:
```cmd
mvnw.cmd spring-boot:run
```

La primera vez Maven descargará las dependencias (~2 min). Las siguientes arranca en segundos.

Abre el navegador en **http://localhost:8080**

> Hibernate crea las tablas automáticamente (`ddl-auto: create-drop`) y las elimina al parar la app. Los datos de ejemplo se insertan en cada arranque mediante `DataInitializer`.

---

## 3 · Usuarios de demo

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | ROLE_ADMIN |
| `usuario` | `user123` | ROLE_USER |

También puedes **registrar tu propia cuenta** desde la pantalla de login.

---

## 4 · Funcionalidades

### Para todos (sin cuenta)
- Explorar el catálogo completo de productos con buscador en tiempo real
- Chatbot de asistencia para consultar precios, stock y categorías

### Para usuarios registrados (ROLE_USER)
- Carrito de compra persistente durante la sesión
- Portal de pago en 3 pasos (selección → datos → confirmación)
- Métodos de pago: tarjeta de crédito y transferencia bancaria

### Para administradores (ROLE_ADMIN)
- Dashboard con estadísticas en tiempo real (productos, pedidos, ventas)
- Mapa de ventas por ciudad (Leaflet + OpenStreetMap)
- Historial completo de pedidos
- CRUD de productos con control de stock
- Sidebar con estadísticas en vivo y estado de la conexión a Oracle

---

## 5 · Estructura del proyecto

```
src/main/java/com/miguel/tienda/
├── config/
│   └── SecurityConfig.java          # Spring Security — RBAC y handlers JSON
├── controller/
│   ├── AuthController.java          # POST /api/auth/registro, GET /api/auth/me
│   ├── ProductoController.java      # CRUD /api/productos
│   ├── PedidoController.java        # POST /api/pedidos
│   ├── CategoriaController.java     # GET /api/categorias
│   ├── StatsController.java         # GET /api/stats
│   └── PagoController.java          # POST /api/pagos/procesar
├── service/
│   ├── ProductoService.java
│   ├── PedidoService.java
│   ├── StatsService.java
│   ├── UsuarioService.java          # Registro con BCrypt
│   └── UsuarioDetailsService.java   # UserDetailsService para Spring Security
├── domain/                          # Entidades JPA (Producto, Pedido, Categoria…)
├── dto/                             # Request/Response — evitan exponer entidades
├── repository/                      # Interfaces JPA (PreparedStatements automáticos)
├── pago/                            # Patrón Strategy para procesadores de pago
├── exception/                       # GlobalExceptionHandler + excepciones de dominio
└── DataInitializer.java             # Datos de ejemplo al arrancar

src/main/resources/static/
├── index.html                       # SPA principal (catálogo + dashboard + tienda)
├── login.html                       # Login y registro
├── styles.css
└── js/
    ├── strings.js                   # Todos los textos de la UI centralizados
    ├── app.js                       # Lógica del dashboard (con JSDoc)
    └── login.js                     # Lógica del login/registro (con JSDoc)
```

---

## 6 · API REST

| Método | Endpoint | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/login` | Público | Iniciar sesión |
| POST | `/api/auth/registro` | Público | Crear cuenta (ROLE_USER) |
| GET | `/api/auth/me` | Público | Usuario de la sesión actual |
| GET | `/api/productos` | Público | Listado de productos |
| POST | `/api/productos` | ADMIN | Crear producto |
| PUT | `/api/productos/{id}` | ADMIN | Editar producto |
| DELETE | `/api/productos/{id}` | ADMIN | Eliminar producto |
| GET | `/api/pedidos` | ADMIN | Historial de pedidos |
| POST | `/api/pedidos` | USER/ADMIN | Crear pedido |
| GET | `/api/stats` | ADMIN | Estadísticas globales |
| GET | `/api/categorias` | Público | Listado de categorías |
| POST | `/api/pagos/procesar` | USER/ADMIN | Procesar pago |

---

## 7 · Seguridad destacada

- **Contraseñas** hasheadas con BCrypt (coste 12) — nunca almacenadas en texto plano
- **SQL Injection** imposible: JPA genera `PreparedStatement` automáticamente; `@Pattern` en DTOs bloquea caracteres especiales
- **XSS** mitigado: el chatbot escapa el HTML del usuario antes de insertarlo en el DOM
- **CSRF** deshabilitado intencionalmente (API stateless con sesión de servidor)
- **Separación de capas**: los controladores solo llaman a servicios, sin lógica de negocio ni consultas directas

---

## Licencia

MIT — libre para usar, modificar y distribuir con atribución.
