# Contrato de API: avisos, correo y notificaciones

| | |
|---|---|
| **Issues** | #42 Avisos en la app y por correo · #50 Notificación push |
| **Depende de** | #34 Mínimo de 5 |
| **Tablas** | Lee `jornada`, `ausencia` y `solicitud`. Usa `usuario.correo` y `sesion.token_push` |
| **Lee antes** | [`convenciones.md`](convenciones.md). Si pides ayuda a una IA, pásale los dos y la issue |

Los avisos **no se guardan: se calculan** cada vez que se piden. Si un turno está corto, hay aviso; cuando se cubre, desaparece solo. No hay tabla de avisos ni marca de «leído».

Hay tres canales:

| Canal | Para qué | Quién lo recibe |
|---|---|---|
| Lista en la aplicación (#42) | Todo | Según el tipo |
| Correo (#42) | Turno bajo mínimo, bajas y solicitudes por revisar | Oficial e inspector. **No** el intendente |
| Push en Android (#50) | Solo turno bajo mínimo | Oficial e inspector |

## `GET /api/avisos`: lista de avisos

No envía nada. **Responde `200`** con los que le corresponden a quien pregunta, por fecha. A quien no le toca ninguno, una lista vacía.

```json
[
  { "tipo": "turno_bajo_minimo", "fecha": "2027-01-13", "turnoId": 1, "grupoId": 8, "efectivos": 4 },
  { "tipo": "turno_en_riesgo", "fecha": "2027-02-01", "turnoId": 1, "grupoId": 5, "efectivos": 5, "conAvisoSinPreaviso": true },
  { "tipo": "baja_medica", "solicitudId": 21,
    "persona": { "id": 40, "nip": "10031", "nombre": "Lucía", "apellidos": "Ejemplo Ficticio", "rango": "agente", "funcion": null },
    "fechaInicio": "2026-12-18", "fechaFin": null }
]
```

| `tipo` | Cuándo sale | Quién lo ve | Campos |
|---|---|---|---|
| `turno_bajo_minimo` | De hoy en adelante, un turno de un grupo de calle tiene menos de 5 efectivos | Oficial de ese grupo, inspector, intendente | `fecha`, `turnoId`, `grupoId`, `efectivos` |
| `turno_en_riesgo` | Tiene justo 5 | Inspector, intendente | Los mismos y `conAvisoSinPreaviso` |
| `baja_medica` | Baja aprobada y sin terminar | Inspector | `solicitudId`, `persona`, `fechaInicio`, `fechaFin` |
| `permiso` | Permiso de derecho aprobado y sin terminar | Inspector | Los mismos |
| `solicitud_por_revisar` | Está esperando su revisión | Quien la tiene que revisar | Los mismos |
| `solicitud_anulada` | Se anuló en los últimos 7 días | Quien la revisó; si era un permiso de derecho o una baja, el inspector | Los mismos |

- `efectivos` se cuenta como en el mínimo de 5 de [`solicitudes.md`](solicitudes.md), pero **sin restar las pendientes**: aquí interesa lo que ya es seguro.
- `conAvisoSinPreaviso` es `true` si alguno de los que trabajan ese turno tiene esa marca. **Nunca se dice quién.**
- `solicitud_por_revisar` sale de la misma consulta que `GET /api/solicitudes/pendientes`: reutilízala.

## Correo (#42)

Lo envía el servidor, sin ruta. Se manda en tres casos: un turno pasa a menos de 5, se registra una baja médica o una solicitud queda pendiente de esa persona.

- Destinatarios: el oficial del grupo y los inspectores, si tienen correo. 
- Quien no tiene correo no lo recibe y no es un error: lo verá en la aplicación.
- **Sin datos de salud:** «Hay una ausencia nueva en el Grupo 5», no «Lucía está de baja médica». Ni el nombre ni el motivo: el correo sale de la aplicación y lo puede leer cualquiera.
- **Si el envío falla, la solicitud se guarda igual.** Envíalo después de confirmar la transacción (`@TransactionalEventListener`, que actúa tras el `commit`) y registra el fallo.

Qué servidor de correo se usa se decide en el despliegue. Para desarrollar, escribe el correo en el registro en vez de enviarlo.

## `PUT /api/yo/token-push`: registrar el móvil (#50)

**Envía** `{ "token": "el-que-da-el-servicio-de-notificaciones" }` y **responde `204`**. Se guarda en la sesión actual: al cerrarla, desaparece y no llegan más avisos.

El mensaje no lleva nombres: «El Grupo 4 está bajo mínimo el 13 de enero por la mañana».

## Cuándo se dispara

El correo y el push se envían al **pasar** de 5 o más a menos de 5, no cada vez que se recalcula. Compara los efectivos antes y después de la operación que los cambia: registrar una baja o un permiso, retirar una cobertura, trasladar o dar de baja a alguien.

## En la pantalla

| Situación | Qué hace la aplicación |
|---|---|
| `turno_bajo_minimo` | Destacado; lleva a buscar voluntarios ([`coberturas.md`](coberturas.md)) |
| `solicitud_por_revisar` | Lleva al detalle de la solicitud |
| Lista vacía | «No hay avisos» |

## Cómo comprobarlo

| Caso | Debe salir |
|---|---|
| 90003 (inspector) pide avisos | `turno_en_riesgo` del Grupo 1 por la mañana, del 1 al 7 de febrero de 2027, y la baja de 10031 |
| 90002 (intendente) pide avisos | El turno en riesgo, pero no la baja |
| 10003 (agente) pide avisos | `[]` |
| Un agente del Grupo 1 comunica una baja para el 2 de febrero | Aparece `turno_bajo_minimo` con 4 efectivos, también para el oficial 10001 |
| 90001 (jefatura) pide avisos | `403 SIN_PERMISO` |
| Se apaga el servidor de correo y se comunica una baja | `201`, y el fallo queda en el registro |
