package es.ucam.clubpadel.ui.components

import java.text.NumberFormat

/**
 * Escribe una cantidad de monedas con separador de miles según el idioma del móvil:
 * `12345` → "12.345" en español.
 *
 * Es formato de presentación, así que vive en la capa de interfaz: el ViewModel trabaja con
 * números (`Long`) y la pantalla decide cómo se escriben.
 */
fun Long.comoMonedas(): String = NumberFormat.getIntegerInstance().format(this)
