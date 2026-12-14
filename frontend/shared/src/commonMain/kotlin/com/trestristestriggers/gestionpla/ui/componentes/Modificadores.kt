package com.trestristestriggers.gestionpla.ui.componentes

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

internal fun Modifier.bordes(
    color: Color,
    inicio: Dp = 0.dp,
    arriba: Dp = 0.dp,
    fin: Dp = 0.dp,
    abajo: Dp = 0.dp,
): Modifier = this
    .drawWithContent {
        drawContent()
        val l = inicio.toPx()
        val t = arriba.toPx()
        val r = fin.toPx()
        val b = abajo.toPx()
        if (t > 0f) drawRect(color, Offset.Zero, Size(size.width, t))
        if (b > 0f) drawRect(color, Offset(0f, size.height - b), Size(size.width, b))
        if (l > 0f) drawRect(color, Offset.Zero, Size(l, size.height))
        if (r > 0f) drawRect(color, Offset(size.width - r, 0f), Size(r, size.height))
    }
    .padding(start = inicio, top = arriba, end = fin, bottom = abajo)

internal fun Modifier.sombra(
    forma: Shape,
    color: Color,
    desenfoque: Dp,
    x: Dp = 0.dp,
    y: Dp = 0.dp,
    extension: Dp = 0.dp,
): Modifier = dropShadow(
    shape = forma,
    shadow = Shadow(
        radius = desenfoque,
        color = color,
        spread = extension,
        offset = DpOffset(x, y),
    ),
)

internal fun Modifier.sombraTarjeta(forma: Shape) =
    sombra(forma, Color(0x140B1F3A), desenfoque = 14.dp, y = 4.dp)
