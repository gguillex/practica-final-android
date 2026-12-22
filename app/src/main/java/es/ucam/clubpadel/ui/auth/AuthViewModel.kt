package es.ucam.clubpadel.ui.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.repository.AuthRepository
import es.ucam.clubpadel.data.repository.ClubRepository
import es.ucam.clubpadel.data.repository.ErrorAuth
import es.ucam.clubpadel.data.repository.ErrorClub
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel de la cuenta: registro (HU-01), inicio de sesión (HU-02) y cierre de sesión (HU-03).
 *
 * Solo conoce las interfaces de los repositorios, no Firebase. Valida los campos antes de
 * llamar a Firebase, para dar un mensaje claro sin gastar una petición, y traduce los errores
 * de los repositorios a textos de `strings.xml`.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val clubRepository: ClubRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    /**
     * Registra la cuenta y crea el club (HU-01).
     *
     * Son dos pasos, en este orden: primero `AuthRepository.registrar` y después
     * `ClubRepository.crearClub`. Lo coordina el ViewModel para que los dos repositorios no
     * dependan entre sí. Si el club no se puede crear, se borra la cuenta recién creada:
     * así el jugador puede volver a intentarlo con el mismo email.
     */
    fun registrar(email: String, contrasena: String, nombreClub: String) {
        if (_uiState.value.enCurso) return
        val emailLimpio = email.trim()
        val nombreLimpio = nombreClub.trim()

        val errorDeValidacion = validarRegistro(emailLimpio, contrasena, nombreLimpio)
        if (errorDeValidacion != null) {
            _uiState.update { it.copy(error = errorDeValidacion) }
            return
        }

        _uiState.update { it.copy(enCurso = true, error = null) }
        viewModelScope.launch {
            val registro = authRepository.registrar(emailLimpio, contrasena)
            val errorDeRegistro = registro.exceptionOrNull()
            if (errorDeRegistro != null) {
                terminarConError(mensajeDe(errorDeRegistro))
                return@launch
            }

            clubRepository.crearClub(nombreLimpio).fold(
                onSuccess = {
                    _uiState.update { it.copy(enCurso = false, sesionIniciada = true) }
                },
                onFailure = { error ->
                    authRepository.eliminarCuentaActual()
                    terminarConError(
                        if (error is ErrorClub.SinConexion) R.string.error_sin_conexion else R.string.error_crear_club,
                    )
                },
            )
        }
    }

    /**
     * Si hay una sesión guardada de la última vez (HU-02). Se consulta al montar la app para
     * decidir si empieza en Login o directamente en Inicio.
     *
     * Es un `get()`: se lee de Firebase cada vez, así que después de rotar la pantalla o de
     * cerrar sesión devuelve el valor actual y no el del momento en que se creó el ViewModel.
     */
    val haySesionIniciada: Boolean
        get() = authRepository.usuarioActual != null

    /** Email de la cuenta, para la cabecera del Perfil. */
    val emailActual: String
        get() = authRepository.emailActual.orEmpty()

    /** Inicia sesión con una cuenta existente (HU-02). */
    fun iniciarSesion(email: String, contrasena: String) {
        if (_uiState.value.enCurso) return
        val emailLimpio = email.trim()

        val errorDeValidacion = when {
            emailLimpio.isEmpty() || contrasena.isEmpty() -> R.string.error_campos_vacios
            !esEmailValido(emailLimpio) -> R.string.error_email_no_valido
            else -> null
        }
        if (errorDeValidacion != null) {
            _uiState.update { it.copy(error = errorDeValidacion) }
            return
        }

        _uiState.update { it.copy(enCurso = true, error = null) }
        viewModelScope.launch {
            authRepository.iniciarSesion(emailLimpio, contrasena).fold(
                onSuccess = { _uiState.update { it.copy(enCurso = false, sesionIniciada = true) } },
                onFailure = { error -> terminarConError(mensajeDe(error)) },
            )
        }
    }

    /**
     * Cierra la sesión (HU-03). La pantalla navega a Login limpiando la pila, así que Atrás
     * no devuelve a pantallas de la sesión anterior.
     */
    fun cerrarSesion() {
        authRepository.cerrarSesion()
        _uiState.update { it.copy(sesionCerrada = true) }
    }

    /** La pantalla ya ha navegado: se limpian los efectos para que no se repitan. */
    fun navegacionRealizada() {
        _uiState.update { it.copy(sesionIniciada = false, sesionCerrada = false) }
    }

    private fun terminarConError(@StringRes mensaje: Int) {
        _uiState.update { it.copy(enCurso = false, error = mensaje) }
    }

    /** Devuelve el texto del primer campo incorrecto, o `null` si todo está bien. */
    @StringRes
    private fun validarRegistro(email: String, contrasena: String, nombreClub: String): Int? = when {
        nombreClub.isEmpty() || email.isEmpty() || contrasena.isEmpty() -> R.string.error_campos_vacios
        nombreClub.length > NOMBRE_CLUB_MAXIMO -> R.string.error_nombre_club_largo
        !esEmailValido(email) -> R.string.error_email_no_valido
        contrasena.length < CONTRASENA_MINIMA -> R.string.error_contrasena_corta
        else -> null
    }

    /** Comprobación sencilla: algo, una arroba, algo, un punto y algo. El resto lo valida Firebase. */
    private fun esEmailValido(email: String): Boolean = PATRON_EMAIL.matches(email)

    @StringRes
    private fun mensajeDe(error: Throwable): Int = when (error) {
        is ErrorAuth.EmailYaRegistrado -> R.string.error_email_repetido
        is ErrorAuth.EmailNoValido -> R.string.error_email_no_valido
        is ErrorAuth.ContrasenaDebil -> R.string.error_contrasena_corta
        is ErrorAuth.CredencialesIncorrectas -> R.string.error_credenciales
        is ErrorAuth.SinConexion -> R.string.error_sin_conexion
        is ErrorAuth.DemasiadosIntentos -> R.string.error_demasiados_intentos
        else -> R.string.error_desconocido
    }

    companion object {
        /** Mínimo de Firebase Authentication para una contraseña. */
        const val CONTRASENA_MINIMA = 6
        const val NOMBRE_CLUB_MAXIMO = 30
        private val PATRON_EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}
