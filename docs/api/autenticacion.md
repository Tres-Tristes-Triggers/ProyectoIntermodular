# Contrato API: autenticación (issue #15)

**Estado:** borrador para acordar entre los tres. Hasta que esté en `develop` no se empieza a programar (lo pide la plantilla de issues).

## Convenciones (valen para todos los contratos)

- Base: `/api`. JSON en UTF-8, nombres en `camelCase`.
- Fechas `AAAA-MM-DD`. Instantes en ISO-8601 con zona (`2026-12-15T08:00:00+01:00`).
- Autenticación: cabecera `Authorization: Bearer <token>`. El token es opaco; en la base se guarda solo su hash (`sesion.token_hash`).
- Errores, siempre con esta forma (`codigo` es estable y es lo que comprueba el front; `mensaje` es para mostrar):

```json
{ "codigo": "CREDENCIALES_INVALIDAS", "mensaje": "NIP o contraseña incorrectos" }
```

## Objeto `Usuario`

```json
{
  "id": 12,
  "nip": "00000",
  "nombre": "Nombre",
  "apellidos": "Ficticio Ejemplo",
  "rango": "agente",
  "funcion": null,
  "grupo": { "id": 2, "nombre": "Grupo 1" }
}
```

`rango`: `agente` | `inspector` | `intendente` | `jefatura` (solo bandejas: el resto de endpoints responde `403`). `funcion`: `oficial` | `suboficial` | `null`. `grupo` puede ser `null`. Nunca se devuelve la contraseña ni su hash.

## `POST /api/auth/login`

Sin token.

Petición:

```json
{ "nip": "00000", "contrasena": "ejemplo-ficticio", "dispositivo": "escritorio" }
```

Respuesta `200`:

```json
{
  "token": "cadena-opaca",
  "caducaEn": "2026-12-15T20:00:00+01:00",
  "debeCambiarContrasena": true,
  "usuario": { "…": "objeto Usuario" }
}
```

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400 | `DATOS_INVALIDOS` | Falta `nip`, `contrasena` o `dispositivo` (`escritorio` \| `android`) |
| 401 | `CREDENCIALES_INVALIDAS` | NIP inexistente, contraseña errónea **o usuario inactivo** (mismo mensaje, para no revelar cuál) |

## `POST /api/auth/contrasena`

Con token. Cambia la contraseña propia.

```json
{ "contrasenaActual": "ejemplo-ficticio", "contrasenaNueva": "otra-ficticia-larga" }
```

| Estado | `codigo` | Cuándo |
|---|---|---|
| 204 | — | Cambiada; `debeCambiarContrasena` pasa a `false` |
| 400 | `CONTRASENA_NO_VALIDA` | Menos de 8 caracteres o igual a la actual |
| 401 | `NO_AUTENTICADO` | Token ausente o caducado |
| 403 | `CONTRASENA_ACTUAL_INCORRECTA` | La actual no coincide |

## `GET /api/auth/yo`

Con token. `200` con `{ "debeCambiarContrasena": false, "usuario": { … } }`; `401 NO_AUTENTICADO`.

## `POST /api/auth/logout`

Con token. Borra la sesión. `204`; `401 NO_AUTENTICADO`.

## Regla del primer inicio de sesión

Mientras `debeCambiarContrasena` sea `true`, cualquier otro endpoint responde `403 CAMBIO_CONTRASENA_REQUERIDO`. Solo se permiten `contrasena`, `yo` y `logout`.

## Cierre de sesión según el dispositivo

- **Escritorio** (equipos compartidos de comisaría): el token no se guarda en disco y la aplicación llama a `logout` al cerrarse. La sesión caduca además en el servidor por si el cierre falla.
- **Android:** el token se conserva, para recibir notificaciones.

## Duración de la sesión
La fija el servidor al entrar, según `dispositivo`, y no se renueva: **12 horas** en escritorio y **90 días** en Android.

## Contraseña
Mínimo 8 caracteres.

La cuenta `administrador` está en `usuarios.md`. `debeCambiarContrasena` sale de `usuario.debe_cambiar_contrasena`. El personal de `jefatura` entra con el identificador que se le asigne, en el mismo campo `nip`.
