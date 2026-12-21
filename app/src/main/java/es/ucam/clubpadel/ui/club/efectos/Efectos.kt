package es.ucam.clubpadel.ui.club.efectos

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Interruptor de los efectos de juego (rebote al mejorar, monedas que vuelan, palpito de la
 * caja llena…). Con [ACTIVOS] a `false` el juego se ve como antes de añadirlos: sirve para
 * comparar en la defensa o para apagarlos si dieran problemas.
 *
 * Todos los efectos son composables que **no bloquean la interfaz**: no tienen `clickable`
 * (los toques pasan a lo que hay debajo), se animan con `graphicsLayer` o en la fase de dibujo
 * y no esperan a nada para que el juego siga.
 */
object Efectos {
    const val ACTIVOS = true

    /**
     * Las animaciones del sistema están encendidas. Si la escala de duración de animaciones es 0
     * ("Quitar animaciones" en Accesibilidad o "Escala de duración" desactivada en Opciones
     * de desarrollador), el usuario no quiere movimiento en pantalla.
     */
    fun animacionesDelSistema(contexto: Context): Boolean =
        Settings.Global.getFloat(contexto.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
}

/**
 * Si los efectos se ven: la constante [Efectos.ACTIVOS] y las animaciones del sistema.
 * El ajuste se lee una vez por pantalla (`remember`), no en cada fotograma.
 */
@Composable
fun rememberEfectosActivos(): Boolean {
    val contexto = LocalContext.current
    return remember(contexto) { Efectos.ACTIVOS && Efectos.animacionesDelSistema(contexto) }
}
