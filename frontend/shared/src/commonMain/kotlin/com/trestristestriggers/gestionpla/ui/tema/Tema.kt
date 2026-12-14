package com.trestristestriggers.gestionpla.ui.tema

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LocalColores = staticCompositionLocalOf { ColoresDia }
val LocalTipografia = staticCompositionLocalOf { tipografia() }
val LocalTamanoLetra = staticCompositionLocalOf { TamanoLetra.Normal }
val LocalModoNoche = staticCompositionLocalOf { false }

object PlTema {
    val colores: Colores
        @Composable @ReadOnlyComposable get() = LocalColores.current

    val tipografia: Tipografia
        @Composable @ReadOnlyComposable get() = LocalTipografia.current

    val tamanoLetra: TamanoLetra
        @Composable @ReadOnlyComposable get() = LocalTamanoLetra.current

    val modoNoche: Boolean
        @Composable @ReadOnlyComposable get() = LocalModoNoche.current
}

@Composable
fun PoliciaLocalTema(
    modoNoche: Boolean = isSystemInDarkTheme(),
    tamanoLetra: TamanoLetra = TamanoLetra.Normal,
    familia: FontFamily = FontFamily.Default,
    content: @Composable () -> Unit,
) {
    val colores = if (modoNoche) ColoresNoche else ColoresDia
    val tipos = remember(tamanoLetra, familia) { tipografia(tamanoLetra, familia) }
    val esquemaMaterial = remember(colores, modoNoche) { colores.aEsquemaMaterial(modoNoche) }

    CompositionLocalProvider(
        LocalColores provides colores,
        LocalTipografia provides tipos,
        LocalTamanoLetra provides tamanoLetra,
        LocalModoNoche provides modoNoche,
    ) {
        MaterialTheme(colorScheme = esquemaMaterial, content = content)
    }
}

private val EsquemaClaro = lightColorScheme(
    primary = AzulPrimario,
    onPrimary = Blanco,
    primaryContainer = AzulNavegacion,
    onPrimaryContainer = Blanco,
    secondary = DoradoAcento,
    onSecondary = AzulNavegacion,
    background = FondoContenido,
    onBackground = TextoSobreSuperficie,
    surface = Superficie,
    onSurface = TextoSobreSuperficie
)

private fun Colores.aEsquemaMaterial(oscuro: Boolean) = if (oscuro) {
    darkColorScheme(
        primary = primary,
        onPrimary = textOnBrand,
        secondary = accentGold,
        onSecondary = brandNavy,
        background = backgroundContent,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = backgroundSubtle,
        onSurfaceVariant = textSecondary,
        outline = borderStrong,
        outlineVariant = border,
        error = error,
        errorContainer = errorSurface,
    )
} else {
    lightColorScheme(
        primary = primary,
        onPrimary = textOnBrand,
        secondary = accentGold,
        onSecondary = brandNavy,
        background = backgroundContent,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = backgroundSubtle,
        onSurfaceVariant = textSecondary,
        outline = borderStrong,
        outlineVariant = border,
        error = error,
        errorContainer = errorSurface,
    )
}

@Composable
fun TemaGestionPla(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaClaro,
        content = contenido
    )
}

@Composable
internal fun VistaPrevia(
    modoNoche: Boolean = false,
    tamanoLetra: TamanoLetra = TamanoLetra.Normal,
    modifier: Modifier = Modifier,
    relleno: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    PoliciaLocalTema(modoNoche = modoNoche, tamanoLetra = tamanoLetra) {
        Column(
            modifier = modifier
                .background(PlTema.colores.backgroundContent)
                .padding(relleno),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
internal fun Rotulo(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        modifier = modifier,
        style = PlTema.tipografia.detalle,
        color = PlTema.colores.textSecondary,
    )
}
