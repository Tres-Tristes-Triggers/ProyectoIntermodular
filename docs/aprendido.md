# Lo que vamos aprendiendo

Cosas nuevas que usa el proyecto: qué son, por qué las usamos y dónde verlas. Cada issue añade las suyas en su mismo PR.

Las rutas de Java parten de `backend/src/main/java/com/trestristestriggers/gestionpla/`.

## Índice

- **Entorno:** [devcontainer](#devcontainer) · [carga de la base](#carga-de-la-base) · [CI](#ci)
- **Base de datos:** [validate](#ddl-auto-validate) · [pl_app](#usuario-pl_app) · [bloqueo](#bloqueo-pg_advisory_xact_lock) · [transacción](#transacción)
- **Java y Spring:** [capas](#capas) · [entidad y DTO](#entidad-y-dto) · [relaciones por id](#relaciones-por-id) · [@Query](#query) · [enumerados](#enumerados-con-texto) · [errores](#errores-comunes) · [Clock](#clock) · [filtro](#filtro-de-autenticación) · [@SoloRango](#solorango) · [BCrypt y hash](#bcrypt-y-hash-del-token)
- **API:** [contrato](#contrato-de-api) · [token de sesión](#token-de-sesión) · [paginación](#paginación) · [Swagger](#swagger)
- **Front:** [Ktor](#ktor) · [estado de la sesión](#estado-de-la-sesión) · [ViewModel](#viewmodel) · [pantalla que solo pinta](#pantalla-que-solo-pinta) · [rememberSaveable](#remembersaveable)

---

# Entorno

## Devcontainer
- **Qué es:** un contenedor de Docker donde se programa, con su propio Java.
- **Por qué:** los tres usamos las mismas versiones. Evita el «en mi equipo funciona».
- **Puerto 8080:** lo abre Docker (`ports`), no IntelliJ. Así el front llega al back igual en los tres ordenadores.
- **Dónde:** `.devcontainer/devcontainer.json` y `.devcontainer/docker-compose.yml`
- **Ojo:** desde dentro, la base está en `postgres:5432`; desde Windows, en `localhost:5434`.

## Carga de la base
- **Qué es:** cada vez que se enciende `pi-postgres`, carga los guiones que falten.
- **Por qué:** nadie tiene que cargar SQL a mano. Se puede repetir sin perder datos.
- **Dónde:** `database/preparar.sh`

## CI
- **Qué es:** GitHub compila y prueba el proyecto en cada PR. Significa «integración continua».
- **Por qué:** avisa de que algo se ha roto antes de fusionarlo.
- **Dónde:** `.github/workflows/`

# Base de datos

## ddl-auto: validate
- **Qué es:** al arrancar, Hibernate compara las entidades con las tablas y, si no coinciden, no arranca.
- **Por qué:** con `update`, Hibernate cambiaría las tablas por su cuenta. Aquí mandan los guiones de `database/`.
- **Dónde:** `backend/src/main/resources/application.yaml`

## Usuario pl_app
- **Qué es:** el usuario de PostgreSQL con el que se conecta el back. Solo tiene los permisos que necesita.
- **Por qué:** si hay un fallo en el código, la base impide el daño. Por ejemplo, `pl_app` no puede borrar usuarios.
- **Dónde:** `database/02-permisos.sql`
- **Ojo:** un `permission denied` suele significar que el código intenta algo que no debe. No se arregla dando más permisos sin hablarlo.

## Transacción
- **Qué es:** un grupo de cambios que se guarda entero o no se guarda. En Spring, `@Transactional` en el método del servicio.
- **Por qué:** al aprobar unas vacaciones cambia la solicitud y se crea la ausencia. Si falla lo segundo, lo primero se deshace.

## Bloqueo: pg_advisory_xact_lock
- **Qué es:** un turno de espera. Mientras una operación lo tiene, las demás que lo piden esperan.
- **Por qué:** en un turno hay 6 personas y el mínimo es 5. Si dos piden vacaciones a la vez, las dos comprobaciones ven 6, se aprueban las dos y quedan 4. Con el bloqueo, la segunda espera, ve 5 y se deniega.
- **Cómo se usa:** `bloqueo.bloquear();` en la primera línea de todo método que cambie solicitudes, jornadas, grupos o funciones. Los datos se leen después.
- **Dónde:** `comun/Bloqueo.java`
- **El nombre:** *advisory* es un acuerdo nuestro, no bloquea tablas; *xact* se suelta al acabar la transacción; `7` es el número del candado, el mismo para todos.

# Java y Spring

## Capas
- **Qué es:** el controlador recibe la petición, el servicio aplica las reglas y el repositorio habla con la base.
- **Por qué:** cada regla está en un solo sitio y se encuentra enseguida.

## Entidad y DTO
- **Qué es:** la entidad representa una tabla. El DTO representa lo que viaja en el JSON.
- **Por qué:** si se devolviera la entidad `Usuario`, saldría también el hash de la contraseña.
- **Dónde:** las entidades, en la carpeta `modelo/` de cada módulo.

## Relaciones por id
- **Qué es:** una entidad guarda `grupoId`, un número, y no un objeto `Grupo`.
- **Por qué:** los módulos quedan separados y no se lanzan consultas sin querer. La base ya comprueba que el grupo exista.
- **Dónde:** `usuarios/modelo/Usuario.java`

## @Query
- **Qué es:** una consulta escrita a mano en el repositorio, con los nombres de las clases en vez de los de las tablas (JPQL).
- **Por qué:** cruza varias tablas de una vez. `findBy…` solo sirve para búsquedas sencillas.
- **Dónde:** `JornadaRepository.jornadasQueHace` y `TrasladoRepository.grupoActivo`, en `horarios/repositorio/`

## Enumerados con texto
- **Qué es:** en Java se escribe `Rango.AGENTE`, y en la base y en el JSON es `"agente"`.
- **Por qué:** Java no deja escribir un valor que no existe, y la base queda legible.
- **Dónde:** `comun/ValorBd.java`, `comun/ConversorEnumBd.java` y `usuarios/modelo/Rango.java`

## Errores comunes
- **Qué es:** el servicio lanza una `ApiException` y una clase con `@RestControllerAdvice` la convierte en `{ codigo, mensaje }`.
- **Por qué:** todos los errores salen iguales y los controladores no necesitan `try/catch`.
- **Cómo se usa:** `throw ApiException.conflicto("SOLAPE", "Ya tienes otra solicitud esos días");`
- **Dónde:** `comun/error/`

## Clock
- **Qué es:** el reloj de la aplicación, en hora de Madrid. «Hoy» es `LocalDate.now(reloj)`.
- **Por qué:** el servidor puede estar en otra zona horaria. Además, en una prueba se puede fijar la hora.
- **Dónde:** `comun/RelojConfig.java`

## Guardar sin save
- **Qué es:** dentro de `@Transactional`, JPA detecta los cambios en una entidad leída de la base y los guarda al terminar.
- **Por qué:** al cancelar una solicitud basta con cambiar sus campos.
- **Dónde:** `cancelar`, en `solicitudes/servicio/SolicitudServicio.java`

## Mock
- **Qué es:** un objeto de mentira que responde lo que le digamos en una prueba.
- **Por qué:** permite probar las reglas de un servicio sin base de datos.
- **Dónde:** `VacacionesServicioTest`, en las pruebas del back

# API

## Contrato de API
- **Qué es:** el acuerdo entre el front y el back: qué se pide, qué se responde y qué errores hay.
- **Por qué:** los dos lados se pueden programar a la vez y encajan al final.
- **Dónde:** `docs/api/`, empezando por `convenciones.md`

## Token de sesión
- **Qué es:** una cadena que recibe la aplicación al iniciar sesión y envía en las peticiones para identificarse.
- **Por qué:** permite al servidor reconocer a quien llama sin enviar la contraseña en cada petición.
- **Dónde:** `usuarios/servicio/AutenticacionServicio.java` y `usuarios/seguridad/FiltroAutenticacion.java`

## Paginación
- **Qué es:** pedir la lista por trozos, por ejemplo de 20 en 20.
- **Por qué:** traer todas las publicaciones de golpe sería cada vez más lento.
- **Cómo se usa:** `GET /api/publicaciones?pagina=0&tamano=20`. La primera página es la 0.
- **Dónde:** `bandejas/repositorio/PublicacionRepository.java` y `bandejas/dto/PaginaDTO.java`

## Swagger
- **Qué es:** una página que enseña todas las rutas de la API y deja probarlas.
- **Por qué:** se comprueba una ruta sin tener hecha la pantalla.
- **Cómo se usa:** con el back encendido, `http://localhost:8080/swagger-ui/index.html`
- **Dónde:** `comun/OpenApiConfig.java`

## Filtro de autenticación
- **Qué es:** una pieza que revisa las peticiones antes de que lleguen al controlador.
- **Por qué:** comprueba el token y las reglas de acceso en un punto común.
- **Dónde:** `usuarios/seguridad/FiltroAutenticacion.java`


## @SoloRango
- **Qué es:** una anotación que indica qué rangos pueden usar un método del controlador.
- **Por qué:** permite declarar la restricción junto a la ruta y comprobarla antes de ejecutar el método.
- **Cómo se usa:** `@SoloRango({Rango.INSPECTOR, Rango.INTENDENTE})`
- **Dónde:** `usuarios/seguridad/SoloRango.java` e `InterceptorRangos.java`


## BCrypt y hash del token
- **Qué es:** BCrypt transforma las contraseñas para guardarlas; SHA-256 transforma el token antes de guardarlo en la sesión.
- **Por qué:** la base no necesita guardar ni la contraseña ni el token originales. El hash del token permite buscar la sesión en cada petición.
- **Dónde:** `usuarios/configuracion/ContrasenaConfig.java` y `usuarios/servicio/AutenticacionServicio.java`

# Front

Estas rutas parten de `frontend/shared/src/commonMain/kotlin/com/trestristestriggers/gestionpla/`.

## Ktor
- **Qué es:** la librería con la que el front hace peticiones HTTP. Vale para escritorio y Android.
- **Por qué:** `ClienteApi` la envuelve: pone el token y convierte los errores, y nadie lo repite en cada pantalla.
- **Cómo se usa:** `val turnos: List<Turno> = api.get("/api/turnos")`. Si falla, lanza un `FalloApi` con el texto que se enseña.
- **Dónde:** `red/ClienteApi.kt`

## Estado de la sesión
- **Qué es:** un único valor que dice si la persona está fuera, dentro o cambiando la contraseña. `App` elige la pantalla mirándolo.
- **Por qué:** si el token caduca, cambia ese valor y se vuelve al acceso desde cualquier pantalla.
- **Dónde:** `sesion/Sesion.kt` y `App.kt`

## ViewModel
- **Qué es:** guarda lo que se escribe en una pantalla y lanza las peticiones.
- **Por qué:** al girar el móvil, Android vuelve a crear la pantalla. El ViewModel no se pierde.
- **Dónde:** `ui/acceso/AccesoViewModel.kt`

## Pantalla que solo pinta
- **Qué es:** una pantalla que recibe los datos y avisa de lo que se pulsa, sin hablar con la API.
- **Por qué:** se puede ver con datos inventados, sin encender el back.
- **Cómo se usa:** `ListaPublicaciones(publicaciones = vm.publicaciones, onAbrir = vm::abrir, ...)`
- **Dónde:** `ui/bandejas/ListaPublicaciones.kt`. Los datos se los da `PantallaBandejas.kt`

## rememberSaveable
- **Qué es:** guarda un valor de la pantalla, como lo escrito en un campo, también al girar el móvil.
- **Por qué:** con una variable normal se perdería cada vez que se vuelve a pintar.
- **Dónde:** `ui/bandejas/FormularioPublicacion.kt`

---

## Plantilla para añadir algo

```markdown
## Nombre
- **Qué es:** en una o dos frases, sin palabras que haya que buscar.
- **Por qué:** qué problema tendríamos sin ello.
- **Cómo se usa:** solo si hace falta un ejemplo.
- **Dónde:** el archivo donde se ve.
```

## ImageIO

- **Qué es:** una herramienta de Java para leer y escribir imágenes.
- **Por qué:** permite comprobar que el archivo contiene una imagen y convertirla a JPEG.
- **Dónde:** `backend/src/main/java/com/trestristestriggers/gestionpla/usuarios/servicio/PerfilServicio.java`.


## Prueba de integración

- **Qué es:** una prueba que comprueba cómo funcionan varias piezas juntas, por ejemplo un repositorio y PostgreSQL.
- **Por qué:** una prueba con repositorios simulados no comprueba que la consulta real funcione contra la base.
- **Dónde:** `backend/src/test/java/com/trestristestriggers/gestionpla/horarios/repositorio/JornadaRepositoryDatosFicticiosTest.java`.