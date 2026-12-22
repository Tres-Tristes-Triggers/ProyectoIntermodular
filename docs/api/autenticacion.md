# Contrato de API: entrar y salir de la aplicación

| | |
|---|---|
| **Issue** | #15 Login, cambio de contraseña y cierre de sesión |
| **Depende de** | #29 Base del proyecto |
| **Tablas** | `usuario`, `sesion` |
| **Lee antes** | [`convenciones.md`](convenciones.md) |

Una persona entra con su NIP y su contraseña y recibe un **token**: una cadena aleatoria que demuestra quién es y que la aplicación envía en cada petición. La primera vez tiene que cambiar la contraseña que le dieron.

En esta issue se hacen además dos piezas que usará todo el equipo: en el back, el filtro que comprueba el token; en el front, el cliente HTTP que lo envía y entiende los errores. El formato de los errores ya viene de la #29.

## Resumen de rutas

| Ruta | Para qué | Quién |
|---|---|---|
| `POST /api/auth/login` | Entrar | Cualquiera, sin token |
| `GET /api/auth/yo` | Saber quién ha entrado | Con sesión |
| `POST /api/auth/contrasena` | Cambiar la contraseña propia | Con sesión |
| `POST /api/auth/logout` | Salir | Con sesión |

La cuenta de administrador entra por otra ruta, en [`usuarios.md`](usuarios.md) (issue #46).

## `POST /api/auth/login`: entrar

**Envía**

```json
{ "nip": "10003", "contrasena": "la-de-prueba", "dispositivo": "escritorio" }
```

| Campo | Obligatorio | Qué es |
|---|---|---|
| `nip` | Sí | Identificador de la persona. El personal de jefatura entra con el que se le asignó, en este mismo campo |
| `contrasena` | Sí | Tal como la escribe |
| `dispositivo` | Sí | `escritorio` o `android`. Lo pone la aplicación, no la persona. Decide cuánto dura la sesión |

**Qué hace el servidor**

1. Busca el usuario por `nip`.
2. Compara la contraseña con `hash_contrasena` usando BCrypt y comprueba que está activo.
3. Borra las sesiones caducadas de esa persona.
4. Crea un token aleatorio, guarda su hash en `sesion` y devuelve el token. Es la única vez que el token sale del servidor.

**Responde `200`**

```json
{
  "token": "cadena-aleatoria",
  "caducaEn": "2027-01-18T20:00:00+01:00",
  "debeCambiarContrasena": true,
  "usuario": {
    "id": 12, "nip": "10003", "nombre": "Pablo", "apellidos": "Ejemplo Ficticio",
    "rango": "agente", "funcion": null,
    "grupo": { "id": 5, "nombre": "Grupo 1" }
  }
}
```

`usuario` es un `UsuarioResumen` con su `grupo`, que puede ser `null`.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400 | `DATOS_INVALIDOS` | Falta un campo o `dispositivo` no es uno de los dos valores |
| 401 | `CREDENCIALES_INVALIDAS` | El NIP no existe, la contraseña no coincide **o** la persona está de baja en la plantilla |

Los tres casos dan la misma respuesta a propósito: si fueran distintos, cualquiera podría averiguar qué NIP existen.

## `GET /api/auth/yo`: quién ha entrado

Sirve para recuperar los datos al abrir la aplicación con un token guardado (Android). No envía nada.

**Responde `200`** con `debeCambiarContrasena` y `usuario`, iguales que en el login. Si el token ya no vale, `401 NO_AUTENTICADO`, y la aplicación vuelve a la pantalla de acceso.

## `POST /api/auth/contrasena`: cambiar la contraseña

**Envía**

```json
{ "contrasenaActual": "la-de-ahora", "contrasenaNueva": "otra-mas-larga" }
```

**Qué hace el servidor:** comprueba la actual, guarda el hash de la nueva, pone `debe_cambiar_contrasena` a falso y cierra las **demás** sesiones de esa persona. La que está usando sigue abierta.

**Responde `204`.**

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400 | `CONTRASENA_NO_VALIDA` | La nueva tiene menos de 8 caracteres, es igual a la actual u ocupa más de 72 bytes (el límite de BCrypt; una tilde o una ñ ocupa 2) |
| 403 | `CONTRASENA_ACTUAL_INCORRECTA` | La actual no es correcta |

## `POST /api/auth/logout`: salir

No envía nada. El servidor borra la fila de `sesion` y **responde `204`**. A partir de ahí ese token da `401`.

## Reglas

### Primer acceso
Mientras `debeCambiarContrasena` sea `true`, solo funcionan `contrasena`, `yo` y `logout`. Cualquier otra ruta responde `403 CAMBIO_CONTRASENA_REQUERIDO`. Se comprueba en un único sitio, el filtro que lee el token, para que nadie tenga que acordarse en cada controlador. En ese mismo filtro va la lista de rutas permitidas a `jefatura` (ver convenciones).

### Cuánto dura la sesión

| `dispositivo` | Dura | Al cerrar la aplicación |
|---|---|---|
| `escritorio` | 12 horas | Llama a `logout`. El token no se guarda en disco, porque los equipos se comparten |
| `android` | 90 días | El token se conserva, para no volver a entrar y recibir avisos |

La duración se fija al entrar y no se alarga con el uso.

### Cómo se guardan los secretos

| Qué | Cómo | Dónde |
|---|---|---|
| Contraseña | BCrypt (`BCryptPasswordEncoder`, de Spring Security) | `usuario.hash_contrasena` |
| Token | 32 bytes de `SecureRandom`; se guarda su SHA-256 | `sesion.token_hash` |

El token no usa BCrypt porque en cada petición hay que **buscar** la sesión por su hash, y BCrypt da un resultado distinto cada vez aunque el texto sea el mismo.

## En la pantalla

| Situación | Qué hace la aplicación |
|---|---|
| Login correcto y `debeCambiarContrasena: true` | Va directamente a cambiar la contraseña, sin poder saltárselo |
| Login correcto y `false` | Va a Inicio. Si el rango es `jefatura`, a Novedades |
| `401 CREDENCIALES_INVALIDAS` | No es una sesión caducada. Muestra «NIP o contraseña incorrectos», sin decir cuál de los dos |
| `401 NO_AUTENTICADO` en cualquier otra pantalla | Borra el token y vuelve al acceso |
| Sin conexión con el servidor | Avisa y deja reintentar. No es lo mismo que una contraseña mal puesta |

## Cómo comprobarlo

Necesita los usuarios de la #18. Para probar «otra ruta» vale cualquiera, como `/api/turnos`, aunque aún no esté programada: el filtro responde antes.

| Caso | Debe salir |
|---|---|
| 10003 con la contraseña de prueba | `200`, con `grupo` = Grupo 1 |
| 10003 con otra contraseña, y un NIP que no existe | La misma respuesta `401 CREDENCIALES_INVALIDAS` |
| 10042 entra y pide otra ruta | `403 CAMBIO_CONTRASENA_REQUERIDO` |
| 10042 cambia la contraseña y repite | Ya no sale ese `403` |
| 90001 (jefatura) pide una ruta que no es de bandejas | `403 SIN_PERMISO` |
| `logout` y después `yo` con el mismo token | `401 NO_AUTENTICADO` |
| Mirar la tabla `sesion` | Está el hash, no el token |
