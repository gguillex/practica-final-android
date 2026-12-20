package es.ucam.clubpadel.ui.club

import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.ReglasJuego
import es.ucam.clubpadel.data.model.ReglasJuego.PISTAS
import es.ucam.clubpadel.data.model.ReglasJuego.RECEPCION
import es.ucam.clubpadel.data.repository.ErrorClub
import es.ucam.clubpadel.fakes.FakeClubRepository
import es.ucam.clubpadel.fakes.MainDispatcherRule
import es.ucam.clubpadel.fakes.RelojFalso
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Tests de `ClubViewModel` con un repositorio falso y un reloj falso.
 *
 * Ojo: el contador del ViewModel late cada segundo para siempre, así que aquí no se usa
 * `advanceUntilIdle()` (nunca acabaría). Se avanza el tiempo a mano con `advanceTimeBy` y se
 * ejecuta lo pendiente con `runCurrent()`.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ClubViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repositorio = FakeClubRepository()

    private lateinit var viewModel: ClubViewModel

    private val estado get() = viewModel.uiState.value

    /**
     * Crea el ViewModel y se suscribe a su estado, como haría una pantalla. Sin suscriptor,
     * `WhileSubscribed` no arranca nada.
     */
    private fun TestScope.abrirPantalla(segundosDesdeRecogida: Long = 0L) {
        val reloj = RelojFalso(testScheduler)
        repositorio.club.value = repositorio.club.value.copy(
            ultimaRecogidaMillis = RelojFalso.INICIO - segundosDesdeRecogida * 1_000,
        )
        viewModel = ClubViewModel(repositorio, reloj)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        runCurrent()
    }

    private fun TestScope.pasanSegundos(segundos: Long) {
        advanceTimeBy(segundos * 1_000)
        runCurrent()
    }

    // --- Carga (TT-12) y estados (HU-09) ---

    @Test
    fun `antes de suscribirse el estado es cargando`() {
        viewModel = ClubViewModel(repositorio, RelojFalso(mainDispatcherRule.dispatcher.scheduler))
        assertTrue(estado.cargando)
    }

    @Test
    fun `al abrir se muestran los datos del club`() = runTest {
        abrirPantalla()

        assertFalse(estado.cargando)
        assertNull(estado.error)
        assertEquals("Club de prueba", estado.nombreClub)
        assertEquals(100L, estado.dinero)
        assertEquals(ReglasJuego.ZONAS, estado.zonas.map { it.id })
        assertEquals(11L, estado.ingresosPorSegundo)
    }

    @Test
    fun `un cambio en Firestore aparece sin recargar`() = runTest {
        abrirPantalla()

        // Cuando alguien cambia el dinero en la consola
        repositorio.club.value = repositorio.club.value.copy(dinero = 5_000L)
        runCurrent()

        // Entonces la pantalla lo ve
        assertEquals(5_000L, estado.dinero)
    }

    @Test
    fun `sin conexion se muestra el error y reintentar vuelve a cargar`() = runTest {
        // Dado que Firestore no responde
        repositorio.errorAlObservar = ErrorClub.SinConexion()
        abrirPantalla()

        assertFalse(estado.cargando)
        assertEquals(R.string.error_sin_conexion, estado.error)

        // Cuando vuelve la red y se pulsa Reintentar
        repositorio.errorAlObservar = null
        viewModel.reintentar()
        runCurrent()

        // Entonces se cargan los datos
        assertNull(estado.error)
        assertEquals("Club de prueba", estado.nombreClub)
    }

    @Test
    fun `si el club no existe se explica al jugador`() = runTest {
        repositorio.errorAlObservar = ErrorClub.ClubNoEncontrado()
        abrirPantalla()

        assertEquals(R.string.error_club_no_encontrado, estado.error)
    }

    // --- HU-04: caja pendiente ---

    @Test
    fun `una hora despues de recoger la caja tiene una hora de ingresos`() = runTest {
        // Dada una última recogida hace 1 hora
        abrirPantalla(segundosDesdeRecogida = 3_600L)

        // Entonces veo lo acumulado: 3600 s · 11 monedas/s
        assertEquals(39_600L, estado.pendiente)
        assertFalse(estado.cajaLlena)
    }

    @Test
    fun `el contador sube cada segundo`() = runTest {
        abrirPantalla(segundosDesdeRecogida = 3_600L)

        pasanSegundos(1)
        assertEquals(39_611L, estado.pendiente)

        pasanSegundos(1)
        assertEquals(39_622L, estado.pendiente)
    }

    @Test
    fun `el contador no pasa del tope`() = runTest {
        // Dado un club con recepción en nivel 1 (tope de 2 horas) que recogió hace 1 h 59 min 59 s
        abrirPantalla(segundosDesdeRecogida = 7_199L)
        assertFalse(estado.cajaLlena)

        // Cuando pasan unos segundos más
        pasanSegundos(5)

        // Entonces la caja se queda en el tope
        assertEquals(7_200L * 11L, estado.pendiente)
        assertEquals(estado.topeCaja, estado.pendiente)
        assertTrue(estado.cajaLlena)
        assertEquals(1f, estado.progresoCaja)
    }

    @Test
    fun `sin hora de ultima recogida la caja esta vacia`() = runTest {
        abrirPantalla()
        repositorio.club.value = repositorio.club.value.copy(ultimaRecogidaMillis = null)
        runCurrent()

        assertEquals(0L, estado.pendiente)
        assertFalse(estado.sePuedeRecoger)
    }

    @Test
    fun `jugadores y visitantes salen de los niveles`() = runTest {
        repositorio.zonas.value = ReglasJuego.zonasIniciales().map {
            when (it.id) {
                PISTAS -> it.copy(nivel = 3)
                RECEPCION -> it.copy(nivel = 2)
                else -> it
            }
        }
        abrirPantalla()

        assertEquals(12, estado.jugadoresEnPista)
        assertEquals(16, estado.visitantes)
    }
}
