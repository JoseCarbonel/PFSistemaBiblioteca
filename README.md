**Sistema de Biblioteca - Procesos de Negocio con Spring Boot + JPA + Angular (PF)**

Este proyecto es una aplicación full stack: un backend en Spring Boot que expone una API REST con reglas de negocio y un frontend en Angular 20 que la consume mediante HttpClient. Los datos se guardan en una base de datos PostgreSQL alojada en Neon, usando Spring Data JPA (Hibernate), y se precargan libros y usuarios de prueba al iniciar el servidor.

**Procesos de Negocio (no son CRUD)**

Los tres procesos validan reglas y modifican varias tablas dentro de una transacción (@Transactional):

Proceso 1 - Préstamo con reglas: valida que los días estén entre 1 y 15, que el usuario no tenga más de 3 préstamos ACTIVOS ni préstamos vencidos, y que haya un ejemplar disponible. Luego descuenta el stock y calcula la fecha de vencimiento.

Proceso 2 - Devolución con multa: calcula los días de retraso, genera una multa de S/ 1 por día, marca el préstamo como DEVUELTO y libera el ejemplar.

Proceso 3 - Reserva con cola de espera: si el libro no tiene stock, el usuario entra a una cola. Cuando alguien devuelve el libro, la reserva más antigua pasa a DISPONIBLE y el ejemplar queda guardado para esa persona.

Los tres se conectan mediante el método liberarEjemplar: la devolución activa la cola de reservas y la reserva lista permite hacer el préstamo sin descontar el stock otra vez.

**Arquitectura del Proyecto**

El sistema está construido en dos aplicaciones que se comunican mediante HTTP + JSON (backend en el puerto 8080 y frontend en el puerto 4200):

Entidades (pe.edu.biblioteca.model): Libro, Usuario, Prestamo y Reserva, mapeadas con @Entity. Las relaciones se definen con @ManyToOne (un préstamo o reserva pertenece a un usuario y a un libro).

Repositories (repository): Interfaces que extienden JpaRepository, con consultas derivadas como countByUsuarioIdAndEstado y findFirstByLibroIdAndEstadoOrderByFechaReservaAsc.

Services (service): PrestamoService (procesos 1 y 2) y ReservaService (proceso 3 y liberarEjemplar). Aquí viven todas las reglas de negocio.

Controllers (controller): Exponen la API REST (@RestController). Hay tres: PrestamoController, ReservaController y LibroController (catálogo y usuarios). No tienen reglas, solo reciben la petición y la delegan al service.

Configuración (config): CorsConfig autoriza por patrones a localhost y a Codespaces (*.app.github.dev); DatosIniciales carga datos de prueba al arrancar; ManejadorErrores (@RestControllerAdvice) convierte las ResponseStatusException en un JSON { "message": "..." } que Angular muestra en pantalla.

Servicio Angular (src/app/servicios/biblioteca.ts): Servicio inyectable (Biblioteca) que centraliza las 8 llamadas a la API mediante HttpClient y devuelve Observables. Calcula la URL del backend según el entorno (localhost o Codespaces).

Componentes Angular (src/app/...): 4 componentes con formularios (ngForm) que usan Signals para actualizar la interfaz (el proyecto no usa zone.js): Catalogo, PrestamoNuevo, PrestamoGestion y Reservas.

Configuración y rutas Angular (app.config.ts, app.routes.ts): Activan HttpClient y el enrutamiento SPA, asociando cada URL con su componente.

**Base de Datos (4 tablas)**

libro: id, titulo, autor, isbn, stock.

usuario: id, nombre, email.

prestamo: id, fecha_prestamo, fecha_vencimiento, fecha_devolucion, multa, estado (ACTIVO → DEVUELTO).

reserva: id, fecha_reserva, estado (EN_COLA → DISPONIBLE → CUMPLIDA, o CANCELADA).

**Endpoints de la API**

**Apoyo (/api)**

GET /api/libros?titulo= — Catálogo con búsqueda por título (200 OK).

GET /api/libros/{id} — Buscar un libro por ID (200 OK / 404 Not Found).

GET /api/usuarios — Listar usuarios (200 OK).

**Préstamos (/api/prestamos)**

POST /api/prestamos — Solicitar un préstamo, aplica las reglas del Proceso 1 (200 OK / 400 / 404 / 409).

GET /api/prestamos/usuario/{id} — Listar préstamos de un usuario (200 OK).

PUT /api/prestamos/{id}/devolver — Devolver un libro con cálculo de multa, Proceso 2 (200 OK / 404 / 409).

**Reservas (/api/reservas)**

POST /api/reservas — Reservar un libro sin stock, Proceso 3 (200 OK / 404 / 409).

GET /api/reservas/usuario/{id} — Listar reservas de un usuario (200 OK).

PUT /api/reservas/{id}/cancelar — Cancelar una reserva (200 OK / 404 / 409).

**Pantallas Angular (4 Formularios)**

/catalogo — Catálogo de libros con búsqueda por título (Catalogo).

/prestamo — Solicitar un nuevo préstamo, Proceso 1 (PrestamoNuevo).

/mis-prestamos — Listar préstamos por usuario y devolverlos con multa, Proceso 2 (PrestamoGestion).

/reservas — Reservar libros sin stock y cancelar reservas, Proceso 3 (Reservas).

**Ejecución del Proyecto**

Configurar en application.properties la conexión a Neon (spring.datasource.url, username y password).

Iniciar el backend (Spring Boot, puerto 8080): ./gradlew bootRun

Iniciar el frontend (Angular, puerto 4200): ng serve
