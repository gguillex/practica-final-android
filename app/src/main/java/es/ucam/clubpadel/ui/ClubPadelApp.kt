package es.ucam.clubpadel.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import es.ucam.clubpadel.ui.auth.AuthViewModel
import es.ucam.clubpadel.ui.navigation.ClubPadelNavHost
import es.ucam.clubpadel.ui.navigation.DestinoPrincipal
import es.ucam.clubpadel.ui.navigation.Rutas
import es.ucam.clubpadel.ui.navigation.navegarADestinoPrincipal
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/**
 * Raíz de la interfaz: el `Scaffold` con la barra de navegación inferior y el `NavHost`.
 *
 * La barra solo se muestra en los destinos principales (Inicio, Estadísticas y Perfil).
 * HU-17 la cambiará por un rail lateral en pantallas anchas.
 *
 * Si Firebase recuerda la sesión de la última vez (HU-02), la app empieza en el grafo del
 * juego y no se ve el login. Se decide una sola vez, al montar la app: cambiar el destino
 * inicial de un `NavHost` ya montado rehace todo el grafo.
 *
 * @param navController se puede pasar uno de prueba en los tests de navegación.
 * @param authViewModel solo se usa para saber si hay sesión al arrancar.
 */
@Composable
fun ClubPadelApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val destinoInicial: Any = remember {
        if (authViewModel.haySesionIniciada) Rutas.GrafoJuego else Rutas.GrafoAuth
    }
    val entradaActual by navController.currentBackStackEntryAsState()
    val destinoActual = entradaActual?.destination
    val mostrarBarra = DestinoPrincipal.entries.any { destinoActual.esDestino(it) }
    // El Club se dibuja de borde a borde (la hierba llega bajo la barra de estado) y coloca él
    // mismo su contenido en la zona segura; el resto de pantallas reciben el espacio ya descontado.
    val esClub = destinoActual?.hasRoute(Rutas.Club::class) == true

    Scaffold(
        modifier = modifier,
        contentWindowInsets = if (esClub) WindowInsets(0.dp) else ScaffoldDefaults.contentWindowInsets,
        bottomBar = {
            if (mostrarBarra) {
                BarraNavegacion(
                    destinoActual = destinoActual,
                    onDestinoClick = { navController.navegarADestinoPrincipal(it) },
                )
            }
        },
    ) { innerPadding ->
        ClubPadelNavHost(
            navController = navController,
            destinoInicial = destinoInicial,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
private fun BarraNavegacion(
    destinoActual: NavDestination?,
    onDestinoClick: (DestinoPrincipal) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(modifier = modifier) {
        DestinoPrincipal.entries.forEach { destino ->
            NavigationBarItem(
                selected = destinoActual.esDestino(destino),
                onClick = { onDestinoClick(destino) },
                // La etiqueta ya describe el destino: el icono es decorativo para TalkBack.
                icon = { Icon(painterResource(destino.icono), contentDescription = null) },
                label = { Text(stringResource(destino.etiqueta)) },
            )
        }
    }
}

/**
 * Indica si el destino actual es [destino] o está dentro de él. Se mira toda la jerarquía
 * porque el destino actual puede ser una pantalla dentro de un grafo anidado.
 */
private fun NavDestination?.esDestino(destino: DestinoPrincipal): Boolean =
    this?.hierarchy?.any { it.hasRoute(destino.ruta::class) } == true

// Sin @Preview de la app entera: sus pantallas piden ViewModels a Hilt, que no existe en
// la vista previa. Cada pantalla tiene su propia vista previa de la versión sin estado.
@Preview(showBackground = true)
@Composable
private fun BarraNavegacionPreview() {
    ClubPadelTheme {
        BarraNavegacion(destinoActual = null, onDestinoClick = {})
    }
}
