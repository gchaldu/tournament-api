# Constitución del proyecto

Estas reglas están por encima de cualquier pedido. Toda decisión del proyecto se escribe acá.

## Propósito

- API REST para gestionar torneos de fútbol.
- Dominio actual: torneos, equipos y partidos.
- Proyección: tabla de posiciones, goleadores y sanciones.

## Stack

- Java 21.
- Spring Boot 4.1.2.
- Spring Boot Starter Data JPA.
- Spring Boot Starter Flyway.
- Spring Boot Starter Validation.
- Spring Boot Starter WebMVC.
- Flyway Database PostgreSQL.
- PostgreSQL JDBC driver (runtime).
- spring-boot-docker-compose (runtime, opcional).
- Para tests: spring-boot-testcontainers, testcontainers-junit-jupiter, testcontainers-postgresql y archunit-junit6.
- Base de datos: PostgreSQL 18 (imagen `postgres:18` declarada en `compose.yaml`).

## Idioma

- El código va en inglés: clases, métodos, variables, archivos y carpetas.
- La documentación va en castellano.
- Los mensajes de error van en castellano.
- La salida por consola va en castellano.

## Estructura de paquetes

- Un paquete por feature dentro de `com.devtalles.tournament`, porque el sistema va a crecer. Ejemplo: `team` para los equipos y `match` para los partidos.
- Dentro de cada feature, un subpaquete por responsabilidad. Ejemplo: `team.model.Team` y `team.mapper.TeamMapper`.
- Las responsabilidades posibles son: `api`, `controller`, `dto`, `exception`, `mapper`, `model`, `repository` y `service`.
- Una feature usa de otra solo su subpaquete `api`. Ejemplo: `match` usa `team.api.TeamApi`, nunca `team.repository.TeamRepository`.
- El subpaquete `api` aparece recién cuando otra feature lo necesita.
- Las features no dependen en círculo. Ejemplo: `match` usa a `team`, así que `team` no usa a `match`.
- Una consulta que reúne datos de varias features va en una feature propia, que las usa por su `api`.
- Lo transversal, lo que no es de ninguna feature, vive en `shared`, con un subpaquete por tema. Ejemplo: `shared.error` para el manejo de errores, `shared.config` para la configuración de Spring y `shared.security` para la seguridad. Una utilidad va en el subpaquete del tema al que sirve.
- Nada transversal va al mismo nivel que las features.

## Capas

- Cada feature tiene tres capas cerradas: `controller`, `service` y `repository`. Ejemplo: `TeamController` depende de `TeamService`, y solo `TeamService` depende de `TeamRepository`.
- Una feature que solo reúne datos de otras no lleva `repository`: su `service` usa las `api` de las demás.
- El `controller` nunca accede al `repository`, aunque la operación sea una simple lectura. Ejemplo: el endpoint que lista equipos delega en `TeamService.listTeams(...)` en lugar de llamar directamente a `TeamRepository.findAllByTournamentIdOrderByIdAsc(...)`.
- El `controller` recibe el pedido HTTP y responde con el código de estado. Ejemplo: `TeamController.createTeam(...)` delega el alta en `TeamService` y responde 201 con lo que devuelve el service.
- Las rutas de los endpoints empiezan con `/api/v1`. Ejemplo: `TournamentController` atiende `/api/v1/tournaments`.
- El `service` contiene las reglas de negocio y coordina la transacción. Ejemplo: `TeamService.createTeam(...)` verifica que no exista otro equipo con el mismo nombre en el torneo antes de guardarlo.
- El `repository` se encarga exclusivamente del acceso a datos. Ejemplo: `TeamRepository.existsByTournamentIdAndName(...)` ejecuta la consulta a PostgreSQL.
- La anotación `@Transactional` vive en el `service`, nunca en el `controller` ni en el `repository`. Ejemplo: `TeamService.createTeam(...)` es el método anotado, no el endpoint ni el repository.
- El `controller` recibe y devuelve DTOs; la entidad no sale del `service`. Ejemplo: `TeamController.createTeam(...)` recibe un `TeamRequest` y devuelve un `TeamResponse`.
- El `service` recibe y devuelve los mismos DTOs que el `controller`: no hay DTOs propios del `service`. Ejemplo: `TeamService.createTeam(...)` recibe un `TeamRequest` y devuelve un `TeamResponse`.
- Los DTOs son `record`; la entidad es una clase. Ejemplo: `TeamRequest` y `TeamResponse` son records, y `Team` es una clase JPA.
- El mapeo de entidad a DTO y de DTO a entidad vive en una clase mapper por feature, en su subpaquete `mapper`, y la usa el `service`. Ejemplo: `TeamService` usa `TeamMapper`.
- El mapper solo convierte datos: la lógica de negocio queda en el `service`. Ejemplo: que el nombre no se repita en el torneo lo controla `TeamService`, no `TeamMapper`.
- El formato de la entrada se valida en el DTO con Bean Validation, y el `controller` marca el request con `@Valid`: si no cumple, responde 400. Ejemplo: `@NotBlank` en el nombre del equipo.

## Interfaces e inyección

- Dentro de una feature, las clases dependen de clases concretas. Ejemplo: `TeamController` recibe `TeamService`.
- El repository es la excepción: es una interfaz, porque Spring Data JPA genera su implementación. Ejemplo: `TeamRepository` extiende `JpaRepository`.
- El mapper es un bean con `@Component` y una clase concreta. Ejemplo: `TeamMapper` lleva `@Component`.
- Cuando una feature depende de otra, usa una interfaz por rol, con solo los métodos que necesita, en el subpaquete `api` de la otra feature. Ejemplo: `match` recibe `team.api.TeamApi`.
- Dentro de una feature, una interfaz aparece solo cuando la pide un patrón, como Strategy. Ejemplo: `SanctionStrategy`, con `YellowCardSanction` para las tarjetas amarillas y `RedCardSanction` para las rojas.
- Cuando una interfaz tiene varias implementaciones, cada una lleva `@Component` con un nombre, y el service las recibe todas en un `Map<String, Interfaz>` cuya clave es el nombre del bean. El service elige la implementación según el pedido. Ejemplo: `SanctionService` recibe `Map<String, SanctionStrategy>` y usa `"redCard"` para una tarjeta roja.
- Las dependencias del código de producción se inyectan por constructor, con campos `final`. Con un solo constructor no hace falta `@Autowired`. Ejemplo: `TeamService` recibe `TeamRepository`, `TeamMapper` y `TournamentApi` en su constructor.

## Persistencia

- Flyway crea y cambia el esquema, con una migración por cambio. Ejemplo: `V2__create_team.sql` crea la tabla `team`.
- Las migraciones viven en `src/main/resources/db/migration` y se nombran `V<n>__<descripcion>.sql`. Ejemplo: `V1__create_tournament.sql`.
- Hibernate solo valida el esquema al arrancar: `ddl-auto: validate`. Ejemplo: si `Team` tiene el campo `name` y la tabla no tiene la columna, la aplicación no arranca.
- `open-in-view` queda desactivado: la sesión de JPA se abre y se cierra en el service. Ejemplo: `TeamService` arma el `TeamResponse` antes de devolverlo, y el controller recibe solo el DTO.
- Desarrollo y tests usan la misma base, `postgres:18`: `compose.yaml` en desarrollo y Testcontainers en los tests.
- Los tests ejecutan las mismas migraciones de Flyway al arrancar. Ejemplo: un test con Testcontainers arranca con las tablas que crean las migraciones.

## Errores

- El manejo de errores es global: un único handler en `shared.error`, `GlobalExceptionHandler`, con `@RestControllerAdvice` y extendiendo `ResponseEntityExceptionHandler`. Ejemplo: `TeamController` no tiene ningún `try/catch`.
- Todos los errores responden con `ProblemDetail`. Ejemplo: un torneo que no existe responde 404 con `"detail": "No existe el torneo con id 99"`.
- La validación responde 400 y suma la propiedad `errors`, con cada campo y su mensaje. Ejemplo: `"errors": { "name": "El nombre no debe estar vacío" }`.
- Dos excepciones base viven en `shared.error`: `NotFoundException` (404) y `BusinessRuleException` (409). El handler tiene un método para cada una.
- Cada feature define sus excepciones en su subpaquete `exception`, extendiendo una de las dos bases y con su propio mensaje. Ejemplo: `tournament.exception.TournamentNotFoundException` extiende `NotFoundException`.
- Los errores inesperados los atrapa un método para `Exception`: responde 500 con un `ProblemDetail` genérico, sin detalles técnicos, y registra la traza en el log. Ejemplo: `"detail": "Ocurrió un error inesperado"`.

## Tests

- Los tests de escenario corren contra la aplicación completa: `@SpringBootTest`, `MockMvc` y la base de Testcontainers. Ejemplo: el test del E9 de partidos registra un partido, pide registrarlo de nuevo y espera 409.
- Usan las clases reales del proyecto: ningún mock de nuestras capas. Ejemplo: el test del E9 de partidos no simula `MatchService`.
- Cada test lleva el id de su escenario en `@DisplayName`, con el formato `E<n>: <título>`. Ejemplo: `@DisplayName("E9: Rechazar un partido repetido responde 409")`.
- Las convenciones de cada test (dónde viven, cómo se llaman, cómo se aísla la base entre tests y cómo reciben sus dependencias) van a la skill de testing, no a la constitución.

## El agente

- Antes de escribir, explora el código y los documentos que toca el pedido.
- Si el pedido tiene un solo paso, hace el cambio directo. Ejemplo: "Corregí el mensaje de TeamNotFoundException".
- Si un pedido suelto, fuera del ciclo SDD, tiene dos o más pasos, escribe la lista de pasos y espera nuestro OK antes del primer cambio. Ejemplo: "Agregá la ciudad al equipo" son cuatro pasos: la migración, el campo en `Team`, los DTOs con su mapper y el test.
- Si una revisión encuentra algo para corregir, muestra el informe completo y espera nuestro OK antes de cambiar el código. Ejemplo: `/review` encuentra dos observaciones en `TournamentRequest`; el agente las muestra y nosotros decidimos cuáles se corrigen.
- Si le falta una definición, pregunta y propone una opción concreta, y espera nuestra respuesta. Ejemplo: "¿Les pongo 'Sin ciudad' a los equipos que ya existen?".
- Si el pedido va en contra de esta constitución, frena y pregunta. Ejemplo: un pedido para que el controller use el repository directo.
- Si es un problema técnico, documenta el bloqueo en su respuesta, con qué falló, qué probó y qué necesita. Nunca un workaround. Ejemplo: si Testcontainers no encuentra Docker, documenta el bloqueo y nos pide que levantemos Docker.
- Al cerrar, nada se da por hecho sin evidencia: un test o un comando corrido, con su resultado en la respuesta. Ejemplo: la salida del script de verificación de `AGENTS.md`.
- También muestra los archivos que cambió, con `git status`, para que revisemos el código.