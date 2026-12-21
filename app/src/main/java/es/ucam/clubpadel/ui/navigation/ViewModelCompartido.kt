package es.ucam.clubpadel.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController

/**
 * Devuelve un ViewModel compartido por todas las pantallas del grafo del juego.
 *
 * `hiltViewModel()` normal crea un ViewModel por pantalla, que desaparece al salir de ella.
 * Aquí se pide a la entrada del `GrafoJuego` en la pila: Inicio, Club, Detalle, Estadísticas y Perfil
 * reciben la misma instancia de `ClubViewModel`, que se crea una vez y lee Firestore una vez.
 * Se destruye al salir del grafo, por ejemplo al cerrar sesión.
 *
 * Uso, dentro de un `composable<...> { entrada -> }` del grafo del juego:
 * ```
 * val clubViewModel: ClubViewModel = entrada.viewModelDelGrafoJuego(navController)
 * ```
 */
@Composable
inline fun <reified VM : ViewModel> NavBackStackEntry.viewModelDelGrafoJuego(
    navController: NavHostController,
): VM {
    val entradaDelGrafo = remember(this) {
        navController.getBackStackEntry<Rutas.GrafoJuego>()
    }
    return hiltViewModel(entradaDelGrafo)
}
