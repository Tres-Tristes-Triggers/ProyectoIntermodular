# Contratos de API: cómo se leen y qué tienen en común

Lee esto una vez antes de tu primera issue. Lo que se dice aquí vale para todos los contratos y no se repite en ellos.

## Qué es un contrato

Es el acuerdo entre el front y el back sobre **qué se piden y qué se responden**: la ruta, los datos que viajan y los errores posibles. Lo importante es que los dos lados se pueden programar por separado y encajan al final.

- **Lo que está en el contrato no se cambia por tu cuenta.** Un campo con otro nombre rompe el otro lado sin avisar.
- **Lo que no está es libre:** clases, métodos, consultas y diseño de la pantalla los decide quien hace la issue.
- **Si falta algo o no se puede cumplir**, no lo improvises: coméntalo en la issue. Si el equipo está de acuerdo, primero se corrige el contrato (rama `docs/…` y PR) y después el código.

## Cómo está organizado cada contrato

| Apartado | Para qué te sirve |
|---|---|
| Ficha del principio | Qué issues cubre, de qué depende y qué tablas usa |
| Resumen de rutas | Encontrar las de tu issue: un contrato puede cubrir varias |
| Una sección por ruta | Quién puede usarla, qué se envía, qué hace el servidor, qué responde y qué errores da |
| Reglas | Las normas de la Policía que hay que programar, con un ejemplo hecho |
| En la pantalla | Qué tiene que hacer el front con cada respuesta |
| Cómo comprobarlo | Casos con los datos ficticios y el resultado que debe salir |

## En qué orden trabajar una issue

1. Lee la issue y, en el contrato, solo las rutas que cita. Comprueba que las issues de las que depende están en `develop`.
2. **Back:** DTO de entrada y de salida → repositorio → servicio (aquí van las reglas) → controlador. Pruébalo con un cliente HTTP, como el de IntelliJ, antes de tocar la pantalla.
3. **Front:** las mismas clases de datos en Kotlin → llamada con Ktor → ViewModel → pantalla. Si el back no está listo, empieza con un JSON de ejemplo del contrato.
4. Repasa «Cómo comprobarlo» y los criterios de aceptación de la issue. Abre el PR.

Dónde va cada regla: el **front** ayuda a no equivocarse (desactiva un botón, avisa de un campo vacío), pero el **back** lo comprueba siempre, porque cualquiera puede llamar a la API sin pasar por la pantalla.

## Formato de los datos

| Dato | Cómo viaja | Ejemplo |
|---|---|---|
| Ruta base | Todo cuelga de `/api` | `/api/turnos` |
| Nombres de campo | `camelCase` | `fechaInicio` |
| Fecha | `AAAA-MM-DD` | `"2027-01-18"` |
| Hora de un turno | `HH:mm` | `"05:50"` |
| Momento exacto | ISO-8601 con zona | `"2027-01-18T05:48:00+01:00"` |
| Valor de una lista cerrada | Minúsculas y guion bajo, como en la base | `"cambio_turno"` |
| Sin valor | `null`; el campo se envía igualmente | `"funcion": null` |
| Lista vacía | `[]`, nunca `null` | `"adjuntos": []` |
| Lista larga | Va completa. Solo `GET /api/publicaciones` se pide por páginas | |

- **«Hoy» es la fecha de Madrid**, no la del servidor: `LocalDate.now(ZoneId.of("Europe/Madrid"))`.
- En las rutas, `{id}` se sustituye por un número: `/api/turnos/3`. Lo que va detrás de `?` son filtros opcionales, salvo que se diga lo contrario.
- Los `id` de los ejemplos son inventados. Los reales los asigna la base: consíguelos con una consulta, no los escribas en el código.

## Identificarse

Todas las rutas, salvo los dos inicios de sesión, llevan esta cabecera con el token que devolvió el login:

```
Authorization: Bearer <token>
```

El servidor sabe **quién** llama por el token. Por eso ninguna petición lleva «mi id» en el cuerpo: si lo llevara, cualquiera podría hacerse pasar por otra persona.

## Respuestas correctas

| Código | Significa | Lleva cuerpo |
|---|---|---|
| `200` | Hecho; aquí tienes el resultado | Sí |
| `201` | Creado; aquí tienes lo creado | Sí |
| `204` | Hecho; no hay nada que devolver | No |

## Errores

Todos tienen la misma forma:

```json
{ "codigo": "TURNO_BAJO_MINIMO", "mensaje": "El turno se queda por debajo de 5 personas" }
```

`codigo` no cambia nunca y es lo que mira el front para decidir qué hacer. `mensaje` es el texto que se enseña a la persona y puede cambiar.

Estos valen para cualquier ruta y **no se repiten en cada contrato**:

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400 | `DATOS_INVALIDOS` | Falta un campo obligatorio, tiene mal formato, la fecha de fin es anterior a la de inicio o un `id` **del cuerpo** no existe |
| 401 | `NO_AUTENTICADO` | No hay token, no existe o ha caducado |
| 403 | `CAMBIO_CONTRASENA_REQUERIDO` | Todavía no ha cambiado la contraseña inicial |
| 403 | `SIN_PERMISO` | Por su rango o función no puede hacer esto |
| 404 | `NO_ENCONTRADO` | Lo que indica el `id` **de la ruta** no existe, o existe pero esa persona no debe saberlo |
| 409 | El de cada contrato | La petición es correcta, pero choca con una regla o con el estado actual |
| 500 | `ERROR_INTERNO` | Fallo del servidor. El detalle está en su registro, no en la respuesta |

**Orden de comprobación:** 401 → 403 de contraseña → 403 por rango → 400 → 404 → 403 por el dato concreto → 409. Así dos personas que programan rutas distintas responden igual ante el mismo caso. Si se incumplen varias reglas `409`, se devuelve la primera en el orden de la tabla del contrato.

En el back, una sola clase con `@RestControllerAdvice` convierte las excepciones en estas respuestas. En el front, un único cliente HTTP las interpreta. La primera se hace en la #29 y la segunda, en la #15.

## Quién es quién

`rango` y `funcion` son dos cosas distintas:

| Término | Significa | Cómo se comprueba |
|---|---|---|
| **agente** | Policía de un grupo de calle | `rango = agente` |
| **oficial**, **suboficial** | Agentes que además dirigen su grupo; como mucho uno de cada por grupo | `rango = agente` y `funcion` |
| **jefe de turno** | El oficial del grupo, aunque ese día libre; si no está disponible, el suboficial | Se calcula: ver «Quién revisa» en `solicitudes.md` |
| **inspector**, **intendente** | Los mandos. El intendente está por encima | `rango` |
| **mando** | Inspector o intendente. El oficial **no** es mando en estos contratos | `rango` |
| **jefatura** | Personal de la comisaría que no es policía. Solo usa las bandejas | `rango = jefatura` |
| **administrador** | Cuenta técnica aparte: ni trabaja ni pide nada | Tabla `administrador` |

`jefatura` solo puede usar `/api/auth/*`, `/api/etiquetas`, `/api/publicaciones`, `/api/adjuntos` y `GET /api/grupos`. En el resto recibe `403 SIN_PERMISO`, aunque el contrato diga «cualquiera».

El rango, la función y si sigue de alta **se leen de la base en cada petición**: si a alguien le cambian el rango, tiene efecto al momento.

## Objetos que se repiten

Cuando un contrato dice `UsuarioResumen`, `Grupo` o `Turno`, es exactamente esto:

```json
{ "id": 12, "nip": "10003", "nombre": "Pablo", "apellidos": "Ejemplo Ficticio", "rango": "agente", "funcion": null }
```
```json
{ "id": 5, "nombre": "Grupo 1" }
```
```json
{ "id": 1, "nombre": "Mañana", "horaInicio": "05:50", "horaFin": "14:10" }
```

- `rango`: `agente`, `inspector`, `intendente` o `jefatura`. `funcion`: `oficial`, `suboficial` o `null`.
- Si `horaFin` es menor que `horaInicio`, el turno acaba al día siguiente (la noche, de 21:50 a 06:10). Ese turno pertenece al día en que **empieza**.

**Nunca se devuelven** contraseñas, hashes, tokens de otras personas ni el contenido de un archivo dentro de una lista. Para no hacerlo sin querer, el controlador devuelve DTO y nunca la entidad de la base.

## Palabras del proyecto

| Palabra | Significa |
|---|---|
| **Cuadrante** | El calendario de trabajo de un grupo |
| **Patrón** | El ciclo de semanas que se repite y del que sale el cuadrante |
| **Jornada** | Una persona trabaja un turno un día. Es una fila de `jornada` |
| **Generar** | Crear las jornadas a partir del patrón, hasta una fecha |
| **Previsión** | Turnos calculados con el patrón para fechas aún sin generar. No están guardados |
| **Ausencia** | Días en que alguien no trabaja por vacaciones, día libre, permiso o baja |
| **Sustitución** | Efecto de un cambio de turno aprobado: la jornada de una persona la hace otra |
| **Cobertura** | Un voluntario refuerza un turno que se ha quedado corto |
| **Traslado** | Alguien trabaja unos días con otro grupo y después vuelve al suyo |
| **Grupo activo** | El grupo con el que trabaja una persona un día concreto: el del traslado, si lo hay, o el suyo |
| **Efectivos** | Cuántas personas trabajan de verdad en un turno, descontando ausencias |

## Cuando dos personas actúan a la vez

Dos peticiones simultáneas pueden comprobar «quedan 6» y aprobar las dos. Para evitarlo, toda operación que **escriba** en solicitudes, jornadas, grupos o funciones empieza con el mismo bloqueo, que hace esperar a la segunda hasta que acaba la primera:

```java
@Transactional
public void aprobar(...) {
    bloqueo.bloquear();   // SELECT pg_advisory_xact_lock(7), siempre la primera línea
    // leer los datos, comprobar las reglas y guardar
}
```

Se lee **después** de bloquear; lo leído antes puede estar anticuado. El componente `bloqueo` se escribe una vez y lo usan todos los servicios.

## Piezas comunes: quién las hace

Varias issues van a la vez y necesitan lo mismo. Para no escribirlo tres veces, cada pieza tiene una issue; las demás la usan. Si llegas a necesitar una que aún no está, avisa en el grupo antes de hacerla.

| Pieza | Qué hace | Se hace en |
|---|---|---|
| `ApiException` | Lanzarla en el servicio basta para responder un error: `throw ApiException.conflicto("SOLAPE", "…")` | #29 |
| `Clock` | El reloj, en hora de Madrid: `LocalDate.now(reloj)` es «hoy» | #29 |
| `Bloqueo.bloquear()` | El bloqueo de arriba. Fuera de una transacción da error | #29 |
| `TrasladoRepository.grupoActivo(usuarioId, fecha)` | El `id` del grupo del traslado que cubra esa fecha o, si no hay, el suyo. Vacío si no tiene grupo | #29 |
| `JornadaRepository.jornadasQueHace(usuarioId, desde, hasta)` | Sus jornadas, sin las que ha cedido y con las que ha cogido a otros. No quita los días en que está ausente | #29 |
| `UsuarioActual` | Como parámetro del controlador, dice quién llama | #15 |
| `@SoloRango({…})` | En el controlador, qué rangos pueden usar la ruta. Sin ella, cualquiera menos jefatura | #15 |
| Cliente HTTP del front | Envía el token e interpreta los errores | #15 |
| Efectivos de un turno | Cuántos trabajan de verdad | #34 |
| Generar jornadas de una persona o de un grupo | Aplica el patrón | #40 |
| Comprobar el descanso | 8 horas entre dos turnos | La primera que llegue de #36, #39 y #41 |
| `GET /api/grupos` y `GET /api/grupos/{id}` | Para listas y selectores | La primera que las necesite; en principio, #37 |

## Datos para probar

Los datos ficticios están en `database/desarrollo/04-datos-ficticios.sql`. En su cabecera están la contraseña común de las cuentas de prueba, los turnos de cada grupo por semana y los casos preparados.

| Quién | NIP |
|---|---|
| Agente del grupo 1 | 10003 |
| Oficial y suboficial del grupo 1 | 10001 y 10002 |
| Agente que aún debe cambiar la contraseña | 10042 |
| Inspectores | 90003 a 90006 |
| Intendente | 90002 |
| Personal de jefatura | 90001 |

Los casos de «Cómo comprobarlo» usan fechas de enero y febrero de 2027. Si ya han pasado, busca en la cabecera del guion otra semana en la que el grupo haga ese turno.

El grupo 1 va del 10001 al 10007, el 2 del 10008 al 10014, y así hasta el 6. En cada grupo, el primero es el oficial y el segundo, el suboficial.

## Pedir ayuda a una IA

Pásale **tres textos**: este documento, el contrato y tu issue. Dile en qué paso estás y pega el código que ya tengas o el error completo.

Para la IA que los reciba:

- El proyecto es una app de turnos para una Policía Local, hecha por tres estudiantes de 2.º de DAM. Back: Java 21, Spring Boot 4.1, JPA y PostgreSQL 18, por capas (controlador, servicio, repositorio) y con DTO. Front: Kotlin Multiplatform y Compose Multiplatform con MVVM y Ktor, para Android y escritorio.
- Quien pregunta es la primera vez que desarrolla con contratos. Guía por pasos y explica el porqué. No entregues la issue entera hecha: en el PR tiene que saber explicar su código.
- El contrato manda. No cambies rutas, campos ni códigos, ni añadas funciones que no pide. Si ves un hueco o una contradicción, dilo y propón que lo decida el equipo.
- Las tablas las crean los guiones de `database/` y Hibernate solo las valida (`ddl-auto: validate`). No propongas que Hibernate las genere o las cambie.
- La aplicación se conecta como `pl_app`, que no puede borrar ni modificar todo. Un `permission denied` indica que el código intenta algo que no debe, no que falte un permiso.
- Usa solo datos ficticios. Nunca pidas ni escribas contraseñas reales.
