# Contrato API: avisos, push y correo

**Estado:** borrador para acordar. Los avisos se calculan, no se guardan. Usa `sesion.token_push` y `usuario.correo`.

## `GET /api/avisos`
```json
[ { "tipo": "turno_bajo_minimo", "fecha": "2027-01-08", "turnoId": 3, "grupoId": 5, "efectivos": 4 } ]
```
| `tipo` | Lo ve | Lleva |
|---|---|---|
| `turno_bajo_minimo` (menos de 5) | oficial del grupo, inspector, intendente | fecha, turno, grupo, efectivos |
| `turno_en_riesgo` (justo 5) | inspector, intendente | lo mismo y `conAvisoSinPreaviso`, sin nombres |
| `baja_medica`, `permiso` | inspector | `solicitudId`, persona, fechas |
| `solicitud_por_revisar` | quien la tiene que revisar | `solicitudId`, persona, fechas |
| `solicitud_anulada` | quien la revisó o recibió el aviso del alta | `solicitudId`, persona, fechas |

Los demás reciben una lista vacía; `jefatura`, `403`.

## Push (solo Android, solo turno bajo mínimo)
`PUT /api/yo/token-push` `{ "token": "…" }` → `204`. El mensaje no lleva nombres ni datos sensibles.

## Correo (lo envía el servidor, sin endpoint)
A oficial e inspector, no al intendente: turno bajo mínimo, bajas y solicitudes por revisar.

## Destinatarios
El push llega al oficial y al inspector. El servidor de correo se decide en el despliegue.
