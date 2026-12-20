package es.ucam.clubpadel.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight

/**
 * Tipografía de la app: la de Material 3 con los títulos en negrita, para que las cifras
 * del juego (dinero, caja) destaquen. Se usa la fuente del sistema: no se añaden fuentes.
 */
private val Base = Typography()

internal val Tipografia = Typography(
    displaySmall = Base.displaySmall.copy(fontWeight = FontWeight.Bold),
    headlineLarge = Base.headlineLarge.copy(fontWeight = FontWeight.Bold),
    headlineMedium = Base.headlineMedium.copy(fontWeight = FontWeight.Bold),
    headlineSmall = Base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
)
