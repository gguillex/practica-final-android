package es.ucam.clubpadel.fakes

import es.ucam.clubpadel.data.model.Club
import es.ucam.clubpadel.data.model.ReglasJuego
import es.ucam.clubpadel.data.model.Zona
import es.ucam.clubpadel.data.repository.ClubRepository
import es.ucam.clubpadel.data.repository.ErrorClub
import es.ucam.clubpadel.data.repository.Reloj
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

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
        val cobrado = actual.ultimaRecogidaMillis
            ?.let { ReglasJuego.pendiente((ahora - it) / 1_000, zonas.value) }
            ?: 0L
        club.value = actual.copy(dinero = actual.dinero + cobrado, ultimaRecogidaMillis = ahora)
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
            ?.let { ReglasJuego.pendiente((ahora - it) / 1_000, zonas.value) }
            ?: 0L
        club.value = actual.copy(
            dinero = actual.dinero - ReglasJuego.costeMejora(zonaId, nivel) + caja,
            ultimaRecogidaMillis = ahora,
        )
        zonas.value = zonas.value.map { if (it.id == zonaId) it.copy(nivel = nivel + 1) else it }
        return Result.success(Unit)
    }
}
