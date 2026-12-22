# Contrato de API: voluntarios y coberturas

| | |
|---|---|
| **Issue** | #41 Voluntarios y coberturas |
| **Depende de** | #34 Mínimo de 5 |
| **Tablas** | `voluntario`, `rechazo_voluntario`, `jornada` |
| **Lee antes** | [`convenciones.md`](convenciones.md). Si pides ayuda a una IA, pásale los dos y la issue |

Cuando un turno se queda corto, el inspector busca a alguien que lo refuerce:

1. Los agentes que quieren se **apuntan** a una lista.
2. El inspector ve quién puede cubrir ese turno y **le llama por teléfono**.
3. Si acepta, el inspector **asigna** la cobertura. Si dice que no o no contesta, le anota un **rechazo**. Al tercero del año, sale de la lista.

La respuesta del voluntario no pasa por la aplicación.

## Resumen de rutas

| Ruta | Para qué | Quién |
|---|---|---|
| `GET /api/yo/voluntario` | Saber si estoy apuntado | Agente |
| `PUT /api/yo/voluntario` | Apuntarme | Agente |
| `DELETE /api/yo/voluntario` | Desapuntarme | Agente |
| `GET /api/voluntarios` | Ver la lista | Inspector |
| `GET /api/coberturas/elegibles` | Quién puede cubrir un turno | Inspector |
| `POST /api/coberturas` | Asignar | Inspector |
| `DELETE /api/coberturas/{jornadaId}` | Retirarla | Inspector |
| `POST /api/voluntarios/{usuarioId}/rechazos` | Anotar un rechazo | Inspector |

El intendente no asigna coberturas.

## Mi inscripción

| Ruta | Responde | Errores |
|---|---|---|
| `GET /api/yo/voluntario` | `200` `{ "apuntado": true, "rechazosEsteAnio": 1 }` | |
| `PUT /api/yo/voluntario` | `204`, también si ya lo estaba | `409 EXPULSADO_ESTE_ANIO`: lleva 3 rechazos este año. Puede volver en enero |
| `DELETE /api/yo/voluntario` | `204`, también si no lo estaba | `409 TIENE_COBERTURAS`: tiene alguna asignada que aún no ha hecho |

Ninguna envía datos.

## `GET /api/voluntarios`: ver la lista

**Responde `200`**, por orden de inscripción:

```json
[ { "usuario": { "id": 39, "nip": "10030", "nombre": "Clara", "apellidos": "Ejemplo Ficticio", "rango": "agente", "funcion": null },
    "rechazosEsteAnio": 0 } ]
```

## `GET /api/coberturas/elegibles`: quién puede cubrir

`GET /api/coberturas/elegibles?fecha=2027-01-13&turnoId=1`. Los dos parámetros son obligatorios.

**Responde `200`** con el mismo formato, solo con quienes pueden (ver Reglas) y **en el orden en que hay que llamarles**.

## `POST /api/coberturas`: asignar

**Envía** `{ "usuarioId": 39, "fecha": "2027-01-13", "turnoId": 1, "grupoId": 8 }`. `grupoId` es el grupo que se refuerza, no el del voluntario.

**Qué hace el servidor:** crea una fila en `jornada` con `asignada_por_id` y `asignada_en`. Eso es lo que la distingue de una planificada.

**Responde `201`** con la jornada:

```json
{ "id": 950, "fecha": "2027-01-13",
  "turno": { "id": 1, "nombre": "Mañana", "horaInicio": "05:50", "horaFin": "14:10" },
  "grupo": { "id": 8, "nombre": "Grupo 4" }, "origen": "cobertura" }
```

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400 | `DATOS_INVALIDOS` | La fecha ya ha pasado, o el turno o el grupo no existen |
| 409 | `SIN_JORNADA` | Ese grupo no trabaja en ese turno ese día |
| 409 | `JORNADA_EMPEZADA` | El turno ya ha empezado |
| 409 | `NO_ELEGIBLE` | No cumple alguna condición de Reglas |

## `DELETE /api/coberturas/{jornadaId}`: retirarla

El `{jornadaId}` es el `id` que devolvió la asignación; también sale en el calendario. **Responde `204`.**

| Estado | `codigo` | Cuándo |
|---|---|---|
| 404 | `NO_ENCONTRADO` | No existe o no es una cobertura |
| 409 | `JORNADA_EMPEZADA` | Ya ha empezado |
| 409 | `TIENE_EVENTOS` | El voluntario la ha cedido en un cambio de turno. Antes hay que anular el cambio |

## `POST /api/voluntarios/{usuarioId}/rechazos`: anotar un rechazo

**Envía** `{ "fecha": "2027-01-12" }`, el día en que dijo que no. No contestar cuenta igual.

**Responde `200`** con `{ "apuntado": false, "rechazosEsteAnio": 3 }`. Al tercero del mismo año, el servidor lo quita de la lista y `apuntado` pasa a `false`. Las coberturas que ya tuviera se mantienen.

`400` si la fecha es futura. `404` si esa persona no está en la lista.

## Reglas

### Quién es elegible
Tiene que cumplirlo todo:

- Está en la lista, activo y con rango `agente`.
- Ese día no está ausente.
- No trabaja ya en ese turno.
- Descansa **8 horas** como mínimo entre ese turno y los suyos, antes y después. Si se pisan o van seguidos, no puede. El turno dura como mucho 12,5 horas.

`POST /api/coberturas` vuelve a comprobarlo todo, aunque la persona saliera en la lista: puede haber cambiado algo entre medias. Usa el mismo método que `elegibles`, y la comprobación del descanso compártela con el cambio de turno.

### En qué orden
Primero, quien lleva más tiempo sin hacer una cobertura ni tener un rechazo; quien no tiene ninguno va delante. A igualdad, quien se apuntó antes. Se calcula, no se guarda.

### El año
Los rechazos cuentan por año natural, según su `fecha`. El 1 de enero todos empiezan de cero, pero quien salió tiene que volver a apuntarse.

## En la pantalla

| Situación | Qué hace la aplicación |
|---|---|
| Lista de elegibles vacía | «No hay voluntarios disponibles para este turno» |
| Va a anotar el tercer rechazo | Avisa de que saldrá de la lista |
| `409 NO_ELEGIBLE` | Vuelve a pedir los elegibles: algo ha cambiado |

## Cómo comprobarlo

En los datos de prueba están apuntados 10010, 10030 y 10040, y 10010 tiene un rechazo de 2026.

| Caso | Debe salir |
|---|---|
| 10003 intenta asignar una cobertura | `403 SIN_PERMISO` |
| 90003 pide elegibles para una mañana en que 10010 trabaja de mañana | Sin 10010 |
| 90003 asigna a 10040 la tarde del 23 de febrero de 2027 en el Grupo 2 | `409 NO_ELEGIBLE`: esa mañana acaba una noche a las 06:10 y solo descansaría 7 h 40 |
| 10030 se desapunta con una cobertura sin hacer | `409 TIENE_COBERTURAS` |
| 90003 anota a 10040 tres rechazos del mismo año, con fechas ya pasadas | Al tercero, `apuntado: false` |
| 10040 intenta volver a apuntarse ese mismo año | `409 EXPULSADO_ESTE_ANIO` |
