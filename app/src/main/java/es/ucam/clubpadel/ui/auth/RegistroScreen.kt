package es.ucam.clubpadel.ui.auth

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/**
 * Registro (HU-01): conecta [RegistroScreen] con [AuthViewModel] y navega al terminar.
 *
 * Es lo único que llama el `NavHost`. Cuando el estado dice `sesionIniciada`, navega a Inicio
 * con [onRegistroCompletado] (que limpia la pila) y avisa al ViewModel de que ya lo ha hecho.
 */
@Composable
fun RegistroRoute(
    onRegistroCompletado: () -> Unit,
    onVolverALogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.sesionIniciada) {
        if (uiState.sesionIniciada) {
            viewModel.navegacionRealizada()
            onRegistroCompletado()
        }
    }

    RegistroScreen(
        uiState = uiState,
        onCrearClubClick = viewModel::registrar,
        onVolverALoginClick = onVolverALogin,
        modifier = modifier,
    )
}

/**
 * Formulario de registro, sin estado de negocio: recibe [uiState] y avisa de los eventos.
 *
 * El texto de los campos es estado de interfaz y vive aquí con `rememberTextFieldState()`,
 * que lo conserva al rotar la pantalla.
 */
@Composable
fun RegistroScreen(
    uiState: AuthUiState,
    onCrearClubClick: (email: String, contrasena: String, nombreClub: String) -> Unit,
    onVolverALoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val nombreClub = rememberTextFieldState()
    val email = rememberTextFieldState()
    val contrasena = rememberTextFieldState()
    val enviar = {
        onCrearClubClick(email.text.toString(), contrasena.text.toString(), nombreClub.text.toString())
    }

    FormularioAuth(
        titulo = R.string.titulo_registro,
        subtitulo = R.string.registro_subtitulo,
        modifier = modifier,
    ) {
        CampoTexto(
            estado = nombreClub,
            etiqueta = R.string.campo_nombre_club,
            icono = Icons.Filled.Home,
            habilitado = !uiState.enCurso,
            teclado = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
        )
        CampoEmail(estado = email, habilitado = !uiState.enCurso)
        CampoContrasena(estado = contrasena, onEnviar = enviar, habilitado = !uiState.enCurso)
        MensajeErrorAuth(error = uiState.error)
        BotonAuth(texto = R.string.registro_boton, enCurso = uiState.enCurso, onClick = enviar)
        TextButton(onClick = onVolverALoginClick, enabled = !uiState.enCurso) {
            Text(stringResource(R.string.registro_ir_a_login))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegistroScreenPreview() {
    ClubPadelTheme {
        RegistroScreen(uiState = AuthUiState(), onCrearClubClick = { _, _, _ -> }, onVolverALoginClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun RegistroScreenErrorPreview() {
    ClubPadelTheme(oscuro = true) {
        RegistroScreen(
            uiState = AuthUiState(error = R.string.error_email_repetido),
            onCrearClubClick = { _, _, _ -> },
            onVolverALoginClick = {},
        )
    }
}
