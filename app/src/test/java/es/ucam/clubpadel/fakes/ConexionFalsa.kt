package es.ucam.clubpadel.fakes

import es.ucam.clubpadel.data.repository.ConexionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** [ConexionRepository] falso: el test simula el modo avión con `conectado.value = false`. */
class ConexionFalsa : ConexionRepository {
    val conectado = MutableStateFlow(true)

    override fun observarConexion(): Flow<Boolean> = conectado
}
