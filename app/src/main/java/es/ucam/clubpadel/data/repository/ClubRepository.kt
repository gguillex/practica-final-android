package es.ucam.clubpadel.data.repository

import es.ucam.clubpadel.data.model.Club
import es.ucam.clubpadel.data.model.PuestoRanking
import es.ucam.clubpadel.data.model.RegistroDia
import es.ucam.clubpadel.data.model.Zona
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Datos del club del jugador en Firestore.
 *
 * Igual que [AuthRepository], es una interfaz para poder usar un repositorio falso en los tests.
 * Para observar datos devuelve `Flow`; para las operaciones, `Result`. Si algo falla, la
 * excepción es un [ErrorClub]. El `uid` no se pasa como parámetro: la implementación lo saca
 * de la sesión iniciada.
 */
interface ClubRepository {

    /**
     * El club del jugador, en tiempo real (TT-12): emite un valor nuevo cada vez que cambia
     * el documento, también si el cambio se hace desde la consola de Firebase.
     * Si falla, el `Flow` termina con un [ErrorClub].
     */
    fun observarClub(): Flow<Club>

    /** Las 5 zonas del club en tiempo real, en el orden de `ReglasJuego.ZONAS`. */
    fun observarZonas(): Flow<List<Zona>>

    /**
     * Crea el club de un jugador recién registrado: 100 monedas, las 5 zonas en nivel 1
     * y la caja vacía (`ultimaRecogida` con la hora del servidor). Todo se escribe a la vez o nada.
     */
    suspend fun crearClub(nombreClub: String): Result<Unit>

    /**
     * Lo recogido cada día desde [desde] (incluido) hasta hoy, en tiempo real (HU-11, HU-12).
     * Solo están los días con alguna recogida, ordenados del más antiguo al más reciente.
     */
    fun observarHistorial(desde: LocalDate): Flow<List<RegistroDia>>

    /**
     * Recoge la caja (HU-05): suma lo pendiente al dinero y pone `ultimaRecogida` a la hora
     * del servidor, en una transacción. En la misma transacción suma lo cobrado al historial
     * del día, en total y por zona (HU-11), y al total ganado del ranking (HU-23). Devuelve las
     * monedas cobradas.
     */
    suspend fun recogerCaja(): Result<Long>

    /**
     * Sube un nivel la zona [zonaId] y descuenta su coste, en una transacción (HU-06).
     * Antes recoge la caja, para que el nivel nuevo solo cuente desde ahora.
     * Sin saldo suficiente falla con [ErrorClub.SaldoInsuficiente] y no cambia nada.
     */
    suspend fun mejorarZona(zonaId: String): Result<Unit>

    /**
     * Los [limite] clubes que más han ganado, de mayor a menor, en tiempo real (HU-23). Un club
     * aparece tras su primera recogida. Sin conexión y sin nada guardado falla con
     * [ErrorClub.SinConexion].
     */
    fun observarRanking(limite: Int): Flow<List<PuestoRanking>>

    /** Guarda si el jugador quiere el aviso de caja llena (HU-14), en `notificacionesActivas`. */
    suspend fun cambiarNotificaciones(activas: Boolean): Result<Unit>

    /** Guarda la foto del escudo (HU-22), ya recortada y en JPEG. Con `null` quita el escudo. */
    suspend fun cambiarEscudo(jpeg: ByteArray?): Result<Unit>
}

/** Errores al leer o escribir el club que la interfaz sabe explicar al jugador. */
sealed class ErrorClub(causa: Throwable? = null) : Exception(causa) {
    /** No hay sesión iniciada, así que no se sabe de quién es el club. */
    class SinSesion : ErrorClub()

    /** La cuenta existe pero su club no (por ejemplo, si la app se cerró a mitad del registro). */
    class ClubNoEncontrado : ErrorClub()

    /** La zona que se quiere mejorar no existe en el club. */
    class ZonaNoEncontrada : ErrorClub()

    /** No hay dinero para pagar la mejora (por ejemplo, si se gastó desde otro móvil). */
    class SaldoInsuficiente : ErrorClub()
    class SinConexion(causa: Throwable? = null) : ErrorClub(causa)
    class Desconocido(causa: Throwable? = null) : ErrorClub(causa)
}
