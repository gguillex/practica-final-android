package es.ucam.clubpadel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import es.ucam.clubpadel.ui.ClubPadelApp
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/**
 * Única actividad de la app: toda la interfaz está en Compose.
 *
 * `@AndroidEntryPoint` permite que Hilt inyecte dependencias aquí y en los ViewModels
 * de las pantallas que cuelgan de ella.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La app se dibuja de borde a borde; el Scaffold reserva el espacio de las barras del sistema.
        enableEdgeToEdge()
        setContent {
            ClubPadelTheme {
                ClubPadelApp()
            }
        }
    }
}
