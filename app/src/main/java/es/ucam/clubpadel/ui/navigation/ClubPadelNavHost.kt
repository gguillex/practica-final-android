package es.ucam.clubpadel.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import es.ucam.clubpadel.ui.auth.LoginRoute
import es.ucam.clubpadel.ui.auth.RegistroRoute
import es.ucam.clubpadel.ui.club.ClubRoute
import es.ucam.clubpadel.ui.club.ClubViewModel
import es.ucam.clubpadel.ui.club.DetalleRoute
import es.ucam.clubpadel.ui.club.InicioRoute
import es.ucam.clubpadel.ui.estadisticas.EstadisticasRoute
import es.ucam.clubpadel.ui.perfil.PerfilRoute
import es.ucam.clubpadel.ui.ranking.RankingRoute

/**
 * Grafo de navegación de la app: 8 destinos en dos grafos anidados.
 *
 * - `GrafoAuth`: Login y Registro.
 * - `GrafoJuego`: Inicio, Club, Detalle, Estadísticas, Ranking y Perfil.
 *
 * Las pantallas no reciben el `NavController`: solo lambdas como `onZonaClick`. Así cada
 * pantalla se puede previsualizar y probar sin navegación, y toda la lógica de la pila
 * de navegación está en este archivo.
 *
 * @param destinoInicial grafo por el que se empieza: `GrafoJuego` si Firebase recuerda la sesión (HU-02).
 * @param anchoVentana clase de ancho de la ventana (HU-17): en Expanded, Inicio enseña lista y detalle a la vez (HU-18).
 */
@Composable
fun ClubPadelNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    destinoInicial: Any = Rutas.GrafoAuth,
    anchoVentana: AnchoVentana = AnchoVentana.COMPACT,
) {
    NavHost(
        navController = navController,
        startDestination = destinoInicial,
        modifier = modifier,
    ) {
        grafoAuth(navController)
        grafoJuego(navController, listaYDetalle = anchoVentana == AnchoVentana.EXPANDED)
    }
}

private fun NavGraphBuilder.grafoAuth(navController: NavHostController) {
    navigation<Rutas.GrafoAuth>(startDestination = Rutas.Login) {
        composable<Rutas.Login> {
            LoginRoute(
                onSesionIniciada = { navController.entrarEnElJuego() },
                onIrARegistro = { navController.navigate(Rutas.Registro) },
            )
        }
        composable<Rutas.Registro> {
            RegistroRoute(
                onRegistroCompletado = { navController.entrarEnElJuego() },
                onVolverALogin = { navController.popBackStack() },
            )
        }
    }
}

private fun NavGraphBuilder.grafoJuego(navController: NavHostController, listaYDetalle: Boolean) {
    navigation<Rutas.GrafoJuego>(startDestination = Rutas.Inicio) {
        composable<Rutas.Inicio> { entrada ->
            InicioRoute(
                viewModel = entrada.viewModelDelGrafoJuego<ClubViewModel>(navController),
                onEntrarAlClub = { navController.navigate(Rutas.Club) },
                onZonaClick = { zonaId -> navController.navigate(Rutas.Detalle(zonaId)) },
                listaYDetalle = listaYDetalle,
            )
        }
        composable<Rutas.Club> { entrada ->
            ClubRoute(
                viewModel = entrada.viewModelDelGrafoJuego<ClubViewModel>(navController),
                onVolverAInicio = { navController.popBackStack() },
                onVerDetalle = { zonaId -> navController.navigate(Rutas.Detalle(zonaId)) },
            )
        }
        composable<Rutas.Detalle> { entrada ->
            // El parámetro llega dentro de la propia ruta: toRoute() la reconstruye con sus valores.
            val detalle: Rutas.Detalle = entrada.toRoute()
            DetalleRoute(
                viewModel = entrada.viewModelDelGrafoJuego<ClubViewModel>(navController),
                zonaId = detalle.zonaId,
                onVolver = { navController.popBackStack() },
            )
        }
        composable<Rutas.Estadisticas> {
            EstadisticasRoute(onVerRanking = { navController.navigate(Rutas.Ranking) })
        }
        composable<Rutas.Ranking> {
            RankingRoute(onVolver = { navController.popBackStack() })
        }
        composable<Rutas.Perfil> { entrada ->
            PerfilRoute(
                clubViewModel = entrada.viewModelDelGrafoJuego<ClubViewModel>(navController),
                onSesionCerrada = { navController.salirDelJuego() },
            )
        }
    }
}

/**
 * Tras iniciar sesión o registrarse: entra en el juego y saca de la pila todo el grafo de
 * autenticación, para que Atrás no vuelva al login.
 */
private fun NavHostController.entrarEnElJuego() {
    navigate(Rutas.GrafoJuego) {
        popUpTo<Rutas.GrafoAuth> { inclusive = true }
    }
}

/**
 * Tras cerrar sesión: vuelve al login y saca de la pila todo el grafo del juego, para que
 * Atrás no devuelva a pantallas de la sesión anterior.
 */
private fun NavHostController.salirDelJuego() {
    navigate(Rutas.GrafoAuth) {
        popUpTo<Rutas.GrafoJuego> { inclusive = true }
    }
}

/**
 * Navega a un destino de la barra inferior sin apilar copias: deja Inicio en la base de la
 * pila y guarda y restaura el estado de cada pestaña al cambiar entre ellas.
 */
fun NavHostController.navegarADestinoPrincipal(destino: DestinoPrincipal) {
    navigate(destino.ruta) {
        popUpTo<Rutas.Inicio> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
