package es.ucam.clubpadel.ui.navigation

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Clase de ancho de la ventana (HU-17, HU-18), con los umbrales de las guías de Material 3:
 * - **Compact**, menos de 600 dp: móvil en vertical → barra de navegación inferior.
 * - **Medium**, de 600 a 839 dp: tablet en vertical o móvil plegable → rail lateral.
 * - **Expanded**, 840 dp o más: tablet en horizontal → rail y lista con detalle a la vez.
 *
 * Se calcula con el ancho que da `BoxWithConstraints`, así que cambia sola al girar la pantalla
 * o al redimensionar la ventana (multiventana). No hace falta ninguna librería adaptativa.
 */
enum class AnchoVentana {
    COMPACT,
    MEDIUM,
    EXPANDED,
    ;

    companion object {
        private val LIMITE_MEDIUM = 600.dp
        private val LIMITE_EXPANDED = 840.dp

        fun de(ancho: Dp): AnchoVentana = when {
            ancho < LIMITE_MEDIUM -> COMPACT
            ancho < LIMITE_EXPANDED -> MEDIUM
            else -> EXPANDED
        }
    }
}
