package es.ucam.clubpadel.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/**
 * Raíz de la interfaz. De momento solo muestra el nombre del juego;
 * TT-07 la sustituye por el `NavHost` con las 7 pantallas y la barra de navegación.
 */
@Composable
fun ClubPadelApp(modifier: Modifier = Modifier) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ClubPadelAppPreview() {
    ClubPadelTheme {
        ClubPadelApp()
    }
}
