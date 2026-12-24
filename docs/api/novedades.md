# Contrato de API: bandejas

| | |
|---|---|
| **Issues** | #20 Publicar, listar y leer · #47 Adjuntos |
| **Depende de** | #15 Login, #18 Datos ficticios. La #47, de #20 |
| **Tablas** | `publicacion`, `publicacion_grupo`, `etiqueta`, `adjunto` |
| **Lee antes** | [`convenciones.md`](convenciones.md). Si pides ayuda a una IA, pásale los dos y la issue |

El tablón de anuncios. Cualquiera publica, también jefatura, para todos o solo para algunos grupos. Una publicación **no se edita ni se borra**. Está en la aplicación de **escritorio**; en Android, solo para jefatura.

## Resumen de rutas

| Ruta | Para qué | Quién | Issue |
|---|---|---|---|
| `GET /api/etiquetas` | Lista de temas | Cualquiera, también jefatura | #20 |
| `GET /api/publicaciones` | Listar | Cualquiera, también jefatura | #20 |
| `GET /api/publicaciones/{id}` | Leer una | Quien puede verla | #20 |
| `POST /api/publicaciones` | Publicar | Cualquiera, también jefatura | #20; adjuntos, #47 |
| `GET /api/adjuntos/{id}` | Descargar un adjunto | Quien ve la publicación | #47 |

## `GET /api/etiquetas`: lista de temas

**Responde `200`** con `[ { "id": 1, "nombre": "Servicio" } ]`, por nombre. Las carga un guion: no hay ruta para crearlas.

## `GET /api/publicaciones`: listar

`GET /api/publicaciones?etiquetaId=1&pagina=0&tamano=20`

| Parámetro | Si no se indica | Qué hace |
|---|---|---|
| `etiquetaId` | Todas | Solo las de ese tema |
| `pagina` | `0` | La primera es la 0 |
| `tamano` | `20` | Cuántas por página |

**Responde `200`** con las que esa persona puede ver, primero la más reciente:

```json
{
  "contenido": [
    {
      "id": 40,
      "titulo": "Corte de calle",
      "autor": { "nip": "90003", "rango": "inspector" },
      "publicadaEn": "2027-01-04T09:00:00+01:00",
      "etiqueta": { "id": 1, "nombre": "Servicio" },
      "tieneAdjuntos": false
    }
  ],
  "pagina": 0,
  "totalPaginas": 1
}
```

`autor` solo lleva NIP y rango: es lo único que enseña la pantalla. `etiqueta` puede ser `null`. No lleva el texto: se pide al abrirla.

## `GET /api/publicaciones/{id}`: leer una

**Responde `200`** con lo anterior y tres campos más:

| Campo | Qué es |
|---|---|
| `texto` | El contenido. Vacío si solo tiene adjuntos |
| `grupos` | Lista de `Grupo` a los que va dirigida. Vacía si es para todos |
| `adjuntos` | `[ { "id": 3, "nombre": "plano.pdf", "tipoMime": "application/pdf" } ]` |

`404 NO_ENCONTRADO` si no existe **o no puede verla**.

## `POST /api/publicaciones`: publicar

**Envía**

```json
{ "titulo": "Corte de calle", "texto": "Texto de ejemplo", "etiquetaId": 1, "grupoIds": [5, 6] }
```

| Campo | Obligatorio | Qué es |
|---|---|---|
| `titulo` | Sí | |
| `texto` | Sí, salvo que lleve adjuntos | |
| `etiquetaId` | No | Una como mucho |
| `grupoIds` | No | Vacía o sin enviar: la ven todos |

El autor es quien tiene la sesión y la fecha la pone el servidor.

**Responde `201`** con el detalle. La pantalla vuelve a la primera página, sin filtro, para que se vea.

| Estado | `codigo` | Cuándo |
|---|---|---|
| 400 | `DATOS_INVALIDOS` | Sin título, o la etiqueta o un grupo no existen |
| 400 | `SIN_CONTENIDO` | Ni texto ni adjuntos |
| 409 | `GRUPO_INACTIVO` | Va dirigida a un grupo desactivado |

### Con adjuntos (#47)
La misma ruta acepta también `multipart/form-data`, con dos partes: `datos`, el JSON de arriba, y `archivos`, uno o varios. Se guarda todo junto o nada.

`400 ARCHIVO_NO_VALIDO` si alguno no es JPEG, PNG o PDF, está vacío o pasa de 10 MB. Entre todos, el máximo es el de `max-request-size` en `application.yaml` (12 MB).

## `GET /api/adjuntos/{id}`: descargar

Devuelve el archivo, con su `Content-Type` y su nombre. Antes comprueba que esa persona pueda ver la publicación; si no, `404`. Sin esa comprobación, bastaría con probar números para descargar documentos de otros grupos.

## Reglas

### Quién ve una publicación
Basta con cumplir una de las tres:

1. No tiene grupos: es para todos.
2. Va dirigida al **grupo activo de hoy** de quien pregunta. Si está trasladado, ve la del destino y no la del suyo.
3. La ha publicado.

Es la misma regla para la lista, el detalle y los adjuntos: escríbela una sola vez.

### Filtrar en la consulta, no después
El filtro va en el `WHERE`. Si pides 20 y quitas en Java las que no puede ver, salen páginas incompletas.

## En la pantalla

| Situación | Qué hace la aplicación |
|---|---|
| Lista vacía | «No hay publicaciones», no una pantalla en blanco |
| Al publicar | Muestra a quién irá («Todos» o los grupos) y avisa de que no se podrá borrar |
| Es Android | La opción solo aparece para jefatura |
| Botón **+**, abajo a la derecha | Abre el formulario para publicar. Solo está en la lista |
| Falla al publicar | Se queda en el formulario, con el error y lo escrito |

No hay «sin leer»: la base no guarda qué ha leído cada uno.

## Cómo comprobarlo

Hay dos publicaciones de prueba: «Calendario de formación de enero», para todos, y «Cambio de vehículo patrulla», para los grupos 1 y 2.

| Caso | Debe salir |
|---|---|
| 10004 (grupo 1) lista | Las dos |
| 10018 (grupo 3) lista | Solo la primera |
| 10018 pide el detalle de la segunda por su `id` | `404 NO_ENCONTRADO` |
| 10018 pide el adjunto de la segunda | `404 NO_ENCONTRADO` |
| 90001 (jefatura) publica para todos | `201`, y la ve 10018 |
| 90001 publica solo para el Grupo 1 | La ven el Grupo 1 y quien la publicó |
| Publicar sin título | `400 DATOS_INVALIDOS` |
| Filtrar por la etiqueta «Formación» | Solo la primera |
