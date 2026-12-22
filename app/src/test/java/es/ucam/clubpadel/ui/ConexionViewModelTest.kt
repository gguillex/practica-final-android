package es.ucam.clubpadel.ui

import es.ucam.clubpadel.fakes.ConexionFalsa
import es.ucam.clubpadel.fakes.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** HU-19: el aviso global sigue al estado de la red. */
@OptIn(ExperimentalCoroutinesApi::class)
class ConexionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val conexion = ConexionFalsa()
    // lazy: se crea dentro del test, cuando la regla ya ha cambiado Dispatchers.Main.
    private val viewModel by lazy { ConexionViewModel(conexion) }

    @Test
    fun `empieza conectado para que el aviso no parpadee al abrir`() {
        assertTrue(viewModel.conectado.value)
    }

    @Test
    fun `sin red el aviso se enciende y al volver se apaga`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.conectado.collect {} }

        conexion.conectado.value = false
        runCurrent()
        assertFalse(viewModel.conectado.value)

        conexion.conectado.value = true
        runCurrent()
        assertTrue(viewModel.conectado.value)
    }
}
