# Contrato API: novedades

**Estado:** borrador para acordar. Tablas: `publicacion`, `publicacion_grupo`, `etiqueta`, `adjunto`.

## `GET /api/etiquetas`
`200` `[ { "id": 1, "nombre": "Ordenes de servicio" } ]`. Los nombres definitivos los da la Policía.

## `GET /api/publicaciones?etiquetaId=&pagina=0&tamano=20`
Las más recientes primero. Se ven las que no tienen grupos destinatarios las dirigidas al grupo activo hoy de quien pregunta y las que ha publicado uno mismo.
```json
{ "contenido": [ { "id": 40, "titulo": "Corte de calle", "autor": { "…": "UsuarioResumen" },
    "publicadaEn": "2027-01-04T09:00:00+01:00", "etiqueta": { "id": 1, "nombre": "Ordenes de servicio" },
    "tieneAdjuntos": false } ],
  "pagina": 0, "totalPaginas": 1 }
```

## `GET /api/publicaciones/{id}`
Lo anterior más `texto`, `grupos` (lista de `Grupo`, vacía si es para todos) y `adjuntos` `[ { "id": 3, "nombre": "plano.pdf", "tipoMime": "application/pdf" } ]`. `404` si no es visible.

## `POST /api/publicaciones`
Puede publicar cualquier usuario, también jefatura.
```json
{ "titulo": "Corte de calle", "texto": "Texto de ejemplo", "etiquetaId": 1, "grupoIds": [] }
```
`201` con el detalle. `titulo` obligatorio; `etiquetaId` opcional. `400 SIN_CONTENIDO` si no hay texto ni adjuntos. `409 GRUPO_INACTIVO`.

No se puede editar ni borrar.

## Adjuntos (issue aparte)
- `POST /api/publicaciones` pasa a aceptar `multipart/form-data`: parte `datos` (el JSON) y partes `archivos`.
- Solo JPEG, PNG y PDF, hasta 10 MB cada uno: `400 ARCHIVO_NO_VALIDO`.
- `GET /api/adjuntos/{id}` descarga. Comprueba que la publicación sea visible.

## Alcance
- **Solo escritorio**: Android no muestra las bandejas.
- Sin contadores de «sin leer»: la base no guarda qué ha leído cada uno.
- Las etiquetas se cargan con un guion; no hay ruta para crearlas.
