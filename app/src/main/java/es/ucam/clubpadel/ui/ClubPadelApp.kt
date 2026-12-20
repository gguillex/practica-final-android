package es.ucam.clubpadel.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import es.ucam.clubpadel.ui.navigation.ClubPadelNavHost
import es.ucam.clubpadel.ui.navigation.DestinoPrincipal
import es.ucam.clubpadel.ui.navigation.navegarADestinoPrincipal
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/**
 * Raíz de la interfaz: el `Scaffold` con la barra de navegación inferior y el `NavHost`.
 *
 * La barra solo se muestra en los destinos principales (Inicio, Estadísticas y Perfil).
 * HU-17 la cambiará por un rail lateral en pantallas anchas.
 *
 * @param navController se puede pasar uno de prueba en los tests de navegación.
 */
@Composable
fun ClubPadelApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val entradaActual by navController.currentBackStackEntryAsState()
    val destinoActual = entradaActual?.destination
    val mostrarBarra = DestinoPrincipal.entries.any { destinoActual.esDestino(it) }

    Scaffold(
        modifier = modifier,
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

@Preview(showBackground = true)
@Composable
private fun ClubPadelAppPreview() {
    ClubPadelTheme {
        ClubPadelApp()
    }
}
