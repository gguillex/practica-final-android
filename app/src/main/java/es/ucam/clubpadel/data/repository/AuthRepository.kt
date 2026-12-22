package es.ucam.clubpadel.data.repository

/**
 * Cuenta y sesión del jugador.
 *
 * Es una interfaz para que el ViewModel no dependa de Firebase: la app usa
 * [FirebaseAuthRepository] y los tests usan un repositorio falso escrito a mano.
 *
 * Las operaciones devuelven `Result`: si fallan, la excepción es siempre un [ErrorAuth],
 * nunca una de Firebase, así que el ViewModel puede traducirla a un texto sin conocer Firebase.
 */
interface AuthRepository {

    /** `uid` del usuario con sesión iniciada, o `null` si no hay sesión. Firebase la recuerda al reabrir la app. */
    val usuarioActual: String?

    /** Email de la cuenta con sesión iniciada, para el Perfil. `null` si no hay sesión. */
    val emailActual: String?

    /** Crea la cuenta con email y contraseña y deja la sesión iniciada. Devuelve el `uid` nuevo. */
    suspend fun registrar(email: String, contrasena: String): Result<String>

    /** Inicia sesión con una cuenta que ya existe. Firebase guarda la sesión en el móvil. */
    suspend fun iniciarSesion(email: String, contrasena: String): Result<Unit>

    /**
     * Cierra la sesión y Firebase la olvida: al reabrir la app se empieza en Login.
     * No puede fallar (no hace ninguna petición), así que no devuelve `Result`.
     */
    fun cerrarSesion()

    /**
     * Borra la cuenta con la sesión iniciada. Se usa para deshacer un registro cuando la cuenta
     * se ha creado pero el club no, y así no queda una cuenta sin club.
     */
    suspend fun eliminarCuentaActual(): Result<Unit>
}

/** Errores de cuenta y sesión que la interfaz sabe explicar al jugador. */
sealed class ErrorAuth(causa: Throwable? = null) : Exception(causa) {
    class EmailYaRegistrado(causa: Throwable? = null) : ErrorAuth(causa)
    class EmailNoValido(causa: Throwable? = null) : ErrorAuth(causa)
    class ContrasenaDebil(causa: Throwable? = null) : ErrorAuth(causa)
    class CredencialesIncorrectas(causa: Throwable? = null) : ErrorAuth(causa)
    class SinConexion(causa: Throwable? = null) : ErrorAuth(causa)
    class DemasiadosIntentos(causa: Throwable? = null) : ErrorAuth(causa)
    class Desconocido(causa: Throwable? = null) : ErrorAuth(causa)
}
