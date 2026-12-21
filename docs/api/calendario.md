# Contrato API: calendario, inicio y compañeros

**Estado:** borrador para acordar. Tablas: `jornada`, `sustitucion`, `ausencia`, `traslado`, `patron`.

## `GET /api/calendario?desde=2027-01-01&hasta=2027-01-31&usuarioId=12`
Sin `usuarioId` devuelve el propio. Cualquiera (salvo jefatura) puede ver el de otros, en solo lectura. Máximo 62 días.
```json
{ "usuarioId": 12,
  "dias": [
    { "fecha": "2027-01-04", "prevision": false, "ausencia": null,
      "jornadas": [ { "id": 901, "turno": { "id": 1, "nombre": "Mañana", "horaInicio": "05:50", "horaFin": "14:10" },
                      "grupo": { "id": 5, "nombre": "Grupo 1" }, "origen": "planificada" } ] },
    { "fecha": "2027-01-05", "prevision": false, "ausencia": "vacaciones", "jornadas": [] }
  ] }
```
- `origen`: `planificada`, `cobertura`, `traslado` o `cambio` (la hace como sustituto).
- Un día sin jornadas ni ausencia es libre. Con turno doble hay dos jornadas.
- `ausencia`: `vacaciones`, `dia_libre`, `permiso`, `baja_medica`, `ausente` o `null`. El tipo lo ven la propia persona, el inspector y el intendente; el resto recibe `ausente`.
- En un cambio de turno aprobado, la jornada la ve el sustituto; el titular ya no.
- Pedir más de 62 días: `400 DATOS_INVALIDOS`.
- Después de `generadoHasta`, el turno se calcula con el patrón y va con `prevision: true` e `id: null`.

## `GET /api/grupos/{grupoId}/calendario?desde=&hasta=`
Solo lectura para todos salvo jefatura:
```json
{ "grupoId": 5, "usuarios": [ { "usuario": { "…": "UsuarioResumen" }, "dias": [ { "…": "mismo objeto de arriba" } ] } ] }
```

## `GET /api/inicio`
```json
{ "usuario": { "…": "UsuarioResumen" }, "grupo": { "id": 5, "nombre": "Grupo 1" },
  "jornadaActual": null,
  "proximaJornada": { "…": "jornada con fecha" },
  "companeros": [ { "…": "UsuarioResumen" } ] }
```
`companeros`: quienes trabajan hoy el mismo turno que la jornada actual o, si no hay, la próxima. `grupo` es el activo hoy (cuenta los traslados).
