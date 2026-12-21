# Contrato API: solicitudes

**Estado:** borrador para acordar. Tablas: `solicitud`, `tipo_permiso`, `dias_vacaciones`, `adjunto_solicitud`, `ausencia`, `sustitucion`.

## Objeto `Solicitud`
```json
{ "id": 7, "tipo": "vacaciones", "estado": "primera_revision",
  "solicitante": { "…": "UsuarioResumen" }, "companero": null, "tipoPermiso": null,
  "fechaInicio": "2027-02-01", "fechaFin": "2027-02-05",
  "justificacion": null, "companeroAcepta": null,
  "creadaEn": "2027-01-04T09:00:00+01:00",
  "primerRevisor": null, "revisorFinal": null, "motivoRechazo": null,
  "companeroRespondioEn": null, "cerradaPor": null, "cerradaEn": null,
  "adjuntos": [ { "id": 3, "nombre": "justificante.pdf", "tipoMime": "application/pdf" } ] }
```
`estado`: `espera_companero`, `primera_revision`, `revision_final`, `aprobada`, `rechazada`, `cancelada`, `anulada`.

## Consultar
| Método y ruta | Devuelve |
|---|---|
| `GET /api/solicitudes/mias?estado=` | Las propias y los cambios donde soy compañero |
| `GET /api/solicitudes/pendientes` | Las que me toca responder o revisar |
| `GET /api/solicitudes/{id}` | Detalle. Solicitante, compañero, revisores, inspector e intendente |
| `GET /api/solicitudes?tipo=&estado=&usuarioId=` | Todas, también las resueltas. Inspector e intendente |
| `GET /api/solicitudes/revisadas` | Las que yo revisé |
| `GET /api/usuarios/{id}/vacaciones/{anio}` | Saldo de otra persona. Inspector e intendente |
| `GET /api/vacaciones/{anio}` | `{ "anio": 2027, "total": 22, "gastados": 5, "pendientes": 0, "disponibles": 17 }` (`gastados` son los aprobados) |
| `GET /api/tipos-permiso` | `[ { "id": 1, "nombre": "…", "esDerecho": true } ]` |
| `PUT /api/usuarios/{id}/vacaciones/{anio}` `{dias}` | Solo mando |

## Crear: `POST /api/solicitudes`
```json
{ "tipo": "vacaciones", "fechaInicio": "2027-02-01", "fechaFin": "2027-02-05" }
```
| `tipo` | Campos extra | Cómo nace |
|---|---|---|
| `vacaciones`, `dia_libre` | ninguno | en revisión |
| `cambio_turno` | `companeroId`, `justificacion` | `espera_companero` |
| `permiso` con `esDerecho` | `tipoPermisoId` | `aprobada`, con aviso |
| `permiso` sin `esDerecho` (licencia) | `tipoPermisoId` | en revisión |
| `baja_medica` | `fechaFin` opcional; sin motivo ni diagnóstico | `aprobada`, con aviso |

`201` con la `Solicitud`.

| `409` | Cuándo | Afecta a |
|---|---|---|
| `TURNO_BAJO_MINIMO` | Algún turno quedaría con menos de 5. Las pendientes cuentan | vacaciones, día libre, licencia |
| `MANDOS_COINCIDEN` | Oficial y suboficial del grupo faltarían a la vez | vacaciones, día libre |
| `SIN_DIAS_DISPONIBLES` | Supera los días del año (22 si no se ha cambiado) | vacaciones |
| `CUADRANTE_NO_GENERADO` | No hay jornadas en esas fechas | vacaciones, día libre, cambio |
| `SOLAPE` | Ya hay otra solicitud viva esos días | todas **menos** baja médica y permiso de derecho |
| `BAJA_YA_ABIERTA` | Ya tiene una baja sin fecha de vuelta | baja médica |
| `DISTINTO_RANGO` | El compañero tiene otro rango | cambio |
| `SIN_DESCANSO` | Menos de 8 h de descanso o más de 12,5 h seguidas | cambio |

**Estado inicial** de lo que se revisa: `revision_final` si quien pide es oficial, inspector o intendente, o no hay jefe de turno; si no, `primera_revision`.

**Saldo:** se cuentan **fechas** con jornada dentro del rango (un turno doble es un día). `disponibles = total - gastados - pendientes`. Enero cuenta para el año anterior.

**Mínimo de 5:** solo en grupos operativos (no en los de administración). Cuentan agentes, suboficiales y oficiales con jornada efectiva ese turno: con coberturas, traslados y sustituciones, y restando ausencias y solicitudes pendientes.

## Responder y revisar
| Método y ruta | Cuerpo | Quién |
|---|---|---|
| `POST /api/solicitudes/{id}/companero` | `{ "acepta": true }` | El compañero |
| `POST /api/solicitudes/{id}/primera-revision` | `{ "aprueba": false, "motivo": "…" }` | Jefe de turno del grupo activo el primer día pedido; si no hay, inspector |
| `POST /api/solicitudes/{id}/revision-final` | `{ "aprueba": true }` | Inspector. Las de un inspector o intendente, el intendente |
| `POST /api/solicitudes/{id}/cancelar` | vacío | El solicitante, mientras está pendiente |
| `POST /api/solicitudes/{id}/anular` | vacío | Quien dio la revisión final (si ya no está, cualquier inspector). Un permiso de derecho, solo su solicitante |

- Si solo hay un superior, se salta la primera revisión.
- El intendente aprueba sus propias solicitudes. Nadie más revisa algo en lo que participa.
- `motivo` es obligatorio al rechazar. Un rechazo en la primera revisión cierra la solicitud.
- Al aprobar se vuelve a comprobar el mínimo, el descanso y los solapes.
- Aprobar o anular solo si la primera jornada no ha empezado.
- El compañero tiene **7 días** desde `creadaEn` para responder, y nunca más allá del inicio del primer turno afectado. Si no responde, pasa a `rechazada` con `companeroAcepta: false` (`companeroRespondioEn` = momento en que caduca) y sin motivo.
- Un permiso que es derecho solo lo puede anular **quien lo pidió**, antes de que empiece la primera jornada (para corregir un error). Nadie más: `409 NO_ANULABLE`. No se borra: queda `anulada` con quién y cuándo, y se avisa a quien recibió el aviso del alta.
- `409 ESTADO_NO_VALIDO` si la acción no toca en el estado actual.
- Una solicitud pendiente cuyo primer turno ya empezó no se puede aprobar: se rechaza o la cancela su solicitante.
- Una baja médica solo la puede anular un inspector.
- Aprobar un cambio crea las sustituciones; aprobar una ausencia crea la ausencia. Anular las deshace.

## Baja médica
`PATCH /api/solicitudes/{id}/baja` `{ "fechaFin": "2027-02-10" }`: la corrige o cierra un inspector. Solo una baja abierta por persona.

## Adjuntos
| Método y ruta | Quién | Respuesta |
|---|---|---|
| `POST /api/solicitudes/{id}/adjuntos` (multipart) | Solo el solicitante | `201` `{ "id", "nombre", "tipoMime" }`. `400 ARCHIVO_NO_VALIDO` si no es JPEG, PNG o PDF o pasa de 10 MB |
| `GET /api/adjuntos-solicitud/{id}` | Solicitante, quien hace la primera revisión, inspector e intendente | El archivo; a los demás, `404` |

Pueden ser datos de salud: **el compañero del cambio nunca los ve**. El oficial o suboficial, solo si le toca o le tocó la primera revisión; como las bajas y los permisos de derecho no la tienen, de esos no ve nada. A quien no puede descargarlos, `adjuntos` le llega vacío.
