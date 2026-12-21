package es.ucam.clubpadel.fakes

import es.ucam.clubpadel.data.repository.AuthRepository
import es.ucam.clubpadel.data.repository.ErrorAuth

/**
 * [AuthRepository] falso para los tests: guarda las cuentas en un mapa en memoria.
 *
 * Los tests pueden forzar un error con [errorAlRegistrar] y comprobar cuántas veces
 * se ha llamado a cada operación.
 */
class FakeAuthRepository : AuthRepository {

    /** email → contraseña de las cuentas creadas. */
    val cuentas = mutableMapOf<String, String>()

    override var usuarioActual: String? = null

    override val emailActual: String?
        get() = usuarioActual?.removePrefix("uid-")

    var errorAlRegistrar: ErrorAuth? = null
    var llamadasARegistrar = 0
        private set
    var cuentasEliminadas = 0
        private set

    override suspend fun registrar(email: String, contrasena: String): Result<String> {
        llamadasARegistrar++
        errorAlRegistrar?.let { return Result.failure(it) }
        if (email in cuentas) return Result.failure(ErrorAuth.EmailYaRegistrado())
        cuentas[email] = contrasena
        return Result.success(uidDe(email).also { usuarioActual = it })
    }

    var errorAlIniciarSesion: ErrorAuth? = null
    var llamadasAIniciarSesion = 0
        private set

    override suspend fun iniciarSesion(email: String, contrasena: String): Result<Unit> {
        llamadasAIniciarSesion++
        errorAlIniciarSesion?.let { return Result.failure(it) }
        if (cuentas[email] != contrasena) return Result.failure(ErrorAuth.CredencialesIncorrectas())
        usuarioActual = uidDe(email)
        return Result.success(Unit)
    }

    override fun cerrarSesion() {
        usuarioActual = null
    }

    override suspend fun eliminarCuentaActual(): Result<Unit> {
        cuentasEliminadas++
        cuentas.keys.firstOrNull { uidDe(it) == usuarioActual }?.let { cuentas.remove(it) }
        usuarioActual = null
        return Result.success(Unit)
    }

    fun uidDe(email: String): String = "uid-$email"
}
