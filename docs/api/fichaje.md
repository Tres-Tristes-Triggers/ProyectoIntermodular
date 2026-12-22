# Contrato de API: fichaje

| | |
|---|---|
| **Issue** | #48 Fichaje de entrada y salida |
| **Depende de** | #15 Login, #18 Datos ficticios |
| **Tablas** | `jornada` (`entrada_real` y `salida_real`) |
| **Lee antes** | [`convenciones.md`](convenciones.md). Si pides ayuda a una IA, pásale los dos y la issue |

Cada persona marca cuándo entra y cuándo sale. Se guarda en la propia jornada, así que se puede comparar lo previsto con lo real. Hay una entrada y una salida por jornada; no hay horas extra ni correcciones.

## Resumen de rutas

| Ruta | Para qué |
|---|---|
| `GET /api/fichaje/actual` | Saber qué jornada toca y si ya está fichada |
| `POST /api/fichaje/entrada` | Fichar la entrada |
| `POST /api/fichaje/salida` | Fichar la salida |
| `GET /api/fichaje` | Ver mis fichajes |

Son siempre de uno mismo, y las usa cualquiera salvo jefatura.

## `GET /api/fichaje/actual`: qué toca ahora

**Responde `200`**

```json
{
  "jornadaId": 901,
  "fecha": "2027-01-18",
  "turno": { "id": 3, "nombre": "Noche", "horaInicio": "21:50", "horaFin": "06:10" },
  "entrada": "2027-01-18T21:47:00+01:00",
  "salida": null
}
```

`404 NO_ENCONTRADO` si ahora mismo no hay ninguna jornada que fichar. Es lo normal en un día libre, no un fallo.

## `POST /api/fichaje/entrada` y `POST /api/fichaje/salida`

No envían nada: **la hora la pone el servidor**. Si la enviara el móvil, bastaría con cambiarle el reloj.

**Responden `200`** con el mismo objeto, ya actualizado.

| Estado | `codigo` | Cuándo | Entrada | Salida |
|---|---|---|:-:|:-:|
| 409 | `SIN_JORNADA` | No hay jornada ahora, o hoy está ausente | ✓ | ✓ |
| 409 | `SIN_ENTRADA` | Quiere salir sin haber entrado | | ✓ |
| 409 | `YA_FICHADO` | Ya lo había hecho | ✓ | ✓ |

## `GET /api/fichaje`: mis fichajes

`GET /api/fichaje?desde=2027-01-01&hasta=2027-01-31`. Las dos fechas son obligatorias. **Responde `200`** con una lista de esos mismos objetos, por fecha: todas sus jornadas del rango, también las que no fichó.

## Reglas

### Cuál es la jornada «actual»
La que cumple: `inicio − 30 min ≤ ahora ≤ fin + 30 min`.

- Usa momentos reales, no solo la hora. La noche del 18 acaba el 19 a las 06:10: a las 02:00 del 19, la jornada actual es la del 18.
- Nunca hay dos a la vez: entre dos turnos de la misma persona hay siempre 8 horas.

### Quién ficha en un cambio de turno
El **sustituto**, sobre la jornada del titular. Busca las jornadas que esa persona **hace**, no las que tienen su `usuario_id` (ver [`calendario.md`](calendario.md)).

### Qué se puede modificar
La base solo deja cambiar `entrada_real` y `salida_real` de una jornada. Un `permission denied` aquí significa que Hibernate intenta guardar también otra columna: tiene que estar marcada con `updatable = false`.

## En la pantalla

| Situación | Qué hace la aplicación |
|---|---|
| `404` en `actual` | «Ahora no tienes turno», sin botones |
| `entrada` vacía | Botón «Fichar entrada» |
| Con entrada y sin salida | Botón «Fichar salida» y la hora de entrada |
| Las dos puestas | Las dos horas, sin botones |
| Sin conexión | No se ficha: avisa y deja reintentar. No guarda la hora del móvil |

## Cómo comprobarlo

El resultado depende de la hora a la que pruebes. En el código, recibe la hora de un `Clock` en vez de llamar a `Instant.now()`: así puedes fijar la que necesites.

| Caso | Debe salir |
|---|---|
| Alguien que libra hoy pide `actual` | `404 NO_ENCONTRADO` |
| Entrada 31 minutos antes del turno | `409 SIN_JORNADA` |
| Entrada 30 minutos antes | `200` |
| Fichar la entrada dos veces | `409 YA_FICHADO` |
| Salida sin entrada | `409 SIN_ENTRADA` |
| Salida de un turno de noche a las 06:10 | `200`, en la jornada del día anterior |
| 10003 pide sus fichajes del 21 de diciembre de 2026 | Entrada 05:48 y salida 14:12 |
