# Contrato API: turnos, patrones y cuadrante

**Estado:** borrador para acordar. Tablas: `turno`, `patron`, `patron_semana`, `jornada`, `grupo`.

## Turnos
| Método y ruta | Quién | Respuesta |
|---|---|---|
| `GET /api/turnos` | cualquiera salvo jefatura | `200` lista de `Turno` |
| `POST /api/turnos` `{nombre, horaInicio, horaFin}` | mando | `201` `Turno` |
| `PATCH /api/turnos/{id}` `{nombre}` | mando | `200`. Las horas no se pueden cambiar |

`409 TURNO_DUPLICADO` si ya existe esa franja. Si `horaFin` es menor que `horaInicio`, el turno acaba al día siguiente.

## Patrón de un grupo
### `GET /api/grupos/{grupoId}/patron`
Cualquiera salvo jefatura.
```json
{ "grupoId": 5, "fechaInicio": "2027-01-04", "diasSemana": 7,
  "semanas": [ { "posicion": 1, "turnoId": 1 }, { "posicion": 2, "turnoId": null } ],
  "generadoHasta": null }
```
`turnoId: null` es semana libre. `404` si el grupo no tiene patrón.

### `PUT /api/grupos/{grupoId}/patron` (mando)
Crea o sustituye. Mismo cuerpo sin `grupoId` ni `generadoHasta`. `diasSemana` es 5 o 7; con 5, `fechaInicio` tiene que ser lunes (`400`). `posicion` va de 1 a n sin huecos.

## Generación
### `POST /api/grupos/{grupoId}/patron/generar` (mando)
```json
{ "hasta": "2027-12-31" }
```
`200` `{ "jornadasCreadas": 2912, "generadoHasta": "2027-12-31" }`

- Posición del ciclo para el día `d`: `floor((d - fechaInicio) / 7) mod n + 1`.
- Con `diasSemana` 5 solo se generan de lunes a viernes.
- Se genera para los usuarios activos del grupo, desde el día siguiente a `generadoHasta`.
- Respeta los traslados ya creados: esas fechas salen con el turno del grupo de destino.
- `409 PATRON_SIN_SEMANAS`, `409 YA_GENERADO` si `hasta` no avanza.

## Cambiar un patrón ya generado
Se regenera solo desde mañana. `409 TIENE_EVENTOS` si hay solicitudes, coberturas o fichajes en ese periodo.
