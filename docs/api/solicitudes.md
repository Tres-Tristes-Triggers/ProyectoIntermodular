# Contrato de API: solicitudes

| | |
|---|---|
| **Issues** | #31 Vacaciones · #32 Revisión · #34 Mínimo de 5 · #35 Permisos, licencias, días libres y bajas · #36 Cambio de turno · #43 Anular |
| **Depende de** | #15 Login, #18 Datos ficticios. La #34 va después de #31 y #32; la #35 y la #36, después de la #34 |
| **Tablas** | `solicitud`, `tipo_permiso`, `dias_vacaciones`, `adjunto_solicitud`, `ausencia`, `sustitucion` |
| **Lee antes** | [`convenciones.md`](convenciones.md). Si pides ayuda a una IA, pásale los dos y la issue |

Todo lo que alguien pide (vacaciones, un día libre, un permiso, una baja o cambiar un turno) es una **solicitud**. Cambian las reglas de cada tipo, pero el objeto, los estados y las rutas son los mismos. Por eso un solo contrato sirve para seis issues.

## Qué parte es la tuya

| Issue | Lee |
|---|---|
| Todas | «El recorrido de una solicitud» y «El objeto `Solicitud`» |
| #31 Vacaciones | Crear (`vacaciones`), Mis solicitudes, Saldo, Cancelar, «Contar días de vacaciones» y, de «Quién revisa», solo «En qué estado nace» |
| #32 Revisión | Pendientes, Detalle, Todas, Revisadas, las dos revisiones y «Quién revisa» |
| #34 Mínimo de 5 | «El mínimo de 5» y «Oficial y suboficial no faltan a la vez». No hay rutas nuevas: se añaden reglas a crear y a aprobar |
| #35 Permisos y bajas | Tipos de permiso, Crear (`dia_libre`, `permiso`, `baja_medica`), Corregir una baja y Adjuntos |
| #36 Cambio de turno | Crear (`cambio_turno`), Responder como compañero, «Cambio de turno» |
| #43 Anular | Anular |

**Dónde acaba cada una**

- La #31 y la #32 van a la vez. La #32 no espera a nadie: prueba con las solicitudes de los datos ficticios.
- «Quién revisa» es un método, `primerRevisor(solicitud)`, y es de la #32. La #31 no lo necesita: el estado en que nace depende solo de quién pide.
- Las reglas de cada tipo van en **un** método que se llama al crear y al aprobar. Lo escribe la #31 para las vacaciones; la segunda de las dos que se fusione lo conecta con la aprobación.
- La #32, al aprobar, crea la `ausencia`. Las `sustitucion` de los cambios son de la #36: hasta entonces, aprobar un `cambio_turno` no está disponible.
- Un `tipo` que aún no está programado responde `400 DATOS_INVALIDOS`.

## El recorrido de una solicitud

```
cambio_turno ──► espera_companero ──┐ acepta
                                    ▼
vacaciones, día libre, ──► primera_revision ──► revision_final ──► aprobada ──► anulada
licencia                     (oficial)           (inspector)          ▲
                                                                      │
permiso de derecho, baja médica ──────────────────────────────────────┘

Un «no» del compañero o de cualquiera de los dos revisores ──► rechazada
Quien la pidió se arrepiente antes de que se resuelva       ──► cancelada
```

| Estado | Significa | Quién actúa ahora |
|---|---|---|
| `espera_companero` | El compañero aún no ha contestado | El compañero |
| `primera_revision` | La mira el jefe de turno | Oficial o, si no está disponible, suboficial |
| `revision_final` | La mira el mando | Inspector o intendente |
| `aprobada` | Concedida y con efecto en el cuadrante | Nadie, salvo para anularla |
| `rechazada` | Denegada. Final | Nadie |
| `cancelada` | La retiró quien la pidió, antes de resolverse. Final | Nadie |
| `anulada` | Estaba aprobada y se deshizo. Final | Nadie |

Las tres primeras son las **pendientes**. Una solicitud está **viva** para alguien si está pendiente o `aprobada` y esa persona la pidió **o es el compañero** del cambio.

**La revisión es por orden.** Primero el de menor rango; si aprueba, pasa al siguiente; si cualquiera deniega, queda `rechazada` y ahí termina. El inspector no puede adelantarse: si lo intenta con una en `primera_revision`, recibe `409 ESTADO_NO_VALIDO`.

## El objeto `Solicitud`

```json
{
  "id": 7,
  "tipo": "vacaciones",
  "estado": "revision_final",
  "solicitante": { "id": 26, "nip": "10017", "nombre": "Lucía", "apellidos": "Ejemplo Ficticio", "rango": "agente", "funcion": null },
  "companero": null,
  "tipoPermiso": null,
  "fechaInicio": "2027-01-18",
  "fechaFin": "2027-01-24",
  "justificacion": null,
  "creadaEn": "2026-12-19T10:00:00+01:00",
  "companeroAcepta": null,
  "companeroRespondioEn": null,
  "primerRevisor": { "id": 24, "nip": "10015", "nombre": "Paula", "apellidos": "Ejemplo Ficticio", "rango": "agente", "funcion": "oficial" },
  "primeraRevisionEn": "2026-12-21T10:00:00+01:00",
  "revisorFinal": null,
  "revisionFinalEn": null,
  "motivoRechazo": null,
  "cerradaPor": null,
  "cerradaEn": null,
  "adjuntos": []
}
```

| Campo | Qué es |
|---|---|
| `tipo` | `vacaciones`, `dia_libre`, `permiso`, `baja_medica` o `cambio_turno` |
| `tipoPermiso` | Solo en `permiso`: `{ "id": 8, "nombre": "Licencia por estudios", "esDerecho": false }` |
| `companero` | Solo en `cambio_turno`. `UsuarioResumen`, como `primerRevisor`, `revisorFinal` y `cerradaPor` |
| `fechaFin` | Incluida. `null` solo en una baja sin fecha de vuelta |
| `companeroAcepta` | `null` sin contestar, `true` o `false` |
| `cerradaPor`, `cerradaEn` | Quién y cuándo la canceló o anuló |
| `adjuntos` | `[ { "id": 3, "nombre": "justificante.pdf", "tipoMime": "application/pdf" } ]`. Llega vacía a quien no puede descargarlos |

Todas las rutas que crean o cambian una solicitud **devuelven este objeto ya actualizado**, para que la pantalla no tenga que volver a pedirlo.

## Resumen de rutas

| Ruta | Para qué | Quién | Issue |
|---|---|---|---|
| `POST /api/solicitudes` | Pedir | Agente, inspector, intendente | #31, #35, #36 |
| `GET /api/solicitudes/mias` | Las mías | Cualquiera | #31 |
| `POST /api/solicitudes/{id}/cancelar` | Retirarla | Quien la pidió | #31 |
| `GET /api/vacaciones/{anio}` | Mi saldo | Cualquiera | #31 |
| `GET /api/usuarios/{id}/vacaciones/{anio}` | Saldo de otra persona | Inspector, intendente | #37 |
| `PUT /api/usuarios/{id}/vacaciones/{anio}` | Cambiar sus días | Inspector, intendente | #37 |
| `GET /api/solicitudes/pendientes` | Las que esperan algo de mí | Cualquiera | #32, #36 |
| `GET /api/solicitudes/{id}` | Detalle | Los implicados | #32 |
| `GET /api/solicitudes` | Buscar entre todas | Inspector, intendente | #32 |
| `GET /api/solicitudes/revisadas` | Las que revisé yo | Cualquiera | #32 |
| `POST /api/solicitudes/{id}/primera-revision` | Primer visto bueno | Jefe de turno | #32 |
| `POST /api/solicitudes/{id}/revision-final` | Decisión final | Inspector o intendente | #32 |
| `POST /api/solicitudes/{id}/companero` | Aceptar o no el cambio | El compañero | #36 |
| `GET /api/tipos-permiso` | Lista de permisos | Cualquiera | #35 |
| `PATCH /api/solicitudes/{id}/baja` | Corregir o cerrar una baja | Inspector | #35 |
| `POST /api/solicitudes/{id}/adjuntos` | Subir un justificante | Quien la pidió | #35 |
| `GET /api/adjuntos-solicitud/{id}` | Descargarlo | Ver Adjuntos | #35 |
| `POST /api/solicitudes/{id}/anular` | Deshacer una aprobada | Ver Anular | #43 |

«Cualquiera» no incluye a jefatura, que no usa las solicitudes.

---

## `POST /api/solicitudes`: pedir

**Envía** `tipo` y, según cuál sea:

| `tipo` | Campos obligatorios | Opcionales | Nace en |
|---|---|---|---|
| `vacaciones`, `dia_libre` | `fechaInicio`, `fechaFin` | | Revisión |
| `permiso` que es un derecho | `tipoPermisoId`, `fechaInicio`, `fechaFin` | | `aprobada` |
| `permiso` que no lo es (licencia) | `tipoPermisoId`, `fechaInicio`, `fechaFin` | | Revisión |
| `baja_medica` | `fechaInicio` | `fechaFin` | `aprobada` |
| `cambio_turno` | `companeroId`, `justificacion`, `fechaInicio`, `fechaFin` | | `espera_companero` |

```json
{ "tipo": "vacaciones", "fechaInicio": "2027-02-01", "fechaFin": "2027-02-07" }
```
```json
{ "tipo": "permiso", "tipoPermisoId": 8, "fechaInicio": "2027-02-15", "fechaFin": "2027-02-19" }
```
```json
{ "tipo": "cambio_turno", "companeroId": 27, "justificacion": "Cita médica de un familiar",
  "fechaInicio": "2027-01-18", "fechaFin": "2027-01-24" }
```

«Revisión» es `primera_revision` o `revision_final`, según quién pide (ver «En qué estado nace»).

En una baja médica no se pide el motivo ni el diagnóstico, ni hay dónde guardarlos.

**Qué hace el servidor**

1. Bloquea (ver convenciones) y comprueba las reglas de la tabla.
2. Guarda la solicitud con el estado que toca.
3. Si nace `aprobada`, crea también su fila en `ausencia`, en la misma operación.

**Responde `201`** con la `Solicitud`.

| Estado | `codigo` | Cuándo | Vacaciones | Día libre | Licencia | Derecho | Baja | Cambio |
|---|---|---|:-:|:-:|:-:|:-:|:-:|:-:|
| 400 | `DATOS_INVALIDOS` | Falta un campo del tipo, sobra uno de otro tipo o las fechas están al revés | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| 400 | `DATOS_INVALIDOS` | `fechaInicio` es anterior a hoy | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| 409 | `BAJA_YA_ABIERTA` | Ya tiene una baja sin fecha de vuelta | | | | | ✓ | |
| 409 | `CUADRANTE_NO_GENERADO` | `fechaFin` pasa de lo generado para su grupo, o no tiene grupo. En un cambio, se miran los de los dos | ✓ | ✓ | ✓ | | | ✓ |
| 409 | `SIN_JORNADA` | Está generado, pero esos días no trabaja ninguno | ✓ | ✓ | ✓ | | | |
| 409 | `JORNADA_EMPEZADA` | El primer turno de esos días ya ha empezado. En un cambio, el de cualquiera de los dos | ✓ | ✓ | ✓ | | | ✓ |
| 409 | `SOLAPE` | Ya tiene otra solicitud viva que coincide en algún día | ✓ | ✓ | ✓ | | | ✓ |
| 409 | `SIN_DIAS_DISPONIBLES` | No le quedan días de vacaciones | ✓ | | | | | |
| 409 | `MANDOS_COINCIDEN` | Es oficial o suboficial, y el otro no está en alguna de esas jornadas | ✓ | ✓ | ✓ | | | ✓ |
| 409 | `TURNO_BAJO_MINIMO` | Algún turno quedaría con menos de 5 | ✓ | ✓ | ✓ | | | |
| 409 | `DISTINTO_RANGO` | El compañero tiene otro rango | | | | | | ✓ |
| 409 | `CAMBIO_NO_POSIBLE` | Ver «Cambio de turno» | | | | | | ✓ |
| 409 | `SIN_DESCANSO` | Ver «Cambio de turno» | | | | | | ✓ |

La baja y el permiso que es un derecho **se admiten siempre**, desde el mismo día, trabaje o libre y aunque el turno baje de 5. Si baja, se avisa.

En la #31 se programan las reglas de vacaciones salvo `MANDOS_COINCIDEN` y `TURNO_BAJO_MINIMO`, que llegan con la #34.

## `GET /api/solicitudes/mias`: las mías

Las que he pedido y los cambios en los que soy el compañero. Filtro opcional: `?estado=aprobada`.

**Responde `200`** con una lista de `Solicitud`, primero la más reciente (`creadaEn`).

## `POST /api/solicitudes/{id}/cancelar`: retirarla

No envía nada. Pasa a `cancelada` y guarda quién y cuándo. **Responde `200`** con la `Solicitud`.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 403 | `SIN_PERMISO` | Puede verla, pero no la pidió |
| 409 | `ESTADO_NO_VALIDO` | Ya no está pendiente. Si está aprobada, no se cancela: se anula |

## `GET /api/vacaciones/{anio}`: mi saldo

**Responde `200`**

```json
{ "anio": 2027, "total": 22, "gastados": 7, "pendientes": 0, "disponibles": 15 }
```

| Campo | Qué es |
|---|---|
| `total` | Los días de `dias_vacaciones` para esa persona y año o, si no hay fila, 22 |
| `gastados` | Días de sus vacaciones `aprobada` |
| `pendientes` | Días de sus vacaciones en `primera_revision` o `revision_final` |
| `disponibles` | `total - gastados - pendientes` |

En enero, la pantalla pide **los dos años**, el anterior y el nuevo: el 15 de enero de 2027 aún se pueden gastar los días que sobraron de 2026, que caducan el 31. El resto del año pide solo el actual.

`GET /api/usuarios/{id}/vacaciones/{anio}` devuelve lo mismo de otra persona. `PUT` en esa misma ruta, con `{ "dias": 26 }`, cambia su total y responde `200` con el saldo. `dias` negativo da `400`.

## `GET /api/solicitudes/pendientes`: las que esperan algo de mí

Lo que devuelve depende de quién pregunta:

| Quién | Recibe |
|---|---|
| El compañero de un cambio | Las que están en `espera_companero` y van dirigidas a él |
| Oficial o suboficial | Las `primera_revision` que ahora mismo le tocan (ver «Quién revisa») |
| Inspector | Las `revision_final` de los agentes, y las `primera_revision` que se han quedado sin primer revisor |
| Intendente | Las `revision_final` de inspectores e intendentes, incluidas las suyas |

**Responde `200`** con una lista de `Solicitud`, primero la más antigua: es la que más lleva esperando.

## `GET /api/solicitudes/{id}`: detalle

**Responde `200`** con la `Solicitud`. La ven quien la pidió, el compañero, quien hizo o puede hacer la primera revisión, el inspector y el intendente. **Los demás reciben `404`**, no `403`: así no se enteran ni de que existe.

Esa misma lista decide el `404` en todas las rutas con `{id}` de este contrato.

## `GET /api/solicitudes`: buscar entre todas

`GET /api/solicitudes?tipo=vacaciones&estado=aprobada&usuarioId=26`. Los tres filtros son opcionales y se combinan.

**Responde `200`** con la lista, la más reciente primero. Sirve para localizar una ya resuelta, por ejemplo una baja que hay que cerrar.

`GET /api/solicitudes/revisadas` devuelve, igual, aquellas en las que quien pregunta es `primerRevisor` o `revisorFinal`.

## `POST /api/solicitudes/{id}/primera-revision`: primer visto bueno

**Envía** `{ "aprueba": true }` o `{ "aprueba": false, "motivo": "Falta el justificante" }`

| Si | Pasa a | Se guarda |
|---|---|---|
| Aprueba | `revision_final` | `primerRevisor`, `primeraRevisionEn` |
| Deniega | `rechazada` | Lo mismo y `motivoRechazo` |

Aquí **no** se vuelven a comprobar las reglas de turnos: se hace en la revisión final.

**Responde `200`** con la `Solicitud`.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400 | `DATOS_INVALIDOS` | Deniega sin `motivo` |
| 403 | `SIN_PERMISO` | Puede verla, pero no le toca a esa persona. Primero se mira si puede verla (`404`): aquí no hay un `403` previo por rango |
| 409 | `ESTADO_NO_VALIDO` | No está en `primera_revision` |
| 409 | `JORNADA_EMPEZADA` | Quiere aprobar y el primer turno ya ha empezado. Denegar sí se puede |

## `POST /api/solicitudes/{id}/revision-final`: decisión final

Mismo cuerpo. Al aprobar, el servidor **vuelve a comprobar todas las reglas del tipo**, porque desde que se pidió pueden haber cambiado, y aplica el efecto en la misma operación:

| Tipo | Efecto al aprobar |
|---|---|
| Vacaciones, día libre, licencia | Una fila en `ausencia` con las mismas fechas |
| Cambio de turno | Una fila en `sustitucion` por cada jornada que cambia de manos |

Al comprobarlas no cuentes la propia solicitud como «otra»: ni para `SOLAPE`, ni en el mínimo de 5.

**Responde `200`** con la `Solicitud`, `aprobada` o `rechazada`.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400, 403 | | Como en la primera revisión |
| 409 | `ESTADO_NO_VALIDO` | No está en `revision_final`. También si está en `primera_revision` y todavía hay quien haga la primera |
| 409 | `JORNADA_EMPEZADA` | Quiere aprobar y el primer turno ya ha empezado |
| 409 | Los de crear | Alguna regla ya no se cumple. La solicitud sigue en `revision_final`: se puede denegar o esperar |

> **Guardar el cambio de estado.** Hazlo con `UPDATE solicitud SET estado = … WHERE id = :id AND estado = :esperado` y comprueba que afecta a una fila. Si afecta a cero, otra persona se adelantó: `409 ESTADO_NO_VALIDO`. Así un doble clic no aprueba dos veces.

## `POST /api/solicitudes/{id}/companero`: aceptar o no el cambio

**Envía** `{ "acepta": true }`. Si no acepta, no tiene que explicar por qué.

| Si | Pasa a |
|---|---|
| Acepta | `primera_revision` o `revision_final`. Ver «En qué estado nace» |
| No acepta | `rechazada`, con `companeroAcepta: false` y `motivoRechazo: null` |

**Responde `200`** con la `Solicitud`.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 403 | `SIN_PERMISO` | Puede verla, pero no es el compañero |
| 409 | `ESTADO_NO_VALIDO` | Ya contestó, se canceló o se le pasó el plazo |

## `GET /api/tipos-permiso`: lista de permisos

**Responde `200`** con `[ { "id": 1, "nombre": "Fallecimiento de un familiar", "esDerecho": true } ]`. Los carga un guion; la aplicación no los edita.

## `PATCH /api/solicitudes/{id}/baja`: corregir o cerrar una baja

**Envía** uno o los dos campos: `{ "fechaInicio": "2027-02-02", "fechaFin": "2027-02-10" }`

Poner `fechaFin` es **cerrar** la baja: la persona vuelve al día siguiente. Cambia a la vez la solicitud y su `ausencia`. **Responde `200`** con la `Solicitud`.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400 | `DATOS_INVALIDOS` | `fechaFin` es anterior a ayer o al inicio; o cambia `fechaInicio` de una baja que ya ha empezado |
| 409 | `ESTADO_NO_VALIDO` | No es una baja médica `aprobada` |

## Adjuntos

`POST /api/solicitudes/{id}/adjuntos` sube **un** archivo como `multipart/form-data`, en el campo `archivo`. **Responde `201`** con `{ "id": 3, "nombre": "justificante.pdf", "tipoMime": "application/pdf" }`.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400 | `ARCHIVO_NO_VALIDO` | No es JPEG, PNG ni PDF, está vacío o pasa de 10 MB |
| 403 | `SIN_PERMISO` | Puede verla, pero no la pidió |
| 409 | `ESTADO_NO_VALIDO` | Está rechazada, cancelada o anulada |

`GET /api/adjuntos-solicitud/{id}` devuelve el archivo, con su `Content-Type` y su nombre. Un adjunto no se puede borrar.

**Quién lo descarga:** quien lo subió, el oficial o suboficial que hizo o tiene que hacer la primera revisión, el inspector y el intendente. Los demás, `404`. En particular, **el compañero de un cambio nunca los ve**: pueden ser datos de salud. Las bajas y los permisos de derecho no tienen primera revisión, así que de esos el oficial no ve nada.

> Spring rechaza por defecto los archivos de más de 1 MB. El límite de 10 MB va en `application.yaml`, y la excepción de tamaño hay que convertirla en `ARCHIVO_NO_VALIDO`. Comprueba el tipo por los primeros bytes, no por la extensión.

## `POST /api/solicitudes/{id}/anular`: deshacer una aprobada

No envía nada. Borra su efecto (la `ausencia` o las `sustitucion`), pasa a `anulada` y guarda quién y cuándo. La solicitud no se borra. **Responde `200`** con la `Solicitud`.

| Qué se anula | Quién puede |
|---|---|
| Vacaciones, día libre, licencia o cambio | Quien dio la revisión final. Si ya no está o ha cambiado de puesto, cualquiera que hoy pudiera darla |
| Permiso que es un derecho | Solo quien lo pidió |
| Baja médica | Cualquier inspector |

| Estado | `codigo` | Cuándo |
|---|---|---|
| 403 | `SIN_PERMISO` | Puede verla, pero no le toca anularla. Si es un permiso de derecho, sale `NO_ANULABLE` |
| 409 | `ESTADO_NO_VALIDO` | No está `aprobada` |
| 409 | `NO_ANULABLE` | Es un permiso de derecho y lo intenta un inspector o el intendente |
| 409 | `JORNADA_EMPEZADA` | El primer turno de esos días ya ha empezado; si no trabaja ninguno, cuenta el comienzo de `fechaInicio`. No se aplica a la baja médica |
| 409 | `SIN_DESCANSO` | Al recuperar su turno, alguien se quedaría sin descanso |

Anular no es lo mismo que cerrar una baja: se **cierra** cuando la persona vuelve y se **anula** cuando se registró por error.

---

## Reglas

### Quién revisa

**En qué estado nace** lo que necesita revisión. Depende solo de quién pide:

| Pide | Nace en |
|---|---|
| Agente, incluido el suboficial | `primera_revision` |
| Oficial, inspector o intendente | `revision_final` |

En un grupo siempre debe haber oficial o suboficial disponible, así que al crearla no se comprueba.

**Primera revisión.** Se busca el **grupo activo** de quien pide en `fechaInicio` (cuenta los traslados) y, en ese grupo:

1. El **oficial**, aunque ese día libre.
2. Si no está disponible, el **suboficial**.
3. Si no puede ninguno (por ejemplo, el suboficial pide unos días de marzo y el oficial está ausente hoy), no hay primera revisión: resuelve solo el inspector, con `revision-final`, y `primerRevisor` queda `null`.

«No disponible» significa que el grupo no tiene, que hoy está ausente (vacaciones, día libre, permiso o baja) o que participa en la solicitud. Librar **no** es estar ausente.

El primer revisor no se guarda hasta que actúa: se calcula en el momento. Si el oficial se va de vacaciones con una solicitud pendiente, pasa a tocarle al suboficial sin hacer nada. Si no queda ninguno, el inspector puede usar `revision-final` aunque siga en `primera_revision`.

**Revisión final.** La hace cualquier inspector si quien pide es agente, y el intendente si es inspector o intendente. El intendente resuelve también las suyas. Nadie más revisa algo en lo que participa.

| Ejemplo | Primera | Final |
|---|---|---|
| Pide un agente | Oficial | Inspector |
| Pide un agente y el oficial está de vacaciones | Suboficial | Inspector |
| Pide el suboficial | Oficial | Inspector |
| Pide el oficial | No hay | Inspector |
| Pide un inspector | No hay | Intendente |
| Cambio de turno entre un agente y su oficial | Suboficial | Inspector |

### Contar días de vacaciones

- Se cuentan las **fechas en que trabajaría** de verdad, no los días naturales. Los libres no gastan.
- Son las fechas con alguna jornada **que hace esa persona** (como titular sin sustituto, o como sustituto), aunque esté ausente: si no, unas vacaciones aprobadas dejarían de gastar días. `SIN_JORNADA` mira lo mismo.
- Los días de un año se pueden usar **del 1 de enero al 31 de enero del año siguiente**. Los que sobren entonces se pierden.
- De febrero a diciembre se gastan los del propio año. **En enero se gastan primero los que sobraron del año anterior** y, cuando se acaban, los del año nuevo.
- Se reparte solo: quien pide no elige el año.
- `SIN_DIAS_DISPONIBLES` si, al sumar los días que se piden, algún año desde el de `fechaInicio` se pasa de su `total`.

| Ejemplo, trabajando todos los días | De 2026 | De 2027 |
|---|---|---|
| Le quedan 3 de 2026 y pide 5 en enero de 2027 | 3 | 2 |
| Le quedan 10 de 2026 y pide 5 en enero de 2027 | 5 | 0 |
| Le quedan 2 de 2026 y pide del 28 de enero al 3 de febrero de 2027 | 2 | 5 |
| Le quedan 10 de 2026 y pide 5 en febrero de 2027 | 0 | 5 |

En código, se recorren **en orden** todas las fechas de sus vacaciones vivas, no solo las del año que se pregunta, y se van apuntando:

```
para cada fecha, de la más antigua a la más reciente:
    anterior = año de la fecha - 1
    si es enero y gastados[anterior] < total[anterior]:  gastados[anterior] += 1
    si no:                                              gastados[año de la fecha] += 1
```

El reparto no se guarda: se calcula cada vez. Si alguien cancela unas vacaciones de diciembre, los días de enero vuelven a salir del año anterior sin hacer nada.

### El mínimo de 5

Se aplica a vacaciones, días libres y licencias en los grupos de calle (`esAdministracion: false`), no a los mandos.

Para **cada jornada** de quien pide dentro del rango, con su grupo, turno y fecha:

> **disponibles = efectivos − pendientes de otros**
>
> Se concede si `disponibles ≥ 6`: al irse uno quedan 5.

- **Efectivos:** quienes trabajan ese turno, contando coberturas, traslados y sustitutos y descontando a los ausentes.
- **Pendientes de otros:** de esos efectivos, los que tienen vacaciones, día libre o licencia en `primera_revision` o `revision_final` para esa fecha. Los cambios de turno no restan: se va uno y viene otro.

Ejemplo, con 6 efectivos por la mañana:

| Paso | Cuenta | Resultado |
|---|---|---|
| Ana pide el día | 6 − 0 = 6 | Se admite, pendiente |
| Berto pide el mismo | 6 − 1 = 5 | `409 TURNO_BAJO_MINIMO` |
| Aprueban a Ana | 6 − 0 = 6 (la suya no cuenta) | Aprobada; quedan 5 |
| Si Ana la hubiera cancelado | 6 − 0 = 6 | Berto ya podría pedirlo |

La consulta de efectivos está escrita y probada, con sus casos, en `backend/src/test/java/com/trestristestriggers/gestionpla/horarios/ConsultasReferenciaTest.java`.

### Oficial y suboficial no faltan a la vez
En cada jornada tiene que estar el oficial o el suboficial del grupo. Si uno de los dos pide faltar a una jornada en la que el **otro** no está, `MANDOS_COINCIDEN`.

| Pide | ¿Se comprueba? |
|---|---|
| Vacaciones, día libre, licencia o cambio de turno | Sí |
| Permiso que es un derecho o baja médica | **No.** Se admiten siempre por ley, aunque el grupo se quede sin ninguno de los dos |

- El otro «no está» si tiene una `ausencia` ese día, del tipo que sea, o si ha cedido esa jornada en un cambio de turno. Una baja sin fecha de vuelta (`fechaFin` `null`) cuenta para todas las jornadas desde que empieza.
- Las solicitudes pendientes del otro no cuentan: se vuelve a mirar al aprobar.
- En un cambio de turno se miran las jornadas que cede cada uno de los dos participantes que sea oficial o suboficial.
- Qué hacer cuando faltan los dos por un derecho o una baja queda fuera de la primera versión.

### Cambio de turno

Cada uno hace el turno del otro en cada día del rango. Si uno libraba, libra el que trabajaba. Devolver el favor es otra solicitud.

**Elegir compañero:** la pantalla lista los miembros de un grupo con `GET /api/grupos/{id}` ([`grupos.md`](grupos.md)) y sus turnos con el calendario.

| Código | Se comprueba |
|---|---|
| `400 DATOS_INVALIDOS` | El compañero es uno mismo, no existe o no está activo; falta la justificación |
| `SOLAPE` | Cualquiera de los **dos** tiene una solicitud viva o una ausencia esos días |
| `DISTINTO_RANGO` | No tienen el mismo rango. Oficial y suboficial son funciones, no rangos: un agente sí puede cambiar con su oficial |
| `CAMBIO_NO_POSIBLE` | Ningún día cambia nada (los dos libran, o hacen el mismo turno en el mismo grupo), o alguno tiene turno doble uno de esos días |
| `SIN_DESCANSO` | Alguno descansaría menos de 8 horas entre dos turnos, o haría uno de más de 12,5 horas |

El descanso se calcula con momentos reales, también con el turno anterior y el siguiente al rango. De la tarde (acaba a las 22:10) a la mañana siguiente (05:50) hay 7 h 40: **no se puede**.

**Plazo del compañero:** 7 días desde `creadaEn` y, en todo caso, hasta que empiece el primer turno afectado. Pasado el plazo, la solicitud queda `rechazada` con `companeroAcepta: false`, y `companeroRespondioEn` es el momento en que caducó. Ninguna ruta debe devolverla ya como `espera_companero`. Lo más sencillo es cerrar las caducadas con un `UPDATE` antes de leer o cambiar solicitudes.

## En la pantalla

| Situación | Qué hace la aplicación |
|---|---|
| `espera_companero` | «Pendiente del compañero» |
| `primera_revision` | «Pendiente del oficial o suboficial» |
| `revision_final` | «Pendiente del inspector», o «del intendente» si la pide un mando |
| Botones de revisar | El oficial y el suboficial llaman a `primera-revision`; los mandos, siempre a `revision-final` |
| `409 TURNO_BAJO_MINIMO` | Dice que ese turno se queda corto y deja cambiar las fechas |
| `409 SIN_JORNADA` | «Esos días ya libras» |
| `409 CUADRANTE_NO_GENERADO` | «Aún no hay cuadrante para esas fechas» |
| `409 ESTADO_NO_VALIDO` | Alguien se adelantó: recarga la solicitud |
| Denegar | No activa el botón hasta que haya motivo |
| Cambio rechazado con `companeroAcepta: false` | «El compañero no aceptó o no respondió a tiempo»: el servidor no distingue los dos casos |
| Adjuntar | Primero crea la solicitud y luego sube el archivo a su `id`. Si la subida falla, la solicitud existe: deja reintentar |

## Cómo comprobarlo

Con los datos ficticios sin tocar. Los casos de una misma tabla van seguidos.

**Vacaciones (#31) y mínimo (#34)**

| Caso | Debe salir |
|---|---|
| 10003 pide su saldo de 2027 | `total` 26, `gastados` 7, `disponibles` 19 |
| 10017 pide su saldo de 2026 | `total` 22, `pendientes` 7, `disponibles` 15: son días de enero de 2027 y le sobraban de 2026 |
| 10017 pide su saldo de 2027 | `pendientes` 0, `disponibles` 22 |
| Se añade a `dias_vacaciones` la fila de 10017, 2026, 3 días, y repite los dos | 2026: `pendientes` 3, `disponibles` 0. 2027: `pendientes` 4, `disponibles` 18. Después, borrar la fila |
| 10003 pide vacaciones el 5 de febrero de 2027 | `409 SOLAPE` |
| 10004 pide el 26 de enero | `409 SIN_JORNADA`: su grupo libra |
| 10032 pide vacaciones el 20 de febrero | `201`, `primera_revision` |
| 10034 pide el mismo día | `409 TURNO_BAJO_MINIMO`: 6 efectivos menos 1 pendiente |
| 10032 lo cancela y 10034 repite | `201` |
| 10002 (suboficial) pide el 3 de febrero | `409 MANDOS_COINCIDEN`: el oficial está de vacaciones |

**Revisión (#32)**

| Caso | Debe salir |
|---|---|
| 90003 (inspector) usa `revision-final` en la de 10010, que está en `primera_revision` | `409 ESTADO_NO_VALIDO` |
| 10008, su oficial, la aprueba con `primera-revision` | `revision_final` |
| 90003 la deniega sin motivo, y después con motivo | `400`, y después `rechazada` |
| 10003 pide el detalle de esa solicitud | `404 NO_ENCONTRADO` |
| 10003 usa `primera-revision` en una que sí puede ver | `403 SIN_PERMISO` |

**Permisos y bajas (#35)**

| Caso | Debe salir |
|---|---|
| 10034 pide hoy un permiso por fallecimiento | `201`, ya `aprobada`, aunque libre |
| 10031 comunica otra baja | `409 BAJA_YA_ABIERTA` |
| 90003 pone fecha de vuelta a la baja de 10031 | `200`, y vuelve a contar desde el día siguiente |
| 10029 (su oficial) pide el justificante de esa baja | `404` |

**Cambio de turno (#36) y anular (#43)**

| Caso | Debe salir |
|---|---|
| 10004 propone a 90003 un cambio el 2 de febrero de 2027 | `409 DISTINTO_RANGO` |
| 10005 propone a 10004 un cambio el 2 de febrero de 2027 | `409 CAMBIO_NO_POSIBLE`: los dos hacen la mañana en el Grupo 1 |
| 90003 anula las vacaciones de febrero de 10003 | `anulada`, y el saldo vuelve a 26 |
| 90004 (otro inspector) intenta anular las de 10001 | `403 SIN_PERMISO`: las aprobó 90003 |
| 90003 intenta anular un permiso por fallecimiento | `409 NO_ANULABLE` |
