package es.ucam.clubpadel.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import es.ucam.clubpadel.R

/**
 * Destinos de la barra de navegación inferior.
 *
 * Login, Registro, Club, Detalle y Ranking quedan fuera de la barra: el Club tiene su propio
 * botón para volver a Inicio, el Detalle se abre desde la lista de zonas y el Ranking, desde
 * Estadísticas.
 */
enum class DestinoPrincipal(
    val ruta: Any,
    @param:StringRes val etiqueta: Int,
    @param:DrawableRes val icono: Int,
) {
    INICIO(Rutas.Inicio, R.string.nav_inicio, R.drawable.ic_nav_inicio),
    ESTADISTICAS(Rutas.Estadisticas, R.string.nav_estadisticas, R.drawable.ic_nav_estadisticas),
    PERFIL(Rutas.Perfil, R.string.nav_perfil, R.drawable.ic_nav_perfil),
}
