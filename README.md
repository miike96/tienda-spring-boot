<div align="center">

# 🛒 TiendaDev

### Aplicación web e-commerce completa · Spring Boot 3 + Oracle XE 21c

[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring_Security-6-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![Oracle](https://img.shields.io/badge/Oracle_XE-21c-F80000?style=for-the-badge&logo=oracle&logoColor=white)](https://www.oracle.com/database/technologies/xe-downloads.html)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)
[![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-7952B3?style=for-the-badge&logo=bootstrap&logoColor=white)](https://getbootstrap.com/)
[![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-22c55e?style=for-the-badge)](LICENSE)

<br>

> Proyecto de portafolio que demuestra el dominio del ecosistema **Spring Boot 3** en un entorno realista:  
> autenticación multi-rol, arquitectura por capas estricta, JPA/Hibernate y un frontend moderno sin frameworks JavaScript.

**[Ver portafolio del autor](https://miike96.github.io) · [Reportar un bug](https://github.com/miike96/tienda-spring-boot/issues) · [Solicitar feature](https://github.com/miike96/tienda-spring-boot/issues)**

</div>

---

## 📑 Tabla de contenidos

- [Tecnologías](#-tecnologías)
- [Arquitectura](#-arquitectura)
- [Roles y permisos](#-roles-y-permisos)
- [Requisitos previos](#-requisitos-previos)
- [Instalación](#instalación)
  - [1 · Levantar Oracle XE](#1--levantar-oracle-xe-con-docker)
  - [2 · Ejecutar la aplicación](#2--clonar-y-ejecutar-la-aplicación)
  - [3 · Usuarios de demo](#3--usuarios-de-demo)
- [Funcionalidades](#4--funcionalidades)
- [Estructura del proyecto](#5--estructura-del-proyecto)
- [API REST](#6--api-rest)
- [Seguridad](#7--seguridad-destacada)
- [Licencia](#licencia)

---

## 🛠 Tecnologías

| Capa | Tecnología |
|---|---|
| **Backend** | Java 17 · Spring Boot 3.5 · Spring Security 6 · Spring Data JPA |
| **Base de datos** | Oracle XE 21c (Docker) · Hibernate ORM |
| **Frontend** | HTML5 · Bootstrap 5.3 · Chart.js 4 · Leaflet.js |
| **Seguridad** | BCrypt (factor 12) · RBAC con 3 roles · Bean Validation |
| **Build** | Maven 3 |

---

## 🏗 Arquitectura

```
Controlador  ──►  Servicio  ──►  Repositorio (JPA)  ──►  Oracle XE
     │                                                        │
  JSON / HTML                                           Hibernate ORM
```

> **Patrón MVC estricto:** ninguna consulta en los controladores. Toda la lógica de negocio vive en los servicios.

---

## 🔐 Roles y permisos

| Pantalla / Acción | Invitado | `ROLE_USER` | `ROLE_ADMIN` |
|---|:---:|:---:|:---:|
| Catálogo de productos (solo lectura) | ✅ | ✅ | ✅ |
| Tienda / Portal de pago | ❌ | ✅ | ✅ |
| Dashboard · Mapa · Pedidos | ❌ | ❌ | ✅ |
| Gestión de productos (CRUD) | ❌ | ❌ | ✅ |

---

## ✅ Requisitos previos

| Herramienta | Versión mínima | Descarga |
|---|---|---|
| Java | 17+ | [adoptium.net](https://adoptium.net/) |
| Maven | 3.9+ | Incluido en el proyecto (`./mvnw`) |
| Docker Desktop | Cualquiera | [docker.com](https://www.docker.com/products/docker-desktop/) |

---

## Instalación

### 1 · Levantar Oracle XE con Docker

> Solo necesitas hacerlo una vez. El contenedor persiste los datos entre reinicios.

```bash
docker run -d \
  --name oracle-xe \
  -p 1521:1521 \
  -e ORACLE_PASSWORD=Oracle123 \
  gvenzl/oracle-xe:21-slim
```

Espera ~60 segundos y verifica el progreso con:

```bash
docker logs -f oracle-xe
# Cuando aparezca "DATABASE IS READY TO USE!" ya está listo
```

<details>
<summary>📡 Verificar la conexión (DBeaver / SQL*Plus)</summary>

| Parámetro | Valor |
|---|---|
| Host | `localhost` |
| Puerto | `1521` |
| Service name | `XEPDB1` |
| Usuario | `system` |
| Contraseña | `Oracle123` |

</details>

---

### 2 · Clonar y ejecutar la aplicación

```bash
# Clonar el repositorio
git clone https://github.com/miike96/tienda-spring-boot.git
cd tienda

# Ejecutar (Maven descarga dependencias automáticamente)
./mvnw spring-boot:run
```

**Windows:**
```cmd
mvnw.cmd spring-boot:run
```

La primera ejecución descarga dependencias (~2 min). Las siguientes arrancan en segundos.

Abre el navegador en **http://localhost:8080**

> ℹ️ Hibernate crea las tablas automáticamente (`ddl-auto: create-drop`) y las elimina al parar la app. Los datos de ejemplo se insertan en cada arranque mediante `DataInitializer`.

---

### 3 · Usuarios de demo

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | `ROLE_ADMIN` |
| `usuario` | `user123` | `ROLE_USER` |

> También puedes **registrar tu propia cuenta** desde la pantalla de login.

---

## 4 · Funcionalidades

### 🌐 Para todos (sin cuenta)
- Explorar el catálogo completo con buscador en tiempo real
- Chatbot de asistencia para consultar precios, stock y categorías

### 👤 Para usuarios registrados (`ROLE_USER`)
- Carrito de compra persistente durante la sesión
- Portal de pago en 3 pasos: selección → datos → confirmación
- Métodos de pago: tarjeta de crédito y transferencia bancaria

### 🛡 Para administradores (`ROLE_ADMIN`)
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
| `POST` | `/api/auth/login` | Público | Iniciar sesión |
| `POST` | `/api/auth/registro` | Público | Crear cuenta (`ROLE_USER`) |
| `GET` | `/api/auth/me` | Público | Usuario de la sesión actual |
| `GET` | `/api/productos` | Público | Listado de productos |
| `POST` | `/api/productos` | `ADMIN` | Crear producto |
| `PUT` | `/api/productos/{id}` | `ADMIN` | Editar producto |
| `DELETE` | `/api/productos/{id}` | `ADMIN` | Eliminar producto |
| `GET` | `/api/pedidos` | `ADMIN` | Historial de pedidos |
| `POST` | `/api/pedidos` | `USER/ADMIN` | Crear pedido |
| `GET` | `/api/stats` | `ADMIN` | Estadísticas globales |
| `GET` | `/api/categorias` | Público | Listado de categorías |
| `POST` | `/api/pagos/procesar` | `USER/ADMIN` | Procesar pago |

---

## 7 · Seguridad destacada

| Vector | Mitigación implementada |
|---|---|
| **Contraseñas** | BCrypt con coste 12 — nunca almacenadas en texto plano |
| **SQL Injection** | JPA genera `PreparedStatement` automáticamente; `@Pattern` en DTOs bloquea caracteres especiales |
| **XSS** | El chatbot escapa el HTML del usuario antes de insertarlo en el DOM |
| **CSRF** | Deshabilitado intencionalmente (API stateless con sesión de servidor) |
| **Separación de capas** | Los controladores solo llaman a servicios, sin lógica de negocio ni consultas directas |

---

## Licencia

Distribuido bajo licencia **MIT** — libre para usar, modificar y distribuir con atribución. Ver [`LICENSE`](LICENSE) para más información.

---

<div align="center">

Desarrollado por **[Miguel López Rodríguez](https://miike96.github.io)**

[![Portfolio](https://img.shields.io/badge/Portafolio-miike96.github.io-3b82f6?style=for-the-badge)](https://miike96.github.io)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Miguel_López-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/miguel-l%C3%B3pez-rodr%C3%ADguez-365710185/)
[![GitHub](https://img.shields.io/badge/GitHub-miike96-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/miike96)

</div>
