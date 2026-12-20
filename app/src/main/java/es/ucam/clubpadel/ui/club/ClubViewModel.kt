package es.ucam.clubpadel.ui.club

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.Club
import es.ucam.clubpadel.data.model.ReglasJuego
import es.ucam.clubpadel.data.model.Zona
import es.ucam.clubpadel.data.repository.ClubRepository
import es.ucam.clubpadel.data.repository.ErrorClub
import es.ucam.clubpadel.data.repository.Reloj
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel del juego, compartido por Inicio, Club, Detalle, Estadísticas y Perfil
 * (se obtiene con `viewModelDelGrafoJuego`).
 *
 * El estado sale de combinar tres flujos:
 * 1. **Datos:** el club y las zonas de Firestore en tiempo real (TT-12).
 * 2. **Tic:** la hora del [Reloj] una vez por segundo, para que la caja suba sola (HU-04).
 * 3. **Operaciones:** si hay una recogida o una mejora en marcha y su último error.
 *
 * Cada vez que cualquiera de los tres cambia, [construirEstado] calcula el estado entero con
 * `ReglasJuego`. `stateIn(WhileSubscribed(5_000))` hace que todo esto solo funcione mientras
 * alguna pantalla lo está mirando: con la app en segundo plano se para el contador y se
 * quitan las escuchas de Firestore. Los 5 segundos de margen evitan reiniciarlo al rotar.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ClubViewModel @Inject constructor(
    private val clubRepository: ClubRepository,
    private val reloj: Reloj,
) : ViewModel() {

    /** Cada vez que cambia, se vuelve a empezar a observar Firestore (botón Reintentar). */
    private val intentos = MutableStateFlow(0)

    private val operaciones = MutableStateFlow(Operaciones())

    private val datos: Flow<EstadoDatos> = intentos.flatMapLatest {
        combine<Club, List<Zona>, EstadoDatos>(clubRepository.observarClub(), clubRepository.observarZonas()) { club, zonas ->
            EstadoDatos.Listos(club, zonas)
        }
            .onStart { emit(EstadoDatos.Cargando) }
            .catch { error -> emit(EstadoDatos.Error(mensajeDe(error))) }
    }

    /** Emite la hora actual nada más empezar y después una vez por segundo. */
    private val tic: Flow<Long> = flow {
        while (true) {
            emit(reloj.ahoraMillis())
            delay(UN_SEGUNDO)
        }
    }

    val uiState: StateFlow<ClubUiState> = combine(datos, tic, operaciones, ::construirEstado)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ClubUiState())

    /**
     * Recoge la caja (HU-05). La transacción la hace el repositorio; aquí solo se evita lanzar
     * dos a la vez y se guarda el error si falla.
     *
     * Se mira `operaciones.value` y no `uiState.value`: `uiState` se recalcula un instante
     * después, y dos pulsaciones muy seguidas aún verían `recogiendo = false`.
     */
    fun recogerCaja() {
        if (operaciones.value.recogiendo || uiState.value.pendiente <= 0L) return
        operaciones.update { it.copy(recogiendo = true, errorOperacion = null) }
        viewModelScope.launch {
            val resultado = clubRepository.recogerCaja()
            operaciones.update {
                it.copy(recogiendo = false, errorOperacion = resultado.exceptionOrNull()?.let(::mensajeDe))
            }
        }
    }

    /**
     * Mejora una zona (HU-06). La usan el Detalle y, más adelante, el panel de la escena (HU-16).
     *
     * Si no hay saldo no se llama al repositorio (el botón ya está desactivado); aun así, la
     * transacción lo vuelve a comprobar con el dinero del servidor.
     */
    fun mejorarZona(zonaId: String) {
        val zona = uiState.value.zona(zonaId) ?: return
        if (operaciones.value.zonaMejorando != null || !zona.sePuedeMejorar) return
        operaciones.update { it.copy(zonaMejorando = zonaId, errorOperacion = null) }
        viewModelScope.launch {
            val resultado = clubRepository.mejorarZona(zonaId)
            operaciones.update {
                it.copy(zonaMejorando = null, errorOperacion = resultado.exceptionOrNull()?.let(::mensajeDe))
            }
        }
    }

    /** Vuelve a cargar el club después de un error. */
    fun reintentar() {
        intentos.update { it + 1 }
    }

    /** La pantalla ya ha enseñado el error de la última operación. */
    fun errorMostrado() {
        operaciones.update { it.copy(errorOperacion = null) }
    }

    private fun construirEstado(datos: EstadoDatos, ahoraMillis: Long, operaciones: Operaciones): ClubUiState =
        when (datos) {
            EstadoDatos.Cargando -> ClubUiState(cargando = true)
            is EstadoDatos.Error -> ClubUiState(cargando = false, error = datos.mensaje)
            is EstadoDatos.Listos -> estadoDelClub(datos.club, datos.zonas, ahoraMillis, operaciones)
        }

    private fun estadoDelClub(club: Club, zonas: List<Zona>, ahoraMillis: Long, operaciones: Operaciones): ClubUiState {
        // Sin hora de última recogida (aún no ha llegado del servidor), la caja cuenta como vacía.
        val segundosDesdeRecogida = club.ultimaRecogidaMillis?.let { (ahoraMillis - it) / 1_000 } ?: 0L
        val nivelPistas = ReglasJuego.nivelDe(zonas, ReglasJuego.PISTAS)
        val nivelRecepcion = ReglasJuego.nivelDe(zonas, ReglasJuego.RECEPCION)
        return ClubUiState(
            cargando = false,
            nombreClub = club.nombreClub,
            dinero = club.dinero,
            zonas = zonas.map { it.comoZonaUi(club.dinero) },
            ingresosPorSegundo = ReglasJuego.ingresosTotalesPorSegundo(zonas),
            pendiente = ReglasJuego.pendiente(segundosDesdeRecogida, zonas),
            topeCaja = ReglasJuego.topeMonedas(zonas),
            jugadoresEnPista = ReglasJuego.jugadoresEnPista(nivelPistas),
            visitantes = ReglasJuego.visitantes(nivelPistas, nivelRecepcion),
            recogiendo = operaciones.recogiendo,
            zonaMejorando = operaciones.zonaMejorando,
            errorOperacion = operaciones.errorOperacion,
        )
    }

    private fun Zona.comoZonaUi(dinero: Long): ZonaUi {
        val coste = ReglasJuego.costeMejora(id, nivel)
        val esRecepcion = id == ReglasJuego.RECEPCION
        return ZonaUi(
            id = id,
            nivel = nivel,
            ingresosPorSegundo = ReglasJuego.ingresosPorSegundo(id, nivel),
            ingresosSiguienteNivel = ReglasJuego.ingresosPorSegundo(id, nivel + 1),
            costeMejora = coste,
            sePuedeMejorar = ReglasJuego.puedeMejorar(dinero, id, nivel),
            faltanParaMejorar = (coste - dinero).coerceAtLeast(0L),
            horasDeCaja = if (esRecepcion) ReglasJuego.topeSegundos(nivel) / SEGUNDOS_POR_HORA else 0L,
            horasDeCajaSiguienteNivel = if (esRecepcion) ReglasJuego.topeSegundos(nivel + 1) / SEGUNDOS_POR_HORA else 0L,
        )
    }

    @StringRes
    private fun mensajeDe(error: Throwable): Int = when (error) {
        is ErrorClub.SinConexion -> R.string.error_sin_conexion
        is ErrorClub.ClubNoEncontrado -> R.string.error_club_no_encontrado
        is ErrorClub.SinSesion -> R.string.error_sin_sesion
        is ErrorClub.SaldoInsuficiente -> R.string.error_saldo_insuficiente
        is ErrorClub.ZonaNoEncontrada -> R.string.error_zona_no_encontrada
        else -> R.string.error_desconocido
    }

    /** Lo que llega de Firestore: cargando, los datos o un error. */
    private sealed interface EstadoDatos {
        data object Cargando : EstadoDatos
        data class Listos(val club: Club, val zonas: List<Zona>) : EstadoDatos
        data class Error(@param:StringRes val mensaje: Int) : EstadoDatos
    }

    /** Operaciones en marcha y el error de la última. */
    private data class Operaciones(
        val recogiendo: Boolean = false,
        val zonaMejorando: String? = null,
        @param:StringRes val errorOperacion: Int? = null,
    )

    private companion object {
        const val UN_SEGUNDO = 1_000L
        const val SEGUNDOS_POR_HORA = 3_600L
    }
}
