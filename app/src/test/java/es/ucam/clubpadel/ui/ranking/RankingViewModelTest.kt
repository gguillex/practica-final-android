package es.ucam.clubpadel.ui.ranking

import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.PuestoRanking
import es.ucam.clubpadel.data.repository.ErrorClub
import es.ucam.clubpadel.fakes.FakeClubRepository
import es.ucam.clubpadel.fakes.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** HU-23: los 20 primeros clubes, con el propio marcado, y los estados de carga, vacío y error. */
@OptIn(ExperimentalCoroutinesApi::class)
class RankingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repositorio = FakeClubRepository()
    private lateinit var viewModel: RankingViewModel
    private val estado get() = viewModel.uiState.value

    private fun guardar(vararg puestos: PuestoRanking) {
        repositorio.ranking.value = puestos.associateBy { it.id }
    }

    private fun TestScope.abrirPantalla() {
        viewModel = RankingViewModel(repositorio)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        runCurrent()
    }

    @Test
    fun `antes de suscribirse el estado es cargando`() {
        viewModel = RankingViewModel(repositorio)

        assertTrue(estado.cargando)
        assertFalse(estado.vacio)
    }

    @Test
    fun `los clubes salen de mayor a menor con el propio marcado`() = runTest {
        guardar(
            PuestoRanking("a", "Tercero", 100L),
            PuestoRanking("yo", "El mío", 500L, esPropio = true),
            PuestoRanking("b", "Primero", 900L),
        )
        abrirPantalla()

        assertFalse(estado.cargando)
        assertEquals(listOf("Primero", "El mío", "Tercero"), estado.puestos.map { it.nombreClub })
        assertEquals(1, estado.puestos.indexOfFirst { it.esPropio })
        assertFalse(estado.faltaElPropio)
    }

    @Test
    fun `solo se muestran los 20 primeros y se sabe si falta el propio`() = runTest {
        val otros = (1..25).map { PuestoRanking("c$it", "Club $it", it * 1_000L) }
        guardar(*otros.toTypedArray(), PuestoRanking("yo", "El mío", 1L, esPropio = true))
        abrirPantalla()

        assertEquals(20, estado.puestos.size)
        assertEquals("Club 25", estado.puestos.first().nombreClub)
        assertEquals("Club 6", estado.puestos.last().nombreClub)
        assertTrue(estado.faltaElPropio)
    }

    @Test
    fun `sin clubes el ranking esta vacio y no es un error`() = runTest {
        abrirPantalla()

        assertTrue(estado.vacio)
        assertNull(estado.error)
        assertFalse(estado.faltaElPropio)
    }

    @Test
    fun `sin conexion se muestra el error y reintentar vuelve a cargar`() = runTest {
        repositorio.errorAlObservar = ErrorClub.SinConexion()
        abrirPantalla()
        assertEquals(R.string.error_sin_conexion, estado.error)
        assertFalse(estado.vacio)

        repositorio.errorAlObservar = null
        guardar(PuestoRanking("a", "Uno", 10L))
        viewModel.reintentar()
        runCurrent()

        assertNull(estado.error)
        assertEquals(1, estado.puestos.size)
    }

    @Test
    fun `si otro club adelanta al propio la lista cambia sin recargar`() = runTest {
        guardar(PuestoRanking("yo", "El mío", 500L, esPropio = true), PuestoRanking("a", "Otro", 400L))
        abrirPantalla()
        assertTrue(estado.puestos.first().esPropio)

        guardar(PuestoRanking("yo", "El mío", 500L, esPropio = true), PuestoRanking("a", "Otro", 600L))
        runCurrent()

        assertEquals("Otro", estado.puestos.first().nombreClub)
    }
}
