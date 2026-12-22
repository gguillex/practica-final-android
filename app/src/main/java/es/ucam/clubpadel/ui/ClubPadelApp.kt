package es.ucam.clubpadel.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import es.ucam.clubpadel.ui.auth.AuthViewModel
import es.ucam.clubpadel.ui.components.AvisoSinConexion
import es.ucam.clubpadel.ui.navigation.AnchoVentana
import es.ucam.clubpadel.ui.navigation.ClubPadelNavHost
import es.ucam.clubpadel.ui.navigation.DestinoPrincipal
import es.ucam.clubpadel.ui.navigation.Rutas
import es.ucam.clubpadel.ui.navigation.navegarADestinoPrincipal
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import es.ucam.clubpadel.ui.theme.Lima
import es.ucam.clubpadel.ui.theme.Marino

/**
 * Raíz de la interfaz: la navegación principal y el `NavHost`.
 *
 * Navegación adaptativa (HU-17): con ancho Compact (móvil en vertical) los destinos principales
 * van en una barra inferior; con Medium y Expanded (tablet, móvil en horizontal), en un rail a la
 * izquierda, que aprovecha el ancho y deja más alto para el contenido. Al girar la pantalla la
 * actividad se recrea, `BoxWithConstraints` mide el ancho nuevo y se elige otra vez.
 *
 * La barra o el rail solo salen en los destinos principales (Inicio, Estadísticas y Perfil).
 * Sin red, una franja de aviso sale arriba en todas las pantallas (HU-19).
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
    conexionViewModel: ConexionViewModel = hiltViewModel(),
) {
    val conectado by conexionViewModel.conectado.collectAsStateWithLifecycle()
    val destinoInicial: Any = remember {
        if (authViewModel.haySesionIniciada) Rutas.GrafoJuego else Rutas.GrafoAuth
    }
    val entradaActual by navController.currentBackStackEntryAsState()
    val destinoActual = entradaActual?.destination
    val mostrarNavegacion = DestinoPrincipal.entries.any { destinoActual.esDestino(it) }
    // El Club se dibuja de borde a borde (la hierba llega bajo la barra de estado) y coloca él
    // mismo su contenido en la zona segura; el resto de pantallas reciben el espacio ya descontado.
    val esClub = destinoActual?.hasRoute(Rutas.Club::class) == true
    val onDestinoClick: (DestinoPrincipal) -> Unit = { navController.navegarADestinoPrincipal(it) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val anchoVentana = AnchoVentana.de(maxWidth)
        val conRail = anchoVentana != AnchoVentana.COMPACT
        Row(modifier = Modifier.fillMaxSize()) {
            if (conRail && mostrarNavegacion) {
                RailNavegacion(destinoActual = destinoActual, onDestinoClick = onDestinoClick)
            }
            Scaffold(
                contentWindowInsets = if (esClub) WindowInsets(0.dp) else ScaffoldDefaults.contentWindowInsets,
                bottomBar = {
                    if (!conRail && mostrarNavegacion) {
                        BarraNavegacion(destinoActual = destinoActual, onDestinoClick = onDestinoClick)
                    }
                },
            ) { innerPadding ->
                Column(modifier = Modifier.padding(innerPadding)) {
                    // HU-19: aviso fijo arriba en todas las pantallas mientras no haya red.
                    AvisoSinConexion(
                        visible = !conectado,
                        modifier = if (esClub) Modifier.statusBarsPadding() else Modifier,
                    )
                    ClubPadelNavHost(
                        navController = navController,
                        destinoInicial = destinoInicial,
                        anchoVentana = anchoVentana,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** Barra inferior de los bocetos: blanca, con una línea arriba y el destino activo en azul. */
@Composable
private fun BarraNavegacion(
    destinoActual: NavDestination?,
    onDestinoClick: (DestinoPrincipal) -> Unit,
    modifier: Modifier = Modifier,
) {
    val linea = MaterialTheme.colorScheme.outlineVariant
    NavigationBar(
        modifier = modifier.drawBehind { drawRect(linea, size = Size(size.width, 1.dp.toPx())) },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 0.dp,
    ) {
        val colores = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        DestinoPrincipal.entries.forEach { destino ->
            NavigationBarItem(
                selected = destinoActual.esDestino(destino),
                onClick = { onDestinoClick(destino) },
                // La etiqueta ya describe el destino: el icono es decorativo para TalkBack.
                icon = { Icon(painterResource(destino.icono), contentDescription = null) },
                label = { Text(stringResource(destino.etiqueta), style = MaterialTheme.typography.labelMedium) },
                colors = colores,
            )
        }
    }
}

/** Rail lateral (boceto 08): la pelota del logo arriba y los mismos tres destinos. */
@Composable
private fun RailNavegacion(
    destinoActual: NavDestination?,
    onDestinoClick: (DestinoPrincipal) -> Unit,
    modifier: Modifier = Modifier,
) {
    val linea = MaterialTheme.colorScheme.outlineVariant
    NavigationRail(
        modifier = modifier.drawBehind {
            drawRect(linea, topLeft = Offset(size.width - 1.dp.toPx(), 0f), size = Size(1.dp.toPx(), size.height))
        },
        containerColor = MaterialTheme.colorScheme.background,
        header = { LogoPelota(modifier = Modifier.padding(vertical = 16.dp)) },
    ) {
        val colores = NavigationRailItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        DestinoPrincipal.entries.forEach { destino ->
            NavigationRailItem(
                selected = destinoActual.esDestino(destino),
                onClick = { onDestinoClick(destino) },
                icon = { Icon(painterResource(destino.icono), contentDescription = null) },
                label = { Text(stringResource(destino.etiqueta), style = MaterialTheme.typography.labelMedium) },
                colors = colores,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }
    }
}

/** Logo del rail: una pelota de pádel lima con sus dos curvas. Es decorativo. */
@Composable
private fun LogoPelota(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(40.dp)) {
        drawCircle(Lima)
        val grosor = 2.5.dp.toPx()
        val curva = Marino.copy(alpha = 0.6f)
        drawArc(curva, 200f, 140f, false, Offset(-size.width * 0.15f, size.height * 0.2f), Size(size.width * 1.3f, size.height), style = Stroke(grosor))
        drawArc(curva, 20f, 140f, false, Offset(-size.width * 0.15f, -size.height * 0.2f), Size(size.width * 1.3f, size.height), style = Stroke(grosor))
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
    ClubPadelTheme(oscuro = false) {
        BarraNavegacion(destinoActual = null, onDestinoClick = {})
    }
}

@Preview(showBackground = true, heightDp = 400)
@Composable
private fun RailNavegacionPreview() {
    ClubPadelTheme(oscuro = false) {
        RailNavegacion(destinoActual = null, onDestinoClick = {})
    }
}
