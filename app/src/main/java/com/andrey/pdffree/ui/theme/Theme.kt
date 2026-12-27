package com.andrey.pdffree.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaClaro = lightColorScheme(
    primary = VermelhoMarca,
    onPrimary = Color.White,
    primaryContainer = VermelhoClaro,
    onPrimaryContainer = VermelhoEscuro,
    secondary = AzulMarca,
    onSecondary = Color.White
)

private val EsquemaEscuro = darkColorScheme(
    primary = VermelhoClaro,
    onPrimary = VermelhoEscuro,
    primaryContainer = VermelhoEscuro,
    onPrimaryContainer = VermelhoClaro,
    secondary = AzulMarca
)

/**
 * Tema do app. Usamos as cores da marca em vez das cores dinâmicas do Android,
 * para o app ficar com a identidade do ícone em qualquer celular.
 */
@Composable
fun PdfFreeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaEscuro else EsquemaClaro,
        typography = Typography,
        content = content
    )
}