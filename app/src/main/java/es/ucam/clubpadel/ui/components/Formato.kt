package es.ucam.clubpadel.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import es.ucam.clubpadel.R
import java.text.NumberFormat

/**
 * Escribe una cantidad de monedas con separador de miles según el idioma del móvil:
 * `12345` → "12.345" en español.
 *
 * Es formato de presentación, así que vive en la capa de interfaz: el ViewModel trabaja con
 * números (`Long`) y la pantalla decide cómo se escriben.
 */
fun Long.comoMonedas(): String = NumberFormat.getIntegerInstance().format(this)

/**
 * Tiempo que falta para algo, redondeado hacia arriba a minutos: "30 min", "2 h", "1 h 15 min".
 * Nunca dice "0 min": si queda menos de un minuto, dice "1 min".
 */
@Composable
fun tiempoRestante(segundos: Long): String {
    val minutos = ((segundos + 59) / 60).coerceAtLeast(1)
    val horas = (minutos / 60).toInt()
    val resto = (minutos % 60).toInt()
    return when {
        horas == 0 -> stringResource(R.string.tiempo_minutos, resto)
        resto == 0 -> stringResource(R.string.tiempo_horas, horas)
        else -> stringResource(R.string.tiempo_horas_minutos, horas, resto)
    }
}
