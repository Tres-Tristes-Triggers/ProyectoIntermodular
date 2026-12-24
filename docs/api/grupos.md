# Contrato de API: grupos y traslados

| | |
|---|---|
| **Issues** | #38 Grupos y asignación de agentes · #39 Traslado temporal |
| **Depende de** | #37 Agentes. La #39, además, de #38 |
| **Tablas** | `grupo`, `usuario`, `traslado`, `jornada` |
| **Lee antes** | [`convenciones.md`](convenciones.md). Si pides ayuda a una IA, pásale los dos y la issue |

Hay dos maneras de mover a alguien y no son lo mismo:

- **Cambiar de grupo** (#38): para siempre. Cambia `usuario.grupo_id`.
- **Trasladar** (#39): unos días, y después vuelve solo. Su grupo no cambia; se guarda una fila en `traslado` con las dos fechas.

## Resumen de rutas

| Ruta | Para qué | Quién | Issue |
|---|---|---|---|
| `GET /api/grupos` | Listar grupos | Cualquiera, también jefatura | #38 |
| `GET /api/grupos/{id}` | Ver un grupo y sus miembros | Cualquiera salvo jefatura | #38 |
| `POST /api/grupos` | Crear | Intendente | #38 |
| `PATCH /api/grupos/{id}` | Cambiar nombre, activar o desactivar | Intendente | #38 |
| `PUT /api/usuarios/{id}/grupo` | Cambiar a alguien de grupo | Intendente | #38 |
| `POST /api/traslados` | Trasladar unos días | Inspector, intendente | #39 |
| `GET /api/traslados` | Ver traslados | Inspector, intendente | #39 |
| `PATCH /api/traslados/{id}` | Acortarlo | Inspector, intendente | #39 |
| `DELETE /api/traslados/{id}` | Deshacerlo antes de que empiece | Inspector, intendente | #39 |

> **Las dos lecturas de grupos** las necesitan antes otras issues (#33, #36, #37). Las hace la primera que llegue, según este contrato, y la #38 las reutiliza.

## `GET /api/grupos`: listar

**Responde `200`**, por orden de nombre:

```json
[ { "id": 5, "nombre": "Grupo 1", "esAdministracion": false, "activo": true, "miembros": 7 } ]
```

`miembros` cuenta las personas activas que tienen ese grupo como suyo, sin traslados. `esAdministracion` distingue los grupos de mandos y jefatura de los de calle.

## `GET /api/grupos/{id}`: ver uno

**Responde `200`** con lo mismo y `usuarios`: una lista de `UsuarioResumen` con los miembros activos, primero el oficial y el suboficial. La usa también el cambio de turno, para elegir compañero.

## `POST /api/grupos`: crear

**Envía** `{ "nombre": "Grupo 7" }` y **responde `201`** con el grupo. Siempre es de calle: los de administración se crean al instalar.

Un grupo nuevo no tiene turnos hasta que se le pone un patrón ([`turnos-cuadrante.md`](turnos-cuadrante.md)). `409 NOMBRE_DUPLICADO` si ya existe, aunque esté inactivo.

## `PATCH /api/grupos/{id}`: cambiar o desactivar

**Envía** `nombre`, `activo` o los dos. Los grupos no se borran, se desactivan. **Responde `200`** con el grupo.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 409 | `NOMBRE_DUPLICADO` | Otro grupo ya se llama así |
| 409 | `NO_PERMITIDO` | Quiere desactivar un grupo de administración |
| 409 | `GRUPO_CON_MIEMBROS` | Quiere desactivar uno con personas activas o trasladadas a él desde hoy |

## `PUT /api/usuarios/{id}/grupo`: cambiar a alguien de grupo

**Envía** `{ "grupoId": 6 }`, o `null` para dejar a un agente sin grupo.

**Qué hace el servidor:** cambia el grupo, borra sus jornadas desde mañana y crea las del grupo nuevo hasta su `generadoHasta`. Las pasadas y la de hoy no se tocan.

**Responde `200`** con la ficha ([`usuarios.md`](usuarios.md)).

| Estado | `codigo` | Cuándo |
|---|---|---|
| 409 | `GRUPO_INCOMPATIBLE` | Ese grupo no es para su rango, o está inactivo |
| 409 | `TIENE_FUNCION` | Es oficial o suboficial |
| 409 | `TIENE_PENDIENTES` | Tiene solicitudes vivas (también como compañero), coberturas o traslados que aún no han terminado |

Es el mismo cambio que hace `PATCH /api/usuarios/{id}` con `grupoId`: usa el mismo método del servicio para las dos rutas.

## `POST /api/traslados`: trasladar unos días

**Envía**

```json
{ "usuarioId": 12, "grupoId": 7, "fechaInicio": "2027-02-15", "fechaFin": "2027-02-21" }
```

**Qué hace el servidor**, en una sola operación:

1. Guarda la fila de `traslado`, con quién lo hace.
2. Borra las jornadas de su grupo en esas fechas.
3. Crea las del grupo de destino, según su patrón, con `traslado_id`.

No hay que programar la vuelta: al acabar el rango, sus jornadas de siempre siguen ahí.

**Responde `201`** con el `Traslado`:

```json
{
  "id": 4,
  "usuario": { "id": 12, "nip": "10003", "nombre": "Pablo", "apellidos": "Ejemplo Ficticio", "rango": "agente", "funcion": null },
  "grupo": { "id": 7, "nombre": "Grupo 3" },
  "fechaInicio": "2027-02-15", "fechaFin": "2027-02-21"
}
```

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400 | `DATOS_INVALIDOS` | `fechaInicio` no es posterior a hoy |
| 409 | `NO_PERMITIDO` | No es un agente activo, es oficial o suboficial, o el destino es su propio grupo, uno de administración o uno inactivo |
| 409 | `CUADRANTE_NO_GENERADO` | `fechaFin` pasa de lo generado en alguno de los dos grupos |
| 409 | `SOLAPE` | Ya tiene otro traslado en esas fechas |
| 409 | `TIENE_EVENTOS` | En esas fechas tiene cambios, ausencias, coberturas o solicitudes vivas |
| 409 | `SIN_DESCANSO` | Al ir o al volver descansaría menos de 8 horas |

Si el grupo que deja se queda con 5 o menos, no se impide: sale en los avisos.

## `GET /api/traslados`: ver traslados

`GET /api/traslados?usuarioId=12&desde=2027-02-01`. Los dos filtros son opcionales; `desde` deja los que terminan ese día o después. **Responde `200`** con una lista de `Traslado`, por `fechaInicio`.

## `PATCH /api/traslados/{id}`: acortarlo

**Envía** `{ "fechaFin": "2027-02-17" }`. Borra las jornadas del traslado de los días que sobran y vuelve a crear las de su grupo. **Responde `200`** con el `Traslado`.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400 | `DATOS_INVALIDOS` | La fecha no es anterior a la actual, o es anterior a hoy o al inicio |
| 409 | `TIENE_EVENTOS` | En los días que devuelve tiene cambios, coberturas o solicitudes vivas. No cuentan las bajas médicas ni los permisos de derecho |
| 409 | `SIN_DESCANSO` | Al volver antes descansaría menos de 8 horas |

Para alargarlo se crea otro a continuación.

## `DELETE /api/traslados/{id}`: deshacerlo

Solo si no ha empezado. Devuelve todas las jornadas a su grupo. **Responde `204`.** `409 ESTADO_NO_VALIDO` si ya empezó: entonces se acorta. `TIENE_EVENTOS` y `SIN_DESCANSO`, como al acortar.

## Reglas

### Grupo activo
El grupo con el que trabaja una persona **un día concreto**: el del traslado que cubra esa fecha o, si no hay, el suyo. Se calcula, no se guarda. De él dependen las publicaciones que ve, quién le hace la primera revisión y dónde cuenta para el mínimo de 5. Usa `grupoActivo(usuario, fecha)`, que viene de la #29.

### Orden al guardar
Al sustituir jornadas, borra las antiguas y haz `flush()` antes de insertar las nuevas: Hibernate inserta primero y chocaría con el índice que impide repetir persona, fecha y turno.

## En la pantalla

| Situación | Qué hace la aplicación |
|---|---|
| No tiene permiso | Muestra los grupos sin botones de edición |
| Va a cambiar a alguien de grupo | Avisa de que cambian sus turnos desde mañana. Si es por unos días, ofrece el traslado |
| `409 TIENE_EVENTOS` o `TIENE_PENDIENTES` | Explica que antes hay que resolver sus solicitudes o cambios |

## Cómo comprobarlo

| Caso | Debe salir |
|---|---|
| 90001 (jefatura) lista los grupos y pide el detalle de uno | `200`, y después `403` |
| 90003 (inspector) crea un grupo | `403 SIN_PERMISO` |
| 90002 desactiva el Grupo 1 | `409 GRUPO_CON_MIEMBROS` |
| 90002 cambia de grupo a 10001 | `409 TIENE_FUNCION` |
| 90002 cambia de grupo a 10017 | `409 TIENE_PENDIENTES` |
| 90003 traslada a 10011 (grupo 2) al Grupo 3 del 15 al 21 de febrero de 2027 | `201`. En su calendario, siete mañanas con `origen: traslado` |
| Acortarlo al 17 | Quedan tres mañanas; del 18 al 21 vuelve a librar |
| 90003 traslada a 10008, el oficial del grupo 2 | `409 NO_PERMITIDO` |
