# Contrato API: usuarios, perfil y administrador

**Estado:** borrador para acordar. Tablas: `usuario`, `administrador`, `sesion`.

## Perfil propio
| Método y ruta | Cuerpo / respuesta |
|---|---|
| `GET /api/usuarios/{id}` | `UsuarioResumen` + `grupo`, `tieneFoto`. Para mandos, además `correo`, `activo`, `avisarSinPreaviso` |
| `GET /api/usuarios/{id}/foto` | La imagen |
| `PUT /api/yo/foto` | multipart; el servidor la convierte a un único formato |

## Gestión de la plantilla (solo intendente)
### `GET /api/usuarios?grupoId=&activo=true&q=`
Lista de `UsuarioResumen` con `grupo`.

### `POST /api/usuarios`
```json
{ "nip": "00000", "nombre": "Nombre", "apellidos": "Ficticio", "rango": "agente", "grupoId": 5, "correo": null }
```
`201` `{ "usuario": { }, "contrasenaProvisional": "solo-se-muestra-una-vez" }`. Queda con `debeCambiarContrasena: true`. `409 NIP_DUPLICADO`.

### Cambios
| Método y ruta | Cuerpo | Notas |
|---|---|---|
| `PATCH /api/usuarios/{id}` | `nip`, `nombre`, `apellidos`, `rango`, `grupoId`, `correo`, `avisarSinPreaviso` | `rango` y `grupoId` viajan juntos (un solo cambio). `409 TIENE_PENDIENTES` al cambiar de rango con efectos futuros |
| `POST /api/usuarios/{id}/baja` | vacío | No se borra. Quita turnos futuros, cierra bajas abiertas y sesiones. `200` `{ "conflictos": [] }` |
| `POST /api/usuarios/{id}/readmitir` | `grupoId` | Nueva contraseña provisional |
| `PUT /api/usuarios/{id}/funcion` | `{ "funcion": "oficial" }` o `null` | Solo inspector. `409 FUNCION_OCUPADA`, `409 MANDOS_COINCIDEN`; `409 NO_PERMITIDO` si no es un agente activo con grupo |

- `rango: "intendente"` **no** se puede poner ni quitar aquí (ni en el alta ni al readmitir): `403`. Es cosa del administrador.
- `409 GRUPO_INCOMPATIBLE`: un `agente` va en un grupo operativo o sin grupo; el resto de rangos, siempre en uno de administración.
- Alta, readmisión y cambio de grupo generan las jornadas desde mañana hasta `generadoHasta` del grupo.
- El inspector puede cambiar `avisarSinPreaviso` y los días de vacaciones (`GET`/`PUT /api/usuarios/{id}/vacaciones/{anio}`), además del intendente.
- La baja devuelve `{ "conflictos": [ { "tipo": "cambio_turno", "solicitudId": 7, "fecha": "2027-02-03" } ] }`: cambios aprobados que afectan a un compañero. Además quita la función, cancela sus solicitudes pendientes y borra sus sustituciones futuras antes que las jornadas.

El grupo también se puede cambiar desde `grupos.md`.

## Administrador (cuenta aparte, sin turnos)
| Método y ruta | Cuerpo | Respuesta |
|---|---|---|
| `POST /api/admin/login` | `{ "nombreUsuario": "admin", "contrasena": "…" }` | `200` `{ "token", "caducaEn" }` |
| `POST /api/admin/usuarios/{id}/restablecer-contrasena` | vacío | `200` `{ "contrasenaProvisional" }` |
| `PUT /api/admin/usuarios/{id}/intendente` | `{ "activo": true }`; al quitarlo, además `"nuevoRango"` y `"grupoId"` | `200`. Al darlo también lleva `grupoId`. `409 TIENE_PENDIENTES` |
| `GET /api/admin/usuarios?q=` | | Lista de `UsuarioResumen` |
| `GET /api/admin/grupos` | | Grupos de administración |
| `POST /api/admin/intendentes` | `nip`, `nombre`, `apellidos`, `grupoId` (intendente sin ficha) | `201` con `contrasenaProvisional`. `409 NIP_DUPLICADO` |
| `POST /api/admin/logout` | vacío | `204` |

El administrador no puede usar ningún otro endpoint.

## Detalles del administrador
- Restablecer la contraseña pone `debeCambiarContrasena: true` y cierra las sesiones de esa persona.
- Login erróneo: `401 CREDENCIALES_INVALIDAS`.

## Quién ve qué
- `GET /api/usuarios/{id}` y la foto: cualquiera salvo jefatura. `correo` lo ven los mandos y la propia persona; `activo` y `avisarSinPreaviso`, solo los mandos.
- `PUT /api/yo/foto` con algo que no es una imagen: `400 ARCHIVO_NO_VALIDO`.
