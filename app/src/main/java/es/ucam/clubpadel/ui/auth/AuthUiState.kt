package es.ucam.clubpadel.ui.auth

import androidx.annotation.StringRes

/**
 * Estado de las pantallas de Login y Registro.
 *
 * El texto de los campos no está aquí: es estado efímero de la interfaz y vive en la pantalla
 * con `rememberSaveable`. El ViewModel lo recibe al pulsar el botón.
 *
 * @property enCurso hay una petición a Firebase en marcha: el botón se desactiva para no
 * registrarse ni entrar dos veces.
 * @property error texto de `strings.xml` que explica el último fallo, o `null` si no hay.
 * @property sesionIniciada efecto puntual: la pantalla navega a Inicio y avisa con
 * `navegacionRealizada()` para que no se repita al rotar.
 * @property sesionCerrada efecto puntual: la pantalla vuelve a Login (HU-03).
 */
data class AuthUiState(
    val enCurso: Boolean = false,
    @param:StringRes val error: Int? = null,
    val sesionIniciada: Boolean = false,
    val sesionCerrada: Boolean = false,
)
