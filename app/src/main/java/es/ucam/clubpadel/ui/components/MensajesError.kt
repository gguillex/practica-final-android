package es.ucam.clubpadel.ui.components

import androidx.annotation.StringRes
import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.repository.ErrorClub

/**
 * Texto de `strings.xml` que explica al jugador un error del club.
 *
 * Lo usan todos los ViewModels del juego (`ClubViewModel`, `EstadisticasViewModel`, `RankingViewModel`), así que el
 * mismo error se explica igual en todas las pantallas. Solo devuelve un id de recurso: el
 * ViewModel no necesita `Context` y la pantalla convierte el id en texto.
 */
@StringRes
fun mensajeDeErrorClub(error: Throwable): Int = when (error) {
    is ErrorClub.SinConexion -> R.string.error_sin_conexion
    is ErrorClub.ClubNoEncontrado -> R.string.error_club_no_encontrado
    is ErrorClub.SinSesion -> R.string.error_sin_sesion
    is ErrorClub.SaldoInsuficiente -> R.string.error_saldo_insuficiente
    is ErrorClub.ZonaNoEncontrada -> R.string.error_zona_no_encontrada
    else -> R.string.error_desconocido
}
