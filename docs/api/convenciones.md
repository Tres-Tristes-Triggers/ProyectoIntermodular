# Contrato API: convenciones comunes

**Estado:** borrador para acordar. Valen para todos los contratos y amplían las de `autenticacion.md`.

## Formato
- Base `/api`, JSON UTF-8, campos en `camelCase`.
- Fechas `AAAA-MM-DD`, horas `HH:mm`, instantes ISO-8601 con zona.
- Valores cerrados en minúscula, igual que en la base (`cambio_turno`, `primera_revision`).
- Con token en todo salvo el login: `Authorization: Bearer <token>`.
- «Hoy» es la fecha de Madrid.

## Errores
```json
{ "codigo": "TURNO_BAJO_MINIMO", "mensaje": "El turno se queda por debajo de 5 personas" }
```
| Estado | `codigo` común | Cuándo |
|---|---|---|
| 400 | `DATOS_INVALIDOS` | Falta un campo o tiene mal formato |
| 401 | `NO_AUTENTICADO` | Token ausente o caducado |
| 403 | `SIN_PERMISO` | El usuario no puede hacer esta operación |
| 403 | `CAMBIO_CONTRASENA_REQUERIDO` | Primer acceso sin cambiar la contraseña |
| 404 | `NO_ENCONTRADO` | No existe o no es visible para quien lo pide |
| 409 | (propio de cada contrato) | La operación choca con una regla de negocio |

## Quién es quién
| Término en los contratos | Significa |
|---|---|
| mando | `rango` `inspector` o `intendente` |
| jefe de turno | `funcion` `oficial` del grupo; si no está de servicio, `suboficial` |
| jefatura | personal no policial: solo `auth/*`, `etiquetas`, `publicaciones`, `adjuntos` y `GET /api/grupos` (sin miembros); el resto `403 SIN_PERMISO` |

## Objetos compartidos
```json
"UsuarioResumen": { "id": 12, "nip": "00000", "nombre": "Nombre", "apellidos": "Ficticio", "rango": "agente", "funcion": null }
"Grupo":          { "id": 5, "nombre": "Grupo 1" }
"Turno":          { "id": 1, "nombre": "Mañana", "horaInicio": "05:50", "horaFin": "14:10" }
```
Nunca se devuelven contraseñas, hashes, tokens de otros ni el contenido de archivos en listados.
