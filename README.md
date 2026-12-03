# UniDept — Spring Boot + Thymeleaf + Bootstrap (v2.2)

Plataforma tipo Airbnb para estudiantes universitarios de Lima: alquiler de departamentos y habitaciones, perfiles verificados con RENIEC (Decolecta), distancia a la universidad, filtros, chat, calificaciones, reportes y panel de administración.

## Cumplimiento de los requisitos del curso

| # | Requisito | Estado | Dónde se ve |
|---|---|---|---|
| 1 | Maquetación responsiva | Cumple | Grid de Bootstrap (`row`/`col-*`), `viewport`, navbar colapsable, tablas `table-responsive`, filtros colapsables en móvil, menú de admin que pasa de lateral a horizontal |
| 2 | Framework front-end (Bootstrap) con componentes | Cumple | Ver tabla de componentes abajo |
| 3 | Framework backend (Spring Boot) | Cumple | `pom.xml` (Boot 3.3.5), `UnideptApplication`, controladores en `web/` |
| 4 | Thymeleaf | Cumple | `src/main/resources/templates` con fragmentos (`layout`, `tarjeta`, `paginacion`, `admin`, `mensajes`) |
| 5 | Operaciones con BD (JPA con Spring Web) | Cumple | Entidades en `model/`, `JpaRepository` + `Specification` en `repository/`, transacciones en `service/`; alojamientos, solicitudes, ocupaciones, mensajes, reseñas, reportes y usuarios; búsqueda con filtros y paginación |
| 6 | Spring Security con JWT (autenticación y autorización) | Cumple | `SecurityConfig`, `JwtService`, `JwtAuthFilter`; BCrypt; roles `ESTUDIANTE`/`ARRENDADOR`/`ADMINISTRADOR`; `/admin/**` solo administrador; una cuenta suspendida pierde acceso al instante |

**Componentes Bootstrap usados**

| Componente | Dónde |
|---|---|
| Formularios + validación (`needs-validation`, `invalid-feedback`) | Registro, login, publicar, solicitud con fechas, perfil (usuario, celular, contraseña) |
| Ventanas modales | Confirmación de acciones (aceptar/rechazar, suspender, aprobar, liberar fechas…), reporte, detalle de usuario en admin |
| Barras de navegación | Navbar principal con menú desplegable de usuario; `nav-pills` del panel de admin |
| Tablas | Admin (usuarios, publicaciones), solicitudes recibidas |
| Acordeón | Preguntas frecuentes (inicio y detalle), reportes del admin, reseñas del perfil |
| Alertas | Mensajes de éxito/error en todas las páginas |
| Carrusel | Fotos del alojamiento en el detalle |
| Popovers y tooltips | Insignia "verificado", ayuda de DNI, cálculo de distancia, estados de publicación, datos de RENIEC |
| Pestañas (tabs) | Perfil (Resumen, Mis datos, Reseñas, Seguridad) |
| Paginación | Buscador y listados del admin |
| Barras de progreso | Reputación en el perfil, fuerza de la contraseña |
| Dropdown, breadcrumb, badges, cards, list-group, collapse, spinner | Navbar, admin, tarjetas, filtros móviles, verificación de DNI |

## Novedades de la v2.2

- **Perfiles de otras personas:** con sesión iniciada puedes abrir `/usuarios/{id}` (desde el detalle del alojamiento, el chat, tus solicitudes o cualquier reseña) y ver calificación promedio, distribución de estrellas, reseñas recibidas, historial general (reservas aceptadas, publicaciones activas) y, si es arrendador, sus alojamientos publicados. No muestra DNI, correo ni celular.
- **Todos los usuarios verificados:** la columna `verificado` vale `TRUE` por defecto, el seed no tiene cuentas sin verificar, la entidad fuerza `verificado = true` y al arrancar la app se verifica cualquier cuenta pendiente. El administrador ya no puede quitar la verificación.
- **Coordenadas de universidades corregidas** (tomadas de Google Maps). Las sedes de UTP que no correspondían se renombraron: Independencia → Lima Norte (Los Olivos), San Juan de Lurigancho → Lima Este, Chorrillos → Lima Sur (Villa El Salvador); la UPN pasó a su campus de Breña y la UCV a su campus de Ate. Los alojamientos de ejemplo se movieron con su universidad para conservar la distancia.
- **Tiempo a pie con Google Maps** cuando hay `GOOGLE_MAPS_API_KEY` (con caché en memoria y diagnóstico en el log).
- **Interfaz:** nombre del perfil alineado junto al avatar; el cuadro "Disponibilidad y solicitud" ya no se superpone con las preguntas frecuentes.

### Actualizar una base de datos que ya tienes
Sin borrar datos: `mysql -u root -p unidept < database/migracion_v2_2.sql`. Si prefieres empezar de cero, ejecuta `database/schema.sql` (borra y recrea `unidept`).

## Novedades de la v2.1

- **Perfil propio:** cabecera con avatar y rol, estadísticas según el rol, pestañas (actividad reciente y distribución de estrellas, datos editables —usuario y celular—, reseñas recibidas y escritas, cambio de contraseña). DNI enmascarado.
- **Panel de administración:** menú lateral con contadores, resumen con tarjetas y gráficos (Chart.js), usuarios con búsqueda/filtros/paginación/detalle en modal/suspender y verificar manualmente, publicaciones con pestañas por estado, y reportes en acordeón con resolución en un paso (descartar, rechazar la publicación o suspender al usuario).
- **Buscador:** paginación y filtros colapsables en móvil.
- **Seguridad:** el cierre de sesión borra la cookie JWT; protección CSRF por verificación de origen (`OrigenFilter`).

## Requisitos

- JDK 17+, Maven 3.9+, MySQL 8.
- (Opcional pero necesario para registrarse) token de Decolecta.

## Puesta en marcha

1. En MySQL ejecuta `database/schema.sql`.
2. Edita usuario/clave de MySQL en `src/main/resources/application.properties` (por defecto `root`/`root`).
3. Variables de entorno:
   - `RENIEC_API_TOKEN` — token de Decolecta (sin él no se pueden crear cuentas nuevas).
   - `JWT_SECRET` — secreto largo (≥ 32 caracteres) para firmar los JWT. **Cámbialo** fuera de pruebas.
   - `GOOGLE_MAPS_API_KEY` — para calcular el tiempo a pie con rutas reales (Distance Matrix).

   Puedes definirlas como variables de entorno **o** copiando `.env.example` a `.env` (junto a `pom.xml`) y pegando ahí los valores; `.env` no se sube a git.

   **Cómo obtener la clave de Google:** en Google Cloud crea un proyecto, activa la facturación, habilita **Distance Matrix API** y crea una clave en *Credenciales*. Al arrancar, el log dice si la clave fue detectada; si Google la rechaza, el log muestra el motivo (`REQUEST_DENIED`, etc.) y la app sigue usando la estimación.
4. `mvn spring-boot:run` y abre **http://localhost:8080/unidept/**.

## Usuarios de prueba (contraseña `Password123`)

| Usuario | Rol |
|---|---|
| ana_ramirez, valeria_soto | Estudiante |
| carlos_mendoza, lucia_flores | Arrendador (verificado) |
| admin | Administrador — ingresa por `/unidept/admin/login` |

Nota: el hash BCrypt del seed solo verifiqué que fuera autoconsistente; si el login de prueba falla, genera uno nuevo con `new BCryptPasswordEncoder().encode("Password123")` y reemplázalo en `schema.sql`.

## Rutas principales

- Públicas: `/`, `/alojamientos`, `/alojamientos/{id}`, `/login`, `/registro`, `/admin/login`, `GET /api/dni`, `GET /api/alojamientos/{id}/ocupadas`, `POST /api/auth/login` (devuelve el JWT).
- Estudiante: `POST /solicitudes/crear`, `/mis-solicitudes`.
- Arrendador: `/alojamientos/nuevo|guardar|{id}/editar|{id}/disponibilidad`, `/mis-alojamientos` (aceptar/rechazar, disponible/ocupado).
- Autenticados: `/chat/{id}`, `/perfil`, `/usuarios/{id}` (perfil de otra persona), `/reportes`, `/api/notificaciones`.
- Administrador: `/admin`, `/admin/usuarios`, `/admin/publicaciones`, `/admin/reportes`.

Seguridad: el JWT se revalida contra la BD en cada petición (una cuenta suspendida pierde acceso al instante); formularios protegidos con CSRF; contraseñas con BCrypt.

## Estructura

```
database/schema.sql              esquema + datos de ejemplo (incluye `ocupaciones`)
src/main/java/com/unihousing/
  model/        entidades JPA y enums
  repository/   Spring Data JPA
  service/      reglas de negocio (RENIEC, distancia, solicitudes, disponibilidad…)
  security/     JWT (JwtService, JwtAuthFilter), UserDetails
  config/       SecurityConfig
  web/          controladores MVC y API
src/main/resources/templates/    Thymeleaf (fragments/layout.html = cabecera, navbar, pie)
src/main/resources/static/       css/app.css y js/*.js
```

## Limitaciones (honestas)

- Las coordenadas de los alojamientos de ejemplo son ficticias (están cerca de su universidad, pero no son direcciones reales). Las de las universidades vienen de Google Maps; confirma las que uses en producción.
- El tiempo "a pie" es una estimación (línea recta ×1,3 a 80 m/min) salvo que definas `GOOGLE_MAPS_API_KEY`.
- Los gráficos del panel y los mapas cargan librerías por CDN (Chart.js, Leaflet, flatpickr): necesitan internet.
- No hay pagos, contratos ni pruebas automatizadas.
