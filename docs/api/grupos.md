# Contrato API: grupos y traslados

**Estado:** borrador para acordar. Tablas: `grupo`, `usuario`, `traslado`, `jornada`.

| Método y ruta | Quién | Cuerpo / respuesta |
|---|---|---|
| `GET /api/grupos` | cualquiera salvo jefatura para el detalle | `[ { "id", "nombre", "esAdministracion", "activo", "miembros": 8 } ]` |
| `GET /api/grupos/{id}` | igual | Grupo con `usuarios` (`UsuarioResumen`) |
| `POST /api/grupos` `{nombre}` | intendente | `201`. Siempre es un grupo operativo. `409 NOMBRE_DUPLICADO` |
| `PATCH /api/grupos/{id}` `{nombre, activo}` | intendente | No se borran. `409 GRUPO_CON_MIEMBROS` al desactivar |
| `PUT /api/usuarios/{id}/grupo` `{grupoId}` | intendente | Regenera las jornadas futuras. `409 TIENE_PENDIENTES`, `409 TIENE_FUNCION`, `409 GRUPO_INCOMPATIBLE` |

## Traslado temporal (inspector o intendente)
| Método y ruta | Cuerpo |
|---|---|
| `POST /api/traslados` | `{ "usuarioId", "grupoId", "fechaInicio", "fechaFin" }` |
| `PATCH /api/traslados/{id}` | `{ "fechaFin" }` (acortar) |
| `DELETE /api/traslados/{id}` | Solo si no ha empezado; si ya empezó, se acorta |
| `GET /api/traslados?usuarioId=&desde=` | `[ { "id": 4, "usuario": { }, "grupo": { }, "fechaInicio": "2027-02-01", "fechaFin": "2027-02-07" } ]` |

`409 SOLAPE`, `409 TIENE_EVENTOS` (cambios, ausencias o solicitudes en esas fechas), `409 SIN_DESCANSO`, `409 NO_PERMITIDO` (a un grupo de Administración, o de un oficial o suboficial).

Desactivar un grupo de administración: `409 NO_PERMITIDO`.
