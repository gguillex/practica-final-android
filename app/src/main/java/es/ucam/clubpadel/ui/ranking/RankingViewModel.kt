package es.ucam.clubpadel.ui.ranking

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.ucam.clubpadel.data.model.PuestoRanking
import es.ucam.clubpadel.data.repository.ClubRepository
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
import javax.inject.Inject

/**
 * Estado del Ranking (HU-23). Los valores por defecto representan "cargando".
 *
 * @property puestos los primeros clubes, del que más ha ganado al que menos. El puesto de cada
 * uno es su posición en la lista más 1.
 */
data class RankingUiState(
    val cargando: Boolean = true,
    @param:StringRes val error: Int? = null,
    val puestos: List<PuestoRanking> = emptyList(),
) {
    /** Se ha cargado bien, pero todavía ningún club ha recogido la caja. */
    val vacio: Boolean get() = !cargando && error == null && puestos.isEmpty()

    /** El club del jugador no sale en la lista: aún no ha recogido o está más abajo. */
    val faltaElPropio: Boolean get() = puestos.isNotEmpty() && puestos.none { it.esPropio }
}

/**
 * ViewModel del Ranking: observa los primeros clubes en tiempo real.
 *
 * Tiene su propio ViewModel, como Estadísticas, para que la colección `ranking` solo se escuche
 * con esta pantalla abierta.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class RankingViewModel @Inject constructor(
    private val clubRepository: ClubRepository,
) : ViewModel() {

    /** Cada vez que cambia se vuelve a observar el ranking (botón Reintentar). */
    private val intentos = MutableStateFlow(0)

    val uiState: StateFlow<RankingUiState> = intentos
        .flatMapLatest {
            clubRepository.observarRanking(limite = PUESTOS)
                .map { puestos -> RankingUiState(cargando = false, puestos = puestos) }
                .onStart { emit(RankingUiState(cargando = true)) }
                .catch { error -> emit(RankingUiState(cargando = false, error = mensajeDeErrorClub(error))) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RankingUiState())

    fun reintentar() {
        intentos.update { it + 1 }
    }

    companion object {
        /** Clubes que se enseñan. Firestore cobra una lectura por documento: así son 20 como mucho. */
        const val PUESTOS = 20
    }
}
