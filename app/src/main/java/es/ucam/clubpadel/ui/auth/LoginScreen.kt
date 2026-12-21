package es.ucam.clubpadel.ui.auth

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/**
 * Login (HU-02): conecta [LoginScreen] con [AuthViewModel] y navega a Inicio al entrar.
 *
 * Igual que en el registro, la navegación es un efecto: cuando el estado dice
 * `sesionIniciada`, se navega una vez y se avisa al ViewModel.
 */
@Composable
fun LoginRoute(
    onSesionIniciada: () -> Unit,
    onIrARegistro: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.sesionIniciada) {
        if (uiState.sesionIniciada) {
            viewModel.navegacionRealizada()
            onSesionIniciada()
        }
    }

    LoginScreen(
        uiState = uiState,
        onEntrarClick = viewModel::iniciarSesion,
        onIrARegistroClick = onIrARegistro,
        modifier = modifier,
    )
}

/** Formulario de login, sin estado de negocio: recibe [uiState] y avisa de los eventos. */
@Composable
fun LoginScreen(
    uiState: AuthUiState,
    onEntrarClick: (email: String, contrasena: String) -> Unit,
    onIrARegistroClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val email = rememberTextFieldState()
    val contrasena = rememberTextFieldState()
    val enviar = { onEntrarClick(email.text.toString(), contrasena.text.toString()) }

    FormularioAuth(
        titulo = R.string.titulo_login,
        subtitulo = R.string.login_subtitulo,
        modifier = modifier,
    ) {
        CampoEmail(estado = email, habilitado = !uiState.enCurso)
        CampoContrasena(estado = contrasena, onEnviar = enviar, habilitado = !uiState.enCurso)
        MensajeErrorAuth(error = uiState.error)
        BotonAuth(texto = R.string.login_boton, enCurso = uiState.enCurso, onClick = enviar)
        TextButton(onClick = onIrARegistroClick, enabled = !uiState.enCurso) {
            Text(stringResource(R.string.login_ir_a_registro))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    ClubPadelTheme {
        LoginScreen(uiState = AuthUiState(), onEntrarClick = { _, _ -> }, onIrARegistroClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenErrorPreview() {
    ClubPadelTheme(oscuro = true) {
        LoginScreen(
            uiState = AuthUiState(error = R.string.error_credenciales),
            onEntrarClick = { _, _ -> },
            onIrARegistroClick = {},
        )
    }
}
