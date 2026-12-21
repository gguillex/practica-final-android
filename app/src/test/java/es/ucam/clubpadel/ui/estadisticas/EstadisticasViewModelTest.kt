package es.ucam.clubpadel.ui.estadisticas

import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.RegistroDia
import es.ucam.clubpadel.data.model.ReglasJuego.ACADEMIA
import es.ucam.clubpadel.data.model.ReglasJuego.PISTAS
import es.ucam.clubpadel.data.model.ReglasJuego.TIENDA
import es.ucam.clubpadel.data.repository.ErrorClub
import es.ucam.clubpadel.fakes.FakeClubRepository
import es.ucam.clubpadel.fakes.MainDispatcherRule
import es.ucam.clubpadel.fakes.RelojFalso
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
import java.time.LocalDate

/**
 * Criterios de aceptación de HU-12: 7 días en el gráfico (los días sin recogida a 0),
 * reparto por zona y lista diaria.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class EstadisticasViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repositorio = FakeClubRepository()
    private lateinit var viewModel: EstadisticasViewModel
    private val estado get() = viewModel.uiState.value

    /** El reloj falso empieza el 1 de enero de 2027 (UTC). */
    private val hoy = LocalDate.of(2027, 1, 1)

    private fun guardar(vararg registros: RegistroDia) {
        repositorio.historial.value = registros.associateBy { it.fecha }
    }

    private fun TestScope.abrirPantalla() {
        viewModel = EstadisticasViewModel(repositorio, RelojFalso(testScheduler))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        runCurrent()
    }

    @Test
    fun `sin historial salen 7 dias a cero acabando hoy`() = runTest {
        abrirPantalla()

        assertFalse(estado.cargando)
        assertEquals(7, estado.dias.size)
        assertTrue(estado.dias.all { it.total == 0L })
        assertEquals(hoy.minusDays(6), estado.dias.first().fecha)
        assertEquals(hoy, estado.dias.last().fecha)
        assertTrue(estado.dias.last().esHoy)
        assertTrue(estado.dias[5].esAyer)
        assertTrue(estado.repartoPorZona.isEmpty())
        assertTrue(estado.diasConIngresos.isEmpty())
    }

    @Test
    fun `cada dia muestra su total y los dias sin recogida salen a cero`() = runTest {
        guardar(
            RegistroDia(hoy, total = 1_000L, porZona = mapOf(PISTAS to 1_000L)),
            RegistroDia(hoy.minusDays(2), total = 400L, porZona = mapOf(PISTAS to 400L)),
        )
        abrirPantalla()

        assertEquals(listOf(0L, 0L, 0L, 0L, 400L, 0L, 1_000L), estado.dias.map { it.total })
        assertEquals(1_000L, estado.maximo)
    }

    @Test
    fun `los dias de hace mas de una semana no cuentan`() = runTest {
        guardar(RegistroDia(hoy.minusDays(7), total = 9_999L, porZona = mapOf(PISTAS to 9_999L)))
        abrirPantalla()

        assertTrue(estado.dias.all { it.total == 0L })
    }

    @Test
    fun `el reparto suma la semana por zona y lo ordena de mayor a menor`() = runTest {
        guardar(
            RegistroDia(hoy, total = 600L, porZona = mapOf(PISTAS to 400L, ACADEMIA to 200L)),
            RegistroDia(hoy.minusDays(1), total = 400L, porZona = mapOf(PISTAS to 180L, ACADEMIA to 30L, TIENDA to 190L)),
        )
        abrirPantalla()

        assertEquals(listOf(PISTAS, ACADEMIA, TIENDA), estado.repartoPorZona.map { it.zonaId })
        assertEquals(listOf(58, 23, 19), estado.repartoPorZona.map { it.porcentaje })
    }

    @Test
    fun `la lista diaria tiene solo los dias con ingresos, el mas reciente primero`() = runTest {
        guardar(
            RegistroDia(hoy.minusDays(3), total = 50L, porZona = mapOf(PISTAS to 50L)),
            RegistroDia(hoy, total = 10L, porZona = mapOf(PISTAS to 10L)),
        )
        abrirPantalla()

        assertEquals(listOf(hoy, hoy.minusDays(3)), estado.diasConIngresos.map { it.fecha })
    }

    @Test
    fun `una recogida nueva aparece sin recargar`() = runTest {
        abrirPantalla()

        guardar(RegistroDia(hoy, total = 77L, porZona = mapOf(PISTAS to 77L)))
        runCurrent()

        assertEquals(77L, estado.dias.last().total)
    }

    @Test
    fun `si falla la carga se muestra el error y reintentar vuelve a cargar`() = runTest {
        repositorio.errorAlObservar = ErrorClub.SinConexion()
        abrirPantalla()
        assertEquals(R.string.error_sin_conexion, estado.error)

        repositorio.errorAlObservar = null
        viewModel.reintentar()
        runCurrent()

        assertNull(estado.error)
        assertEquals(7, estado.dias.size)
    }
}
