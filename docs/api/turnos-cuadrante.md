# Contrato de API: turnos, patrones y cuadrante

| | |
|---|---|
| **Issues** | #33 Turnos y patrones · #40 Generación del cuadrante |
| **Depende de** | #15 Login. La #40, además, de #18 Datos ficticios |
| **Tablas** | `turno`, `patron`, `patron_semana`, `jornada` |
| **Lee antes** | [`convenciones.md`](convenciones.md). Si pides ayuda a una IA, pásale los dos y la issue |

Son tres pasos encadenados:

1. Un **turno** es una franja horaria: Mañana, de 05:50 a 14:10.
2. Un **patrón** dice qué turno hace un grupo cada semana y se repite: mañana, libre, tarde, libre, noche, libre y vuelta a empezar.
3. **Generar** aplica el patrón al calendario y crea una **jornada** por persona y día trabajado.

## Resumen de rutas

| Ruta | Para qué | Quién | Issue |
|---|---|---|---|
| `GET /api/turnos` | Ver los turnos | Cualquiera | #33 |
| `POST /api/turnos` | Crear un turno | Mando | #33 |
| `PATCH /api/turnos/{id}` | Cambiarle el nombre | Mando | #33 |
| `GET /api/grupos/{grupoId}/patron` | Ver el patrón de un grupo | Cualquiera | #33 |
| `PUT /api/grupos/{grupoId}/patron` | Crear o cambiar el patrón | Mando | #33 y #40 |
| `POST /api/grupos/{grupoId}/patron/generar` | Crear las jornadas | Mando | #40 |

«Mando» es inspector o intendente. «Cualquiera» no incluye a jefatura (ver convenciones).

## `GET /api/turnos`: ver los turnos

**Responde `200`** con una lista de `Turno`, ordenada por hora de inicio.

## `POST /api/turnos`: crear un turno

**Envía**

```json
{ "nombre": "Refuerzo de tarde", "horaInicio": "17:00", "horaFin": "01:00" }
```

Los tres campos son obligatorios. Si `horaFin` es menor que `horaInicio`, acaba al día siguiente; no es un error.

**Responde `201`** con el `Turno`.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400 | `DATOS_INVALIDOS` | Nombre vacío, o las dos horas son iguales |
| 409 | `TURNO_DUPLICADO` | Ya hay un turno con esas mismas horas, aunque se llame distinto |

## `PATCH /api/turnos/{id}`: cambiar el nombre

**Envía** `{ "nombre": "Refuerzo" }` y **responde `200`** con el `Turno`.

Las horas no se pueden cambiar, porque alterarían los turnos ya trabajados: si llegan `horaInicio` u `horaFin`, `400 DATOS_INVALIDOS`. Para otro horario se crea otro turno.

## `GET /api/grupos/{grupoId}/patron`: ver el patrón

**Responde `200`**

```json
{
  "grupoId": 5,
  "fechaInicio": "2026-12-21",
  "diasSemana": 7,
  "semanas": [
    { "posicion": 1, "turnoId": 1 }, { "posicion": 2, "turnoId": null },
    { "posicion": 3, "turnoId": 2 }, { "posicion": 4, "turnoId": null },
    { "posicion": 5, "turnoId": 3 }, { "posicion": 6, "turnoId": null }
  ],
  "generadoHasta": "2027-02-28"
}
```

| Campo | Qué es |
|---|---|
| `fechaInicio` | El primer día de la semana 1 del ciclo |
| `diasSemana` | `7`: trabaja la semana entera y libra otra. `5`: trabaja de lunes a viernes |
| `semanas` | El ciclo en orden. `turnoId: null` es una semana libre |
| `generadoHasta` | Último día con jornadas creadas; `null` si aún no se ha generado |

`404 NO_ENCONTRADO` si el grupo no existe o no tiene patrón, como el personal de jefatura.

## `PUT /api/grupos/{grupoId}/patron`: crear o cambiar el patrón

**Envía** lo mismo que devuelve el `GET`, sin `grupoId` ni `generadoHasta`. Sustituye el patrón entero, no una semana suelta.

**Qué hace el servidor**

1. Guarda el patrón nuevo (#33).
2. Si el grupo ya tenía jornadas generadas, las rehace **desde mañana** hasta `generadoHasta`. Lo pasado y lo de hoy no se tocan (#40).

En la #33 se programa solo el paso 1. El paso 2 lo añade la #40: hasta entonces, cambiar un patrón ya generado no cambia las jornadas.

**Responde `200`** con el patrón, como en el `GET`.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400 | `DATOS_INVALIDOS` | `diasSemana` no es 5 ni 7; con 5, `fechaInicio` no es lunes; las posiciones no van de 1 a n seguidas; no hay ninguna semana con turno; un `turnoId` no existe |
| 409 | `TIENE_EVENTOS` | Desde mañana hay cambios de turno aprobados, coberturas o traslados, hacia ese grupo o de alguien suyo. Primero hay que deshacerlos (#40) |

Las vacaciones y las bajas no lo impiden: se guardan por fechas, no por jornada.

> **Orden al guardar:** Hibernate inserta antes de borrar. Al sustituir las semanas, borra las antiguas, haz `flush()` y luego inserta. Si no, choca la restricción que impide repetir posición.

## `POST /api/grupos/{grupoId}/patron/generar`: crear las jornadas

**Envía** `{ "hasta": "2028-01-31" }`

**Qué hace el servidor**

1. Empieza en el día siguiente a `generadoHasta`. Si nunca se ha generado, en `fechaInicio` o mañana, lo que sea más tarde.
2. Para cada día, calcula qué semana del ciclo toca (ver Reglas).
3. Si toca turno, crea una jornada para cada persona **activa** del grupo.
4. Salta los días en que una persona está **trasladada**: esas jornadas ya las creó el traslado.
5. Guarda `hasta` en `generadoHasta`.

**Responde `200`**

```json
{ "jornadasCreadas": 1183, "generadoHasta": "2028-01-31" }
```

| Estado | `codigo` | Cuándo |
|---|---|---|
| 404 | `NO_ENCONTRADO` | El grupo no tiene patrón |
| 409 | `YA_GENERADO` | `hasta` no es posterior a `generadoHasta` |
| 400 | `DATOS_INVALIDOS` | `hasta` no llega al 31 de enero del año siguiente al del primer día que se genera. Se comprueba después de `YA_GENERADO` |

El motivo de llegar a enero es que las vacaciones de un año se pueden disfrutar hasta el 31 de enero siguiente, y no se pueden pedir en días sin jornadas.

## Reglas

### Qué semana del ciclo toca

`posición = floor((día − fechaInicio) / 7) mod n + 1`, donde `n` es el número de semanas del ciclo.

Con el patrón de arriba (`fechaInicio` 2026-12-21, seis semanas), para el 20 de enero de 2027: han pasado 30 días; 30 / 7 = 4 semanas completas; 4 mod 6 + 1 = **posición 5**, que es la noche.

Con `diasSemana` 5, además, los sábados y domingos no se crea nada.

En Java usa `Math.floorDiv` y `Math.floorMod`: la división normal redondea mal los días anteriores a `fechaInicio`. En SQL pasa lo mismo: escribe `floor(dias / 7.0)`.

### Muchas filas de golpe
Un año de un grupo son unas 1.300 jornadas. Un solo `INSERT … SELECT … generate_series(…)` es mucho más rápido que guardarlas una a una con JPA. El guion de datos ficticios hace justo eso con el cuadrante: sirve de ejemplo.

### Cambio de hora
Se genera por **fecha**, no sumando 24 horas. Así, el 28 de marzo y el 31 de octubre de 2027 salen una sola vez.

## En la pantalla

| Situación | Qué hace la aplicación |
|---|---|
| No es mando | Muestra turnos y patrones sin botones de edición |
| Va a cambiar un patrón ya generado | Pide confirmación: cambiará los turnos desde mañana |
| `409 TURNO_DUPLICADO` | Lo indica junto a las horas |
| `409 TIENE_EVENTOS` | Explica que antes hay que deshacer cambios, coberturas o traslados |

## Cómo comprobarlo

| Caso | Debe salir |
|---|---|
| 10003 (agente) intenta crear un turno | `403 SIN_PERMISO` |
| 90003 (inspector) crea uno de 05:50 a 14:10 | `409 TURNO_DUPLICADO` |
| 90003 lee el patrón del Grupo 1 | Seis semanas: mañana, libre, tarde, libre, noche, libre |
| Patrón de 5 días que empieza un martes | `400 DATOS_INVALIDOS` |
| Patrón con posiciones 1, 2 y 4 | `400 DATOS_INVALIDOS` |
| Generar el Grupo 1 hasta el 2028-01-31 | `1183` jornadas, con los datos ficticios sin tocar |
| Repetir la misma petición | `409 YA_GENERADO` y ninguna jornada nueva |
| Generar Jefatura mañana | Ninguna jornada en sábado ni domingo |
| Asignar una cobertura futura en el Grupo 1 y después cambiar su patrón | `409 TIENE_EVENTOS` |
