package es.ucam.clubpadel.ui.club.efectos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Vibración corta cuando [disparo] cambia a un valor nuevo (al recoger: lo cobrado; al
 * mejorar: el número de subidas de nivel). Con `null` o 0 no vibra, así no lo hace al abrir
 * la pantalla.
 *
 * Usa `LocalHapticFeedback`, la respuesta táctil del sistema (la misma de los teclados): no
 * necesita el permiso `VIBRATE` y respeta el ajuste "Respuesta táctil" del móvil. No depende
 * de las animaciones del sistema, que no tienen que ver con vibrar; solo de [Efectos.ACTIVOS].
 */
@Composable
fun VibracionCorta(disparo: Any?) {
    val haptica = LocalHapticFeedback.current
    LaunchedEffect(disparo) {
        if (Efectos.ACTIVOS && disparo != null && disparo != 0) {
            haptica.performHapticFeedback(HapticFeedbackType.Confirm)
        }
    }
}
