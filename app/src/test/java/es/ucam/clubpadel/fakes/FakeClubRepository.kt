package es.ucam.clubpadel.fakes

import es.ucam.clubpadel.data.model.Club
import es.ucam.clubpadel.data.model.PuestoRanking
import es.ucam.clubpadel.data.model.RegistroDia
import es.ucam.clubpadel.data.model.ReglasJuego
import es.ucam.clubpadel.data.model.Zona
import es.ucam.clubpadel.data.repository.ClubRepository
import es.ucam.clubpadel.data.repository.ErrorClub
import es.ucam.clubpadel.data.repository.Reloj
import es.ucam.clubpadel.data.repository.hoy
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * [ClubRepository] falso para los tests.
 *
 * El club y las zonas están en `MutableStateFlow`: cambiar [club] o [zonas] desde un test
 * equivale a cambiar el documento en Firestore, y quien observe recibe el valor nuevo.
 */
class FakeClubRepository : ClubRepository {

    val club = MutableStateFlow(Club(nombreClub = "Club de prueba", dinero = 100L, ultimaRecogidaMillis = 0L))
    val zonas = MutableStateFlow(ReglasJuego.zonasIniciales())

    /** Si no es `null`, observar el club o las zonas falla con este error. */
    var errorAlObservar: ErrorClub? = null

    /** El historial por fecha, como la colección `historial` (HU-11). */
    val historial = MutableStateFlow<Map<LocalDate, RegistroDia>>(emptyMap())

    val clubesCreados = mutableListOf<String>()
    var errorAlCrear: ErrorClub? = null

    override fun observarClub(): Flow<Club> = flow {
        errorAlObservar?.let { throw it }
        emitAll(club)
    }

    override fun observarZonas(): Flow<List<Zona>> = flow {
        errorAlObservar?.let { throw it }
        emitAll(zonas)
    }

    override fun observarHistorial(desde: LocalDate): Flow<List<RegistroDia>> = flow {
        errorAlObservar?.let { throw it }
        emitAll(historial.map { dias -> dias.values.filter { it.fecha >= desde }.sortedBy { it.fecha } })
    }

    override suspend fun crearClub(nombreClub: String): Result<Unit> {
        errorAlCrear?.let { return Result.failure(it) }
        clubesCreados += nombreClub
        return Result.success(Unit)
    }

    /** Reloj con el que el falso calcula lo pendiente al recoger: el mismo que el del ViewModel. */
    var reloj: Reloj? = null
    var errorAlRecoger: ErrorClub? = null

    /** Tiempo (virtual) que tarda en responder, para ver el estado "recogiendo" en los tests. */
    var demoraAlRecoger = 0L
    var llamadasARecoger = 0
        private set

    /** Hace lo mismo que la transacción de verdad, pero sobre los `MutableStateFlow`. */
    override suspend fun recogerCaja(): Result<Long> {
        llamadasARecoger++
        delay(demoraAlRecoger)
        errorAlRecoger?.let { return Result.failure(it) }
        val ahora = reloj?.ahoraMillis() ?: 0L
        val actual = club.value
        val porZona = actual.ultimaRecogidaMillis
            ?.let { ReglasJuego.pendientePorZona((ahora - it) / 1_000, zonas.value) }
            .orEmpty()
        val cobrado = porZona.values.sum()
        club.value = actual.copy(dinero = actual.dinero + cobrado, ultimaRecogidaMillis = ahora)
        sumarAlHistorial(porZona)
        sumarAlRanking(cobrado)
        return Result.success(cobrado)
    }

    var errorAlMejorar: ErrorClub? = null
    var llamadasAMejorar = 0
        private set

    /** Igual que la transacción de verdad: comprueba el saldo, recoge la caja y sube el nivel. */
    override suspend fun mejorarZona(zonaId: String): Result<Unit> {
        llamadasAMejorar++
        errorAlMejorar?.let { return Result.failure(it) }
        val nivel = ReglasJuego.nivelDe(zonas.value, zonaId)
        if (nivel == 0) return Result.failure(ErrorClub.ZonaNoEncontrada())
        val actual = club.value
        if (!ReglasJuego.puedeMejorar(actual.dinero, zonaId, nivel)) {
            return Result.failure(ErrorClub.SaldoInsuficiente())
        }
        val ahora = reloj?.ahoraMillis() ?: 0L
        val caja = actual.ultimaRecogidaMillis
            ?.let { ReglasJuego.pendientePorZona((ahora - it) / 1_000, zonas.value) }
            .orEmpty()
        sumarAlHistorial(caja)
        sumarAlRanking(caja.values.sum())
        club.value = actual.copy(
            dinero = actual.dinero - ReglasJuego.costeMejora(zonaId, nivel) + caja.values.sum(),
            ultimaRecogidaMillis = ahora,
        )
        zonas.value = zonas.value.map { if (it.id == zonaId) it.copy(nivel = nivel + 1) else it }
        return Result.success(Unit)
    }

    var errorAlCambiarNotificaciones: ErrorClub? = null

    override suspend fun cambiarNotificaciones(activas: Boolean): Result<Unit> {
        errorAlCambiarNotificaciones?.let { return Result.failure(it) }
        club.value = club.value.copy(notificacionesActivas = activas)
        return Result.success(Unit)
    }

    var errorAlCambiarEscudo: ErrorClub? = null
    var demoraAlCambiarEscudo = 0L
    var llamadasACambiarEscudo = 0
        private set

    override suspend fun cambiarEscudo(jpeg: ByteArray?): Result<Unit> {
        llamadasACambiarEscudo++
        delay(demoraAlCambiarEscudo)
        errorAlCambiarEscudo?.let { return Result.failure(it) }
        club.value = club.value.copy(escudo = jpeg)
        return Result.success(Unit)
    }

    /** Igual que `sumarAlHistorial` de la transacción: suma en el día de hoy, en total y por zona. */
    private fun sumarAlHistorial(porZona: Map<String, Long>) {
        val conIngresos = porZona.filterValues { it > 0 }
        if (conIngresos.isEmpty()) return
        val hoy = reloj?.hoy() ?: LocalDate.ofEpochDay(0)
        val anterior = historial.value[hoy] ?: RegistroDia(hoy)
        historial.value = historial.value + (hoy to anterior.mas(conIngresos))
    }

    /** El total ganado por club, como la colección `ranking` (HU-23). El propio es [MI_UID]. */
    val ranking = MutableStateFlow<Map<String, PuestoRanking>>(emptyMap())

    override fun observarRanking(limite: Int): Flow<List<PuestoRanking>> = flow {
        errorAlObservar?.let { throw it }
        emitAll(ranking.map { clubes -> clubes.values.sortedByDescending { it.totalGanado }.take(limite) })
    }

    /** Igual que `sumarAlRanking` de la transacción: suma lo cobrado y nunca resta lo gastado. */
    private fun sumarAlRanking(cobrado: Long) {
        if (cobrado <= 0) return
        val anterior = ranking.value[MI_UID]?.totalGanado ?: 0L
        ranking.value += MI_UID to PuestoRanking(MI_UID, club.value.nombreClub, anterior + cobrado, esPropio = true)
    }

    companion object {
        const val MI_UID = "mi-uid"
    }
}
