package com.trestristestriggers.gestionpla.ui.bandejas

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.trestristestriggers.gestionpla.bandejas.Autor
import com.trestristestriggers.gestionpla.bandejas.Etiqueta
import com.trestristestriggers.gestionpla.bandejas.PublicacionResumen
import com.trestristestriggers.gestionpla.ui.componentes.Boton
import com.trestristestriggers.gestionpla.ui.componentes.ElementoLista
import com.trestristestriggers.gestionpla.ui.componentes.Icono
import com.trestristestriggers.gestionpla.ui.componentes.PlIcono
import com.trestristestriggers.gestionpla.ui.componentes.TamanoBoton
import com.trestristestriggers.gestionpla.ui.componentes.TipoBoton
import com.trestristestriggers.gestionpla.ui.tema.PlTema

@Composable
fun ListaPublicaciones(
    etiquetas: List<Etiqueta>,
    etiquetaId: Long?,
    publicaciones: List<PublicacionResumen>,
    pagina: Int,
    totalPaginas: Int,
    cargando: Boolean,
    onFiltrar: (Long?) -> Unit,
    onPagina: (Int) -> Unit,
    onAbrir: (Long) -> Unit,
    onNueva: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            FlowRow(
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BotonFiltro("Todas", etiquetaId == null) { onFiltrar(null) }
                etiquetas.forEach { etiqueta ->
                    BotonFiltro(etiqueta.nombre, etiquetaId == etiqueta.id) { onFiltrar(etiqueta.id) }
                }
            }
            when {
                cargando -> Centrado { CircularProgressIndicator(color = PlTema.colores.accentGold) }
                publicaciones.isEmpty() -> Centrado {
                    Text(
                        "No hay publicaciones",
                        style = PlTema.tipografia.cuerpo,
                        color = PlTema.colores.textSecondary,
                    )
                }
                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(340.dp),
                    // El hueco de abajo evita que el botón + tape la última tarjeta
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(publicaciones, key = { it.id }) { publicacion ->
                        ElementoLista(
                            titulo = publicacion.titulo,
                            subtitulo = textoAutor(publicacion.autor, publicacion.publicadaEn),
                            onClick = { onAbrir(publicacion.id) },
                            icono = null,
                            insignia = publicacion.etiqueta?.nombre,
                        )
                    }
                    if (totalPaginas > 1) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Paginas(pagina, totalPaginas, onPagina)
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = onNueva,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .border(2.dp, PlTema.colores.accentGold, CircleShape),
            shape = CircleShape,
            containerColor = PlTema.colores.primary,
        ) {
            Icono(PlIcono.Mas, "Nueva publicación", tinte = PlTema.colores.textOnBrand)
        }
    }
}

@Composable
internal fun BotonFiltro(texto: String, elegido: Boolean, onClick: () -> Unit) {
    Boton(
        texto = texto,
        onClick = onClick,
        tipo = if (elegido) TipoBoton.Primario else TipoBoton.Secundario,
        tamano = TamanoBoton.Pequeno,
    )
}

@Composable
private fun Paginas(pagina: Int, totalPaginas: Int, onPagina: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Boton(
            texto = "Anterior",
            onClick = { onPagina(pagina - 1) },
            tipo = TipoBoton.Secundario,
            tamano = TamanoBoton.Pequeno,
            habilitado = pagina > 0,
        )
        Text(
            "Página ${pagina + 1} de $totalPaginas",
            style = PlTema.tipografia.cuerpoPequeno,
            color = PlTema.colores.textPrimary,
        )
        Boton(
            texto = "Siguiente",
            onClick = { onPagina(pagina + 1) },
            tipo = TipoBoton.Secundario,
            tamano = TamanoBoton.Pequeno,
            habilitado = pagina < totalPaginas - 1,
        )
    }
}

@Composable
private fun Centrado(contenido: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { contenido() }
}

// "2026-12-21T09:30:00+01:00" -> "Inspector · 90003 · 21/12/2026 09:30"
internal fun textoAutor(autor: Autor, publicadaEn: String): String {
    val fecha = publicadaEn.take(10).split("-").reversed().joinToString("/")
    val hora = publicadaEn.substring(11, 16)
    return "${autor.rango.texto} · ${autor.nip} · $fecha $hora"
}