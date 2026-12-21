# Contrato API: fichaje

**Estado:** borrador para acordar. Tabla: `jornada` (`entrada_real`, `salida_real`).

| Método y ruta | Respuesta |
|---|---|
| `GET /api/fichaje/actual` | `{ "jornadaId": 901, "entrada": null, "salida": null }` o `404` si no hay jornada ahora |
| `POST /api/fichaje/entrada` | `200` con la hora del servidor. `409 YA_FICHADO`, `409 SIN_JORNADA` |
| `POST /api/fichaje/salida` | `200`. `409 SIN_ENTRADA`, `409 YA_FICHADO` |
| `GET /api/fichaje?desde=&hasta=` | Jornadas propias con previsto y real |

Una entrada y una salida por jornada. Sin horas extra ni varios fichajes al día.

## Reglas
- Se puede fichar desde 30 minutos antes del inicio hasta 30 minutos después del fin; fuera, `409 SIN_JORNADA`.
- En un cambio de turno ficha el sustituto, sobre la jornada del titular. Quien está ausente recibe `409 SIN_JORNADA`.
- Con turno doble, se ficha la jornada cuyo margen contiene la hora actual.

`GET /api/fichaje`:
```json
[ { "jornadaId": 901, "fecha": "2027-01-04", "turno": { "…": "Turno" },
    "entrada": "2027-01-04T05:47:00+01:00", "salida": null } ]
```
