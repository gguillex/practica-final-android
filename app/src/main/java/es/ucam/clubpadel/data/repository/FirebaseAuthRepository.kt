package es.ucam.clubpadel.data.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * [AuthRepository] con Firebase Authentication (email y contraseña).
 *
 * `FirebaseAuth` llega por constructor desde `FirebaseModule`. Las llamadas de Firebase
 * devuelven una `Task`; `await()` (de `kotlinx-coroutines-play-services`) la convierte en una
 * función `suspend`, así que no hay callbacks.
 */
class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
) : AuthRepository {

    override val usuarioActual: String?
        get() = auth.currentUser?.uid

    override val emailActual: String?
        get() = auth.currentUser?.email

    override suspend fun registrar(email: String, contrasena: String): Result<String> =
        conErroresDeAuth {
            val resultado = auth.createUserWithEmailAndPassword(email, contrasena).await()
            resultado.user?.uid ?: throw ErrorAuth.Desconocido()
        }

    override suspend fun iniciarSesion(email: String, contrasena: String): Result<Unit> =
        conErroresDeAuth {
            auth.signInWithEmailAndPassword(email, contrasena).await()
        }

    override fun cerrarSesion() {
        auth.signOut()
    }

    override suspend fun eliminarCuentaActual(): Result<Unit> =
        conErroresDeAuth {
            auth.currentUser?.delete()?.await()
        }

    /**
     * Ejecuta [bloque] y convierte cualquier excepción de Firebase en un [ErrorAuth].
     *
     * La `CancellationException` se vuelve a lanzar: es la forma en que una corrutina se
     * cancela (por ejemplo, al cerrar la pantalla) y no es un error que mostrar.
     */
    private inline fun <T> conErroresDeAuth(bloque: () -> T): Result<T> =
        try {
            Result.success(bloque())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e.comoErrorAuth())
        }
}

/**
 * Traduce una excepción de Firebase Auth a un [ErrorAuth].
 *
 * El orden importa: `FirebaseAuthWeakPasswordException` es una subclase de
 * `FirebaseAuthInvalidCredentialsException`, así que tiene que ir antes.
 */
internal fun Exception.comoErrorAuth(): ErrorAuth = when (this) {
    is ErrorAuth -> this
    is FirebaseAuthUserCollisionException -> ErrorAuth.EmailYaRegistrado(this)
    is FirebaseAuthWeakPasswordException -> ErrorAuth.ContrasenaDebil(this)
    is FirebaseAuthInvalidCredentialsException ->
        if (errorCode == "ERROR_INVALID_EMAIL") ErrorAuth.EmailNoValido(this) else ErrorAuth.CredencialesIncorrectas(this)
    is FirebaseAuthInvalidUserException -> ErrorAuth.CredencialesIncorrectas(this)
    is FirebaseNetworkException -> ErrorAuth.SinConexion(this)
    is FirebaseTooManyRequestsException -> ErrorAuth.DemasiadosIntentos(this)
    else -> ErrorAuth.Desconocido(this)
}
