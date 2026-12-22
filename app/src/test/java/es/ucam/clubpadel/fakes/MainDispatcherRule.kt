package es.ucam.clubpadel.fakes

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Regla de JUnit que cambia `Dispatchers.Main` por un dispatcher de test.
 *
 * `viewModelScope` lanza sus corrutinas en `Dispatchers.Main`, que en la JVM no existe (es el
 * hilo principal de Android). Con esta regla las corrutinas del ViewModel se ejecutan en el
 * reloj virtual de `runTest`: avanzan cuando el test llama a `advanceUntilIdle()`.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = StandardTestDispatcher(),
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
