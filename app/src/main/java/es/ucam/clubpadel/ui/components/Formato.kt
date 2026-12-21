package es.ucam.clubpadel.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import es.ucam.clubpadel.R
import java.text.NumberFormat

/**
 * Escribe una cantidad de monedas con separador de miles según el idioma del móvil:
 * `140400` → "140.400" en español de España y "140,400" en inglés.
 *
 * Es formato de presentación, así que vive en la capa de interfaz: el ViewModel trabaja con
 * números (`Long`) y la pantalla decide cómo se escriben. `NumberFormat.getIntegerInstance()`
 * usa el idioma actual del dispositivo (`Locale.getDefault()`): nunca hay un separador fijo.
 */
fun Long.comoMonedas(): String = NumberFormat.getIntegerInstance().format(this)

/**
 * Cualquier otro número entero que pueda pasar de mil (visitantes, jugadores), con el mismo
 * separador de miles que las monedas. Se pasa a los textos como `%1$s`: `%d` no pone separador.
 */
fun Int.conMiles(): String = toLong().comoMonedas()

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
        resto == 0 -> stringResource(R.string.tiempo_horas, horas.conMiles())
        else -> stringResource(R.string.tiempo_horas_minutos, horas.conMiles(), resto)
    }
}
