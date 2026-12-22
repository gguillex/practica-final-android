package es.ucam.clubpadel.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.ucam.clubpadel.data.repository.ConexionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * Estado de la conexión para el aviso global de `ClubPadelApp` (HU-19).
 *
 * Empieza en `true` para que el aviso no parpadee al abrir la app mientras llega el primer valor.
 */
@HiltViewModel
class ConexionViewModel @Inject constructor(
    conexionRepository: ConexionRepository,
) : ViewModel() {

    val conectado: StateFlow<Boolean> = conexionRepository.observarConexion()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)
}
