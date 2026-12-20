package es.ucam.clubpadel.data.repository

/**
 * Datos del club del jugador en Firestore.
 *
 * Igual que [AuthRepository], es una interfaz para poder usar un repositorio falso en los tests.
 * Las operaciones devuelven `Result` y, si fallan, la excepción es un [ErrorClub].
 * El `uid` no se pasa como parámetro: la implementación lo saca de la sesión iniciada.
 */
interface ClubRepository {

    /**
     * Crea el club de un jugador recién registrado: 100 monedas, las 5 zonas en nivel 1
     * y la caja vacía (`ultimaRecogida` con la hora del servidor). Todo se escribe a la vez o nada.
     */
    suspend fun crearClub(nombreClub: String): Result<Unit>
}

/** Errores al leer o escribir el club que la interfaz sabe explicar al jugador. */
sealed class ErrorClub(causa: Throwable? = null) : Exception(causa) {
    /** No hay sesión iniciada, así que no se sabe de quién es el club. */
    class SinSesion : ErrorClub()
    class SinConexion(causa: Throwable? = null) : ErrorClub(causa)
    class Desconocido(causa: Throwable? = null) : ErrorClub(causa)
}
