# Contrato de API: usuarios, perfil y administrador

| | |
|---|---|
| **Issues** | #37 Alta, edición, baja y funciones · #44 Perfil · #46 Administrador |
| **Depende de** | #15 Login. La #44, además, de #18 |
| **Tablas** | `usuario`, `administrador`, `sesion` |
| **Lee antes** | [`convenciones.md`](convenciones.md). Si pides ayuda a una IA, pásale los dos y la issue |

La plantilla: quién hay, en qué grupo está y qué puede hacer. Nadie se borra nunca; quien se va queda **de baja** (inactivo) y su historial se conserva.

## Resumen de rutas

| Ruta | Para qué | Quién | Issue |
|---|---|---|---|
| `GET /api/usuarios` | Buscar personas | Inspector, intendente | #37 |
| `GET /api/usuarios/{id}` | Ver una ficha | Cualquiera | #37, #44 |
| `POST /api/usuarios` | Dar de alta | Intendente | #37 |
| `PATCH /api/usuarios/{id}` | Cambiar datos | Intendente; el inspector, un solo campo | #37 |
| `PUT /api/usuarios/{id}/funcion` | Nombrar oficial o suboficial | Inspector | #37 |
| `POST /api/usuarios/{id}/baja` | Dar de baja en la plantilla | Intendente | #37 |
| `POST /api/usuarios/{id}/readmitir` | Volver a activar | Intendente | #37 |
| `GET /api/usuarios/{id}/foto` | Ver la foto | Cualquiera | #44 |
| `PUT /api/yo/foto` | Cambiar la propia | Uno mismo | #44 |
| `/api/admin/…` | Rutas del administrador | Administrador | #46 |

«Cualquiera» no incluye a jefatura. Los días de vacaciones de otra persona (#37) están en [`solicitudes.md`](solicitudes.md), y el cambio de grupo suelto, en [`grupos.md`](grupos.md).

> No confundas esta **baja en la plantilla** (deja el cuerpo) con la **baja médica**, que es una solicitud.

## La ficha

Todas las rutas que devuelven a una persona completa usan este objeto:

```json
{
  "id": 12, "nip": "10003", "nombre": "Pablo", "apellidos": "Ejemplo Ficticio",
  "rango": "agente", "funcion": null,
  "grupo": { "id": 5, "nombre": "Grupo 1" },
  "tieneFoto": false,
  "correo": null,
  "activo": true,
  "avisarSinPreaviso": false
}
```

| Campo | Qué es | Quién lo recibe |
|---|---|---|
| `grupo` | El suyo, no el del traslado. `null` si no tiene | Todos |
| `correo` | Para los avisos. Opcional | Inspector, intendente y la propia persona |
| `activo` | `false` si está de baja en la plantilla | Inspector, intendente |
| `avisarSinPreaviso` | Puede ausentarse sin avisar antes | Inspector, intendente. **Tampoco la propia persona** |

A quien no puede ver un campo **no se le envía**, ni siquiera como `null`. Hay por tanto **tres vistas** de la ficha: la de los mandos (todo), la de uno mismo (con `correo`) y la de los demás (sin ninguno de los tres). Lo más seguro es un DTO para cada una. No muestres en ningún sitio por qué alguien tiene la marca `avisarSinPreaviso`: es un dato sensible.

## `GET /api/usuarios`: buscar personas

`GET /api/usuarios?grupoId=5&q=pab`

| Parámetro | Qué hace |
|---|---|
| `grupoId` | Solo los de ese grupo |
| `activo` | `true` si no se indica. Con `false`, solo los que están de baja |
| `q` | Parte del nombre, los apellidos o el NIP, sin distinguir mayúsculas |

**Responde `200`** con una lista de fichas, ordenada por apellidos.

## `GET /api/usuarios/{id}`: ver una ficha

**Responde `200`** con la ficha. `404 NO_ENCONTRADO` si no existe.

## `POST /api/usuarios`: dar de alta

**Envía**

```json
{ "nip": "10050", "nombre": "Nombre", "apellidos": "Ficticio", "rango": "agente", "grupoId": 5, "correo": null }
```

| Campo | Obligatorio | Qué es |
|---|---|---|
| `nip`, `nombre`, `apellidos` | Sí | El personal de jefatura lleva en `nip` el identificador que se le asigne |
| `rango` | Sí | `agente`, `inspector` o `jefatura`. **No** `intendente` |
| `grupoId` | Salvo en un agente | Ver «Qué grupo puede tener cada rango» |
| `correo` | No | |

**Qué hace el servidor**

1. Genera una contraseña provisional aleatoria y guarda solo su hash, con `debe_cambiar_contrasena` a verdadero.
2. Crea sus jornadas desde mañana hasta `generadoHasta` de su grupo.

**Responde `201`**

```json
{ "usuario": { "id": 60, "nip": "10050", "…": "el resto de la ficha" }, "contrasenaProvisional": "se-muestra-una-vez" }
```

Es la única vez que se ve la contraseña; después solo queda el hash.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 403 | `SIN_PERMISO` | `rango` es `intendente`: ese permiso lo da el administrador |
| 409 | `NIP_DUPLICADO` | Ya existe, aunque sea de alguien de baja. En ese caso hay que readmitirlo |
| 409 | `GRUPO_INCOMPATIBLE` | Ver Reglas |

> **Lo que depende de otras issues.** Alta, readmisión y cambio de grupo crean jornadas con el patrón (#40). La baja avisa de `bajo_minimo` (#34) y `sin_descanso` (#36). Si al hacer la #37 esas issues no están en `develop`, deja cada paso en un método aparte, sin programar, y anótalo en el PR. Quien haga esa issue lo completa.

## `PATCH /api/usuarios/{id}`: cambiar datos

**Envía solo lo que cambia**: `{ "correo": "nuevo@ejemplo.test" }`

Campos posibles: `nip`, `nombre`, `apellidos`, `rango`, `grupoId`, `correo` y `avisarSinPreaviso`.

- Un campo que **no se envía** no cambia. Enviado como `null`, se vacía (solo `correo` y el `grupoId` de un agente).
- `rango` y `grupoId` van **juntos** si uno obliga a cambiar el otro: al ascender a un agente a inspector, los dos cambian en el mismo `UPDATE`. La base rechaza cualquier paso intermedio.
- El **inspector** solo puede enviar `avisarSinPreaviso`. Con cualquier otro campo, `403 SIN_PERMISO`.

**Responde `200`** con la ficha.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 403 | `SIN_PERMISO` | Poner o quitar el rango `intendente` |
| 409 | `NIP_DUPLICADO` | Otra persona ya lo tiene |
| 409 | `GRUPO_INCOMPATIBLE` | Ver Reglas |
| 409 | `TIENE_FUNCION` | Cambia de grupo o de rango y es oficial o suboficial. Primero se le quita la función |
| 409 | `TIENE_PENDIENTES` | Cambia de grupo o de rango y tiene solicitudes vivas, coberturas o traslados que aún no han terminado. «Viva» incluye los cambios en los que es el compañero |

> En Java, un DTO normal no distingue «no enviado» de «enviado como `null`». Es la parte delicada de esta ruta; `JsonNullable` o leer el cuerpo como `Map` son dos soluciones habituales.

## `PUT /api/usuarios/{id}/funcion`: nombrar oficial o suboficial

**Envía** `{ "funcion": "oficial" }`, `"suboficial"` o `null` para quitársela. No es un ascenso: su rango sigue siendo `agente`.

Guarda a la vez `funcion` y `funcion_grupo_id`, que es su grupo actual. **Responde `200`** con la ficha.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 409 | `NO_PERMITIDO` | No es un agente activo con grupo |
| 409 | `FUNCION_OCUPADA` | El grupo ya tiene otro. Para sustituirlo, primero se le quita a ese |
| 409 | `MANDOS_COINCIDEN` | Sus vacaciones o días libres aprobados coinciden con los del otro (oficial o suboficial) del grupo |

## `POST /api/usuarios/{id}/baja`: dar de baja en la plantilla

No envía nada. **Todo se hace en la misma operación**, o no se hace nada:

1. Cancela sus solicitudes pendientes, y las de otros en las que es el compañero.
2. Anula sus cambios de turno aprobados que tengan días por delante y borra las sustituciones de esos días, las suyas y las del compañero.
3. Cierra hoy su baja médica, si la tiene abierta, en `solicitud` y en `ausencia`. Si aún no ha empezado, la anula.
4. Borra sus jornadas y coberturas desde mañana y lo quita de la lista de voluntarios.
5. Si está trasladado, el traslado termina hoy. Si aún no ha empezado, borra la fila.
6. Le quita la función, lo marca como inactivo y borra sus sesiones.

El orden importa: la base no deja borrar una jornada que tiene una sustitución. Lo ya trabajado no se toca, ni sus otras solicitudes aprobadas.

**Responde `200`** con lo que hay que revisar a mano; vacío si no hay nada:

```json
{
  "conflictos": [
    { "tipo": "cambio_turno", "solicitudId": 7, "fecha": "2027-02-03" },
    { "tipo": "bajo_minimo", "fecha": "2027-02-04", "turnoId": 1, "grupoId": 5, "efectivos": 4 },
    { "tipo": "sin_descanso", "fecha": "2027-02-05", "usuarioId": 27 }
  ]
}
```

| `tipo` | Significa |
|---|---|
| `cambio_turno` | Se ha anulado o cancelado un cambio con otra persona |
| `bajo_minimo` | Ese turno se queda con menos de 5 |
| `sin_descanso` | Alguien ha recuperado su turno y descansa menos de 8 horas |

Ninguno impide la baja: solo se avisa.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 403 | `SIN_PERMISO` | Es un intendente, también uno mismo. Antes, el administrador le quita ese permiso |
| 409 | `ESTADO_NO_VALIDO` | Ya estaba de baja |

## `POST /api/usuarios/{id}/readmitir`: volver a activar

**Envía** `{ "grupoId": 5 }`. Vuelve con su rango, sin función, con una contraseña provisional nueva y con jornadas desde mañana.

**Responde `200`** como el alta. `409 ESTADO_NO_VALIDO` si ya está activo; `409 GRUPO_INCOMPATIBLE` como en el alta.

## Foto

- `GET /api/usuarios/{id}/foto` devuelve la imagen. `404` si no tiene.
- `PUT /api/yo/foto`: `multipart/form-data`, campo `archivo`. **Responde `204`.** El servidor la convierte siempre a JPEG. `400 ARCHIVO_NO_VALIDO` si no es una imagen o pasa de 10 MB.

`tieneFoto` evita pedir fotos que no existen. No cargues la foto al listar personas.

## Rutas del administrador (#46)

Es una **cuenta técnica aparte**, en la tabla `administrador`. Solo sirve para dos cosas: restablecer contraseñas y decidir quién es intendente. Su token solo vale en `/api/admin/…`: en el resto recibe `403`, igual que un usuario normal aquí.

| Ruta | Envía | Responde |
|---|---|---|
| `POST /api/admin/login` (sin token) | `{ "nombreUsuario": "admin", "contrasena": "…" }` | `200` `{ "token", "caducaEn" }`. `401 CREDENCIALES_INVALIDAS` |
| `POST /api/admin/logout` | | `204` |
| `GET /api/admin/usuarios?q=` | | `200`, lista de `UsuarioResumen` |
| `GET /api/admin/grupos` | | `200`, los grupos de administración |
| `POST /api/admin/usuarios/{id}/restablecer-contrasena` | | `200` `{ "contrasenaProvisional": "…" }` |
| `PUT /api/admin/usuarios/{id}/intendente` | Ver abajo | `200` con el `UsuarioResumen` |
| `POST /api/admin/intendentes` | `{ "nip", "nombre", "apellidos", "grupoId" }` | `201`, como el alta |

- **Restablecer** obliga a cambiar la contraseña al entrar y cierra las sesiones de esa persona.
- **Dar** el permiso: `{ "activo": true, "grupoId": 1 }`, con un grupo de administración. Pierde la función, si la tenía.
- **Quitarlo:** `{ "activo": false, "nuevoRango": "agente", "grupoId": null }`. `nuevoRango` es `agente` o `inspector`; un inspector necesita grupo de administración.
- `409 TIENE_PENDIENTES` y `409 GRUPO_INCOMPATIBLE`, como en `PATCH`. `409 NIP_DUPLICADO` en `intendentes`.
- La sesión de administrador dura 12 horas.

## Reglas

### Qué grupo puede tener cada rango

| Rango | Grupo |
|---|---|
| `agente` | Uno de calle (`esAdministracion: false`), o ninguno |
| `inspector`, `intendente` | Obligatorio y de administración **con** patrón |
| `jefatura` | Obligatorio y de administración **sin** patrón («Personal de jefatura») |

Cualquier otra combinación, o un grupo inactivo, es `GRUPO_INCOMPATIBLE`. La base comprueba parte de esto; el patrón, solo el servidor.

## En la pantalla

| Situación | Qué hace la aplicación |
|---|---|
| Alta, readmisión o restablecer | Enseña la contraseña en un aviso que hay que cerrar a mano, con un botón de copiar. Avisa de que no se volverá a ver |
| Dar de baja | Pide confirmación con el nombre de la persona. Después muestra los `conflictos` |
| `409 NIP_DUPLICADO` | Lo indica junto al NIP |
| `409 TIENE_FUNCION` o `TIENE_PENDIENTES` | Explica qué hay que resolver antes |

## Cómo comprobarlo

| Caso | Debe salir |
|---|---|
| 90003 (inspector) da de alta a alguien | `403 SIN_PERMISO` |
| 90002 (intendente) da de alta con el NIP 10003 | `409 NIP_DUPLICADO` |
| 90002 da de alta a un agente en Inspección A | `409 GRUPO_INCOMPATIBLE` |
| 90002 da de alta con rango `intendente` | `403 SIN_PERMISO` |
| 10004 pide la ficha de 10003 | `200`, sin `correo`, `activo` ni `avisarSinPreaviso` |
| 90003 nombra oficial a 10003 | `409 FUNCION_OCUPADA`: ya lo es 10001 |
| 90003 cambia el nombre de 10003 | `403`; si solo cambia `avisarSinPreaviso`, `200` |
| 90002 da de baja a 10006 | `200`; su cambio con 10019 queda `cancelada`; su token deja de valer |
| 90002 se da de baja a sí mismo | `403 SIN_PERMISO` |
