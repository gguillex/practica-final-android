package es.ucam.clubpadel.fakes

import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import es.ucam.clubpadel.data.model.Club
import es.ucam.clubpadel.data.model.PuestoRanking
import es.ucam.clubpadel.data.model.RegistroDia
import es.ucam.clubpadel.data.model.ReglasJuego
import es.ucam.clubpadel.data.model.Zona
import es.ucam.clubpadel.data.repository.AuthRepository
import es.ucam.clubpadel.data.repository.ClubRepository
import es.ucam.clubpadel.data.repository.ConexionRepository
import es.ucam.clubpadel.data.repository.ErrorAuth
import es.ucam.clubpadel.data.repository.ErrorClub
import es.ucam.clubpadel.data.repository.Reloj
import es.ucam.clubpadel.data.repository.RelojDelSistema
import es.ucam.clubpadel.di.RepositoryModule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sustituye a `RepositoryModule` en todos los tests instrumentados: las pantallas reciben
 * repositorios en memoria y los tests no dependen de Firebase ni de la red.
 *
 * Los tests piden el falso con `@Inject lateinit var auth: FakeAuthRepository` para
 * prepararlo (por ejemplo, crear una cuenta antes de iniciar sesión).
 */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [RepositoryModule::class])
abstract class RepositoriosFalsosModule {

    @Binds
    abstract fun enlazarAuthRepository(impl: FakeAuthRepository): AuthRepository

    @Binds
    abstract fun enlazarClubRepository(impl: FakeClubRepository): ClubRepository

    @Binds
    abstract fun enlazarConexionRepository(impl: ConexionFalsa): ConexionRepository

    // En el emulador vale la hora real del móvil.
    @Binds
    abstract fun enlazarReloj(impl: RelojDelSistema): Reloj
}

/** [AuthRepository] en memoria para los tests instrumentados. */
@Singleton
class FakeAuthRepository @Inject constructor() : AuthRepository {

    /** email → contraseña de las cuentas creadas. */
    val cuentas = mutableMapOf<String, String>()

    override var usuarioActual: String? = null

    override val emailActual: String?
        get() = usuarioActual?.removePrefix("uid-")

    override suspend fun registrar(email: String, contrasena: String): Result<String> {
        if (email in cuentas) return Result.failure(ErrorAuth.EmailYaRegistrado())
        cuentas[email] = contrasena
        return Result.success("uid-$email".also { usuarioActual = it })
    }

    override suspend fun iniciarSesion(email: String, contrasena: String): Result<Unit> {
        if (cuentas[email] != contrasena) return Result.failure(ErrorAuth.CredencialesIncorrectas())
        usuarioActual = "uid-$email"
        return Result.success(Unit)
    }

    override fun cerrarSesion() {
        usuarioActual = null
    }

    override suspend fun eliminarCuentaActual(): Result<Unit> {
        usuarioActual = null
        return Result.success(Unit)
    }
}

/** [ClubRepository] en memoria para los tests instrumentados. */
@Singleton
class FakeClubRepository @Inject constructor() : ClubRepository {

    val club = MutableStateFlow(
        Club(nombreClub = "Club de prueba", dinero = 100L, ultimaRecogidaMillis = System.currentTimeMillis()),
    )
    val zonas = MutableStateFlow(ReglasJuego.zonasIniciales())
    val clubesCreados = mutableListOf<String>()
    val historial = MutableStateFlow<Map<LocalDate, RegistroDia>>(emptyMap())

    override fun observarHistorial(desde: LocalDate): Flow<List<RegistroDia>> =
        historial.map { dias -> dias.values.filter { it.fecha >= desde }.sortedBy { it.fecha } }

    override fun observarClub(): Flow<Club> = club

    override fun observarZonas(): Flow<List<Zona>> = zonas

    override suspend fun crearClub(nombreClub: String): Result<Unit> {
        clubesCreados += nombreClub
        return Result.success(Unit)
    }

    override suspend fun recogerCaja(): Result<Long> {
        val ahora = System.currentTimeMillis()
        val actual = club.value
        val porZona = actual.ultimaRecogidaMillis
            ?.let { ReglasJuego.pendientePorZona((ahora - it) / 1_000, zonas.value) }
            .orEmpty()
        val cobrado = porZona.values.sum()
        club.value = actual.copy(dinero = actual.dinero + cobrado, ultimaRecogidaMillis = ahora)
        val hoy = LocalDate.now()
        historial.value = historial.value + (hoy to (historial.value[hoy] ?: RegistroDia(hoy)).mas(porZona.filterValues { it > 0 }))
        sumarAlRanking(cobrado)
        return Result.success(cobrado)
    }

    override suspend fun mejorarZona(zonaId: String): Result<Unit> {
        val nivel = ReglasJuego.nivelDe(zonas.value, zonaId)
        val actual = club.value
        if (!ReglasJuego.puedeMejorar(actual.dinero, zonaId, nivel)) {
            return Result.failure(ErrorClub.SaldoInsuficiente())
        }
        club.value = actual.copy(dinero = actual.dinero - ReglasJuego.costeMejora(zonaId, nivel))
        zonas.value = zonas.value.map { if (it.id == zonaId) it.copy(nivel = nivel + 1) else it }
        return Result.success(Unit)
    }

    override suspend fun cambiarNotificaciones(activas: Boolean): Result<Unit> {
        club.value = club.value.copy(notificacionesActivas = activas)
        return Result.success(Unit)
    }

    override suspend fun cambiarEscudo(jpeg: ByteArray?): Result<Unit> {
        club.value = club.value.copy(escudo = jpeg)
        return Result.success(Unit)
    }

    /** El total ganado por club, como la colección `ranking` (HU-23). El propio es [MI_UID]. */
    val ranking = MutableStateFlow<Map<String, PuestoRanking>>(emptyMap())

    override fun observarRanking(limite: Int): Flow<List<PuestoRanking>> =
        ranking.map { clubes -> clubes.values.sortedByDescending { it.totalGanado }.take(limite) }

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

/** [ConexionRepository] que los tests ponen con o sin conexión cambiando [conectado]. */
@Singleton
class ConexionFalsa @Inject constructor() : ConexionRepository {
    val conectado = MutableStateFlow(true)

    override fun observarConexion(): Flow<Boolean> = conectado
}
