# Contrato de API: calendario e inicio

| | |
|---|---|
| **Issues** | #30 Calendario mensual y semanal con previsión · #44 Perfil (los compañeros de Inicio) |
| **Depende de** | #15 Login, #18 Datos ficticios |
| **Tablas** | `jornada`, `sustitucion`, `ausencia`, `traslado`, `patron`, `patron_semana` (solo lectura) |
| **Lee antes** | [`convenciones.md`](convenciones.md). Si pides ayuda a una IA, pásale los dos y la issue |

Responde a «¿cuándo trabajo?» y «¿con quién?». No modifica nada: junta lo que ya está guardado (jornadas, cambios, ausencias) y lo devuelve listo para pintar. El front **no** calcula turnos.

## Resumen de rutas

| Ruta | Para qué | Quién | Issue |
|---|---|---|---|
| `GET /api/calendario` | Calendario de una persona | Cualquiera, también el de otros | #30 |
| `GET /api/grupos/{grupoId}/calendario` | Calendario de todo un grupo | Cualquiera | #30 |
| `GET /api/inicio` | Turno actual, próximo turno y compañeros | Cualquiera | #30; `companeros`, #44 |

«Cualquiera» no incluye a jefatura.

## `GET /api/calendario`: calendario de una persona

`GET /api/calendario?desde=2027-01-18&hasta=2027-02-01&usuarioId=12`

| Parámetro | Obligatorio | Qué es |
|---|---|---|
| `desde`, `hasta` | Sí | Primer y último día, los dos incluidos. Máximo 62 días |
| `usuarioId` | No | De quién. Sin él, el propio |

Para la vista de mes, el front pide desde el primer lunes que se ve hasta el último domingo: como mucho, 42 días.

**Responde `200`**, con **todos** los días del rango, también los libres (aquí solo se muestran tres):

```json
{
  "usuarioId": 12,
  "dias": [
    {
      "fecha": "2027-01-18",
      "prevision": false,
      "ausencia": null,
      "jornadas": [
        {
          "id": 901,
          "turno": { "id": 3, "nombre": "Noche", "horaInicio": "21:50", "horaFin": "06:10" },
          "grupo": { "id": 5, "nombre": "Grupo 1" },
          "origen": "planificada"
        }
      ]
    },
    { "fecha": "2027-01-25", "prevision": false, "ausencia": null, "jornadas": [] },
    { "fecha": "2027-02-01", "prevision": false, "ausencia": "vacaciones", "jornadas": [] }
  ]
}
```

Cómo se lee cada día:

| `ausencia` | `jornadas` | El día es |
|---|---|---|
| `null` | Vacía | Libre |
| `null` | Una | Trabaja ese turno |
| `null` | Dos | Dos turnos el mismo día. Con los horarios actuales no ocurre, pero se pueden crear turnos nuevos |
| Con valor | Vacía | No trabaja por ese motivo |

| Campo | Valores |
|---|---|
| `ausencia` | `vacaciones`, `dia_libre`, `permiso`, `baja_medica`, `ausente` o `null` |
| `origen` | `planificada` (sale del patrón), `cobertura`, `traslado` o `cambio` (hace el turno de otra persona) |
| `prevision` | `true` si está calculado con el patrón y aún no guardado. Entonces el `id` de la jornada es `null` |

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400 | `DATOS_INVALIDOS` | Falta una fecha, `hasta` es anterior a `desde` o hay más de 62 días |
| 404 | `NO_ENCONTRADO` | Esa persona no existe |

## `GET /api/grupos/{grupoId}/calendario`: calendario de un grupo

`GET /api/grupos/5/calendario?desde=2027-02-01&hasta=2027-02-07`. Mismos límites y errores.

**Responde `200`**; cada elemento de `dias` es igual que arriba:

```json
{
  "grupoId": 5,
  "usuarios": [
    {
      "usuario": { "id": 12, "nip": "10003", "nombre": "Pablo", "apellidos": "Ejemplo Ficticio", "rango": "agente", "funcion": null },
      "dias": [ { "fecha": "2027-02-01", "prevision": false, "ausencia": "ausente", "jornadas": [] } ]
    }
  ]
}
```

Salen quienes tienen ese grupo como **grupo activo** algún día del rango: los suyos y los trasladados a él. El `grupo` de cada jornada dice con cuál trabaja ese día.

## `GET /api/inicio`: resumen de hoy

No envía nada. **Responde `200`**

```json
{
  "usuario": { "id": 12, "nip": "10003", "nombre": "Pablo", "apellidos": "Ejemplo Ficticio", "rango": "agente", "funcion": null },
  "grupo": { "id": 5, "nombre": "Grupo 1" },
  "jornadaActual": null,
  "proximaJornada": {
    "id": 901, "fecha": "2027-01-18",
    "turno": { "id": 3, "nombre": "Noche", "horaInicio": "21:50", "horaFin": "06:10" },
    "grupo": { "id": 5, "nombre": "Grupo 1" },
    "origen": "planificada"
  },
  "companeros": [
    { "id": 13, "nip": "10004", "nombre": "Irene", "apellidos": "Ejemplo Ficticio", "rango": "agente", "funcion": null }
  ]
}
```

| Campo | Qué es |
|---|---|
| `grupo` | El grupo activo **hoy**. `null` si no tiene |
| `jornadaActual` | La que está haciendo ahora mismo, o `null`. A las 02:00 de un turno de noche es la que empezó **ayer** |
| `proximaJornada` | La primera que aún no ha empezado, o `null` si no hay ninguna generada |
| `companeros` | Quienes trabajan en el mismo grupo, turno y **fecha** que la jornada actual o, si no hay, que la próxima. Sin ausentes y sin uno mismo |

## Reglas

### Quién trabaja de verdad una jornada
Está resuelto en `jornadasQueHace`, de la #29. Cada jornada tiene un titular (`jornada.usuario_id`). Si hay una fila en `sustitucion`, la hace el **sustituto**. En el calendario:

- El sustituto la ve, con `origen: cambio`.
- El titular ya no la ve.
- Una persona ausente ese día no ve ninguna: sale `ausencia` y `jornadas` vacía.

### El motivo de una ausencia es privado
El tipo lo ven la propia persona, el inspector y el intendente. **Los demás reciben siempre `ausente`.** Lo sustituye el servidor: si el front recibiera `baja_medica` y lo ocultara, el dato ya habría salido.

### Ausencias
- Salen en todos los días de su rango, también en los que habría librado.
- Una baja médica sin fecha de vuelta llega hasta el final de lo generado.
- Si coinciden dos, manda este orden: baja médica, permiso, las demás.

### Previsión
Después de `generadoHasta` no hay jornadas guardadas. El servidor calcula el turno con el patrón del grupo (la fórmula está en [`turnos-cuadrante.md`](turnos-cuadrante.md)) y lo marca con `prevision: true`. No incluye ausencias, cambios ni traslados, porque aún no existen. Un mismo mes puede tener días de los dos tipos. Si alguien no tiene grupo, o su grupo no tiene patrón, los días salen vacíos y con `prevision: false`.

### Rendimiento
Trae todas las jornadas del rango en **una** consulta y agrúpalas por día en Java. Una consulta por día serían 42 por pantalla, y muchas más en el calendario de grupo.

## En la pantalla

| Situación | Qué hace la aplicación |
|---|---|
| `prevision: true` | Lo pinta más tenue o con una marca, y avisa de que puede cambiar |
| `ausencia: ausente` | Muestra «Ausente», sin más |
| Turno de noche | Se pinta en el día en que empieza |
| Cambia de mes | Hace otra petición; no descarga el año entero |

## Cómo comprobarlo

| Caso | Debe salir |
|---|---|
| 10003 ve su calendario del 1 al 7 de febrero de 2027 | `vacaciones` los siete días |
| 10004 mira el de 10003 en esas fechas | `ausente` |
| 90003 (inspector) mira lo mismo | `vacaciones` |
| 10003, del 4 al 10 de enero de 2027 | Mañana con el Grupo 3 y `origen: traslado` |
| 10007, del 4 al 10 de enero | Mañana del Grupo 3 y `origen: cambio` |
| 10020, esos mismos días | Tarde del Grupo 1 y `origen: cambio` |
| Cualquiera del Grupo 1 en marzo de 2027 | Días con `prevision: true` |
| Pedir 63 días | `400 DATOS_INVALIDOS` |
