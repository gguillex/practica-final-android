package es.ucam.clubpadel.ui.estadisticas

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.ucam.clubpadel.data.model.RegistroDia
import es.ucam.clubpadel.data.model.ReglasJuego
import es.ucam.clubpadel.data.repository.ClubRepository
import es.ucam.clubpadel.data.repository.Reloj
import es.ucam.clubpadel.data.repository.hoy
import es.ucam.clubpadel.ui.components.mensajeDeErrorClub
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import javax.inject.Inject

/**
 * Estado de Estadísticas (HU-12). Los valores por defecto representan "cargando".
 *
 * @property dias siempre 7, del más antiguo a hoy. Un día sin recogidas tiene `total = 0`.
 * @property repartoPorZona las zonas que han generado algo en la semana, de mayor a menor.
 */
data class EstadisticasUiState(
    val cargando: Boolean = true,
    @param:StringRes val error: Int? = null,
    val dias: List<DiaUi> = emptyList(),
    val repartoPorZona: List<PorcentajeZona> = emptyList(),
) {
    /** El día con más ingresos: es la barra más alta del gráfico. */
    val maximo: Long get() = dias.maxOfOrNull { it.total } ?: 0L

    /** Para la lista "Lo ganado cada día": solo los días con ingresos, del más reciente al más antiguo. */
    val diasConIngresos: List<DiaUi> get() = dias.filter { it.total > 0 }.reversed()
}

/** Un día del gráfico. */
data class DiaUi(val fecha: LocalDate, val total: Long, val esHoy: Boolean = false, val esAyer: Boolean = false)

/** Lo que ha aportado una zona en la semana: sus monedas y su porcentaje del total (redondeado). */
data class PorcentajeZona(val zonaId: String, val monedas: Long, val porcentaje: Int)

/**
 * ViewModel de Estadísticas: observa el historial de los últimos 7 días y lo convierte en las
 * barras del gráfico, el reparto por zona y la lista diaria.
 *
 * Tiene su propio ViewModel (no usa `ClubViewModel`) porque solo esta pantalla necesita el
 * historial: así no se escucha esa colección mientras se juega en Inicio.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class EstadisticasViewModel @Inject constructor(
    private val clubRepository: ClubRepository,
    private val reloj: Reloj,
) : ViewModel() {

    /** Cada vez que cambia se vuelve a observar el historial (botón Reintentar). */
    private val intentos = MutableStateFlow(0)

    val uiState: StateFlow<EstadisticasUiState> = intentos
        .flatMapLatest {
            val hoy = reloj.hoy()
            clubRepository.observarHistorial(desde = hoy.minusDays(DIAS - 1))
                .map { registros -> construirEstado(registros, hoy) }
                .onStart { emit(EstadisticasUiState(cargando = true)) }
                .catch { error -> emit(EstadisticasUiState(cargando = false, error = mensajeDeErrorClub(error))) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadisticasUiState())

    fun reintentar() {
        intentos.update { it + 1 }
    }

    private fun construirEstado(registros: List<RegistroDia>, hoy: LocalDate): EstadisticasUiState {
        val porFecha = registros.associateBy { it.fecha }
        // Se recorren los 7 días, haya registro o no: los días sin recogida salen a 0.
        val dias = (DIAS - 1 downTo 0).map { atras ->
            val fecha = hoy.minusDays(atras)
            DiaUi(fecha = fecha, total = porFecha[fecha]?.total ?: 0L, esHoy = atras == 0L, esAyer = atras == 1L)
        }
        return EstadisticasUiState(cargando = false, dias = dias, repartoPorZona = reparto(registros))
    }

    /** Suma lo de cada zona en la semana y calcula su porcentaje, redondeado al entero más cercano. */
    private fun reparto(registros: List<RegistroDia>): List<PorcentajeZona> {
        val porZona = ReglasJuego.ZONAS.associateWith { zona -> registros.sumOf { it.porZona[zona] ?: 0L } }
            .filterValues { it > 0 }
        val total = porZona.values.sum()
        if (total == 0L) return emptyList()
        return porZona
            .map { (zona, monedas) -> PorcentajeZona(zona, monedas, ((monedas * 100 + total / 2) / total).toInt()) }
            .sortedByDescending { it.monedas }
    }

    private companion object {
        const val DIAS = 7L
    }
}
