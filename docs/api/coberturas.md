# Contrato API: voluntarios y coberturas

**Estado:** borrador para acordar. Tablas: `voluntario`, `rechazo_voluntario`, `jornada`.

| Método y ruta | Quién | Notas |
|---|---|---|
| `PUT /api/yo/voluntario` | agente | Apuntarse. `204`. `409 EXPULSADO_ESTE_ANIO` hasta el año siguiente |
| `GET /api/yo/voluntario` | agente | `{ "apuntado": true, "rechazosEsteAnio": 1 }` |
| `GET /api/voluntarios` | inspector | Lista de voluntarios con `rechazosEsteAnio` |
| `DELETE /api/yo/voluntario` | agente | `409 TIENE_COBERTURAS` si ya tiene jornadas asignadas |
| `GET /api/coberturas/elegibles?fecha=&turnoId=` | inspector | Voluntarios que no trabajan ese turno y cumplen el descanso, en orden rotativo, con `rechazosEsteAnio` |
| `POST /api/coberturas` `{usuarioId, fecha, turnoId, grupoId}` | inspector | Crea la jornada. `409 NO_ELEGIBLE` |
| `DELETE /api/coberturas/{jornadaId}` | inspector | Solo futuras |
| `POST /api/voluntarios/{usuarioId}/rechazos` `{fecha}` | inspector | No responder cuenta. Al tercero del año sale de la lista |

El voluntario no responde dentro de la aplicación.

`elegibles` devuelve `[ { "usuario": { "…": "UsuarioResumen" }, "rechazosEsteAnio": 0 } ]`.
