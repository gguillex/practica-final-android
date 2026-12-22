package es.ucam.clubpadel.ui.club

import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.ReglasJuego
import es.ucam.clubpadel.data.model.ReglasJuego.CAFETERIA
import es.ucam.clubpadel.data.model.ReglasJuego.PISTAS
import es.ucam.clubpadel.data.model.ReglasJuego.RECEPCION
import es.ucam.clubpadel.data.repository.ErrorClub
import es.ucam.clubpadel.fakes.ConexionFalsa
import es.ucam.clubpadel.fakes.FakeClubRepository
import es.ucam.clubpadel.fakes.MainDispatcherRule
import es.ucam.clubpadel.fakes.ProgramadorAvisosFalso
import es.ucam.clubpadel.fakes.RelojFalso
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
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

    private val avisos = ProgramadorAvisosFalso()

    private val conexion = ConexionFalsa()

    private lateinit var viewModel: ClubViewModel

    private val estado get() = viewModel.uiState.value

    /**
     * Crea el ViewModel y se suscribe a su estado, como haría una pantalla. Sin suscriptor,
     * `WhileSubscribed` no arranca nada.
     */
    private fun TestScope.abrirPantalla(segundosDesdeRecogida: Long = 0L) {
        val reloj = RelojFalso(testScheduler)
        repositorio.reloj = reloj
        repositorio.club.value = repositorio.club.value.copy(
            ultimaRecogidaMillis = RelojFalso.INICIO - segundosDesdeRecogida * 1_000,
        )
        viewModel = ClubViewModel(repositorio, reloj, avisos, conexion)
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
        viewModel = ClubViewModel(repositorio, RelojFalso(mainDispatcherRule.dispatcher.scheduler), avisos, conexion)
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

    // --- HU-05: recoger la caja ---

    @Test
    fun `recoger suma lo pendiente al dinero y vacia la caja`() = runTest {
        // Dada una caja con una hora de ingresos
        abrirPantalla(segundosDesdeRecogida = 3_600L)

        // Cuando pulso Recoger
        viewModel.recogerCaja()
        runCurrent()

        // Entonces el dinero sube lo pendiente y la caja vuelve a 0
        assertEquals(100L + 39_600L, estado.dinero)
        assertEquals(0L, estado.pendiente)
        assertFalse(estado.recogiendo)
    }

    @Test
    fun `dos recogidas el mismo dia suman en el historial en total y por zona`() = runTest {
        // HU-11: una hora de caja (11 monedas/s) y, 10 segundos después, otra recogida
        abrirPantalla(segundosDesdeRecogida = 3_600L)
        viewModel.recogerCaja()
        runCurrent()
        pasanSegundos(10)
        viewModel.recogerCaja()
        runCurrent()

        val hoy = repositorio.historial.value.values.single()
        assertEquals(39_600L + 110L, hoy.total)
        assertEquals(18_000L + 50L, hoy.porZona[PISTAS])
        assertEquals(7_200L + 20L, hoy.porZona[CAFETERIA])
        // Recepción no genera dinero: no aparece en el reparto
        assertNull(hoy.porZona[RECEPCION])
    }

    @Test
    fun `tras recoger la caja vuelve a llenarse`() = runTest {
        abrirPantalla(segundosDesdeRecogida = 3_600L)
        viewModel.recogerCaja()
        runCurrent()

        pasanSegundos(10)

        assertEquals(110L, estado.pendiente)
    }

    @Test
    fun `dos pulsaciones rapidas solo recogen una vez`() = runTest {
        abrirPantalla(segundosDesdeRecogida = 3_600L)

        viewModel.recogerCaja()
        viewModel.recogerCaja()
        runCurrent()

        assertEquals(1, repositorio.llamadasARecoger)
        assertEquals(100L + 39_600L, estado.dinero)
    }

    @Test
    fun `mientras recoge el boton queda desactivado`() = runTest {
        // Dado un servidor que tarda medio segundo en responder
        repositorio.demoraAlRecoger = 500L
        abrirPantalla(segundosDesdeRecogida = 3_600L)

        // Cuando pulso Recoger
        viewModel.recogerCaja()
        runCurrent()

        // Entonces, mientras espera, no se puede volver a recoger
        assertTrue(estado.recogiendo)
        assertFalse(estado.sePuedeRecoger)

        // Y al responder el servidor, se vuelve a poder
        advanceTimeBy(500L)
        runCurrent()
        assertFalse(estado.recogiendo)
        assertEquals(100L + 39_600L, estado.dinero)
    }

    @Test
    fun `con la caja vacia no se llama al repositorio`() = runTest {
        abrirPantalla(segundosDesdeRecogida = 0L)

        viewModel.recogerCaja()
        runCurrent()

        assertFalse(estado.sePuedeRecoger)
        assertEquals(0, repositorio.llamadasARecoger)
    }

    @Test
    fun `si recoger falla se avisa y el dinero no cambia`() = runTest {
        repositorio.errorAlRecoger = ErrorClub.SinConexion()
        abrirPantalla(segundosDesdeRecogida = 3_600L)

        viewModel.recogerCaja()
        runCurrent()

        assertEquals(R.string.error_sin_conexion, estado.errorOperacion)
        assertEquals(100L, estado.dinero)
        assertFalse(estado.recogiendo)

        // Cuando la pantalla ya lo ha enseñado, se limpia
        viewModel.errorMostrado()
        runCurrent()
        assertNull(estado.errorOperacion)
    }

    // --- HU-06: mejorar una zona ---

    @Test
    fun `con saldo suficiente mejorar sube el nivel y descuenta el coste`() = runTest {
        // Dado un club con 100 monedas y la caja vacía; la cafetería cuesta 80 · 1,15 = 92
        abrirPantalla()
        assertEquals(92L, estado.zona(CAFETERIA)?.costeMejora)
        assertTrue(estado.zona(CAFETERIA)?.sePuedeMejorar == true)

        // Cuando mejoro la cafetería
        viewModel.mejorarZona(CAFETERIA)
        runCurrent()

        // Entonces sube a nivel 2, se descuenta el coste y ganan más ingresos
        assertEquals(2, estado.zona(CAFETERIA)?.nivel)
        assertEquals(8L, estado.dinero)
        assertEquals(4L, estado.zona(CAFETERIA)?.ingresosPorSegundo)
        assertEquals(13L, estado.ingresosPorSegundo)
        assertNull(estado.zonaMejorando)
    }

    @Test
    fun `sin saldo el boton esta desactivado y no se llama al repositorio`() = runTest {
        // Dado que las pistas cuestan 230 y solo hay 100
        abrirPantalla()
        assertFalse(estado.zona(PISTAS)?.sePuedeMejorar == true)

        // Cuando se intenta mejorar igualmente
        viewModel.mejorarZona(PISTAS)
        runCurrent()

        // Entonces no se hace nada
        assertEquals(0, repositorio.llamadasAMejorar)
        assertEquals(1, estado.zona(PISTAS)?.nivel)
        assertEquals(100L, estado.dinero)
    }

    @Test
    fun `con el saldo justo se puede mejorar y el saldo queda a cero`() = runTest {
        repositorio.club.value = repositorio.club.value.copy(dinero = 92L)
        abrirPantalla()

        viewModel.mejorarZona(CAFETERIA)
        runCurrent()

        assertEquals(0L, estado.dinero)
        assertEquals(2, estado.zona(CAFETERIA)?.nivel)
    }

    @Test
    fun `si el servidor dice que no hay saldo se avisa y el saldo no queda negativo`() = runTest {
        // Dado que entretanto se gastó el dinero desde otro móvil
        repositorio.errorAlMejorar = ErrorClub.SaldoInsuficiente()
        abrirPantalla()

        viewModel.mejorarZona(CAFETERIA)
        runCurrent()

        assertEquals(R.string.error_saldo_insuficiente, estado.errorOperacion)
        assertEquals(100L, estado.dinero)
        assertTrue(estado.dinero >= 0)
    }

    @Test
    fun `mejorar recoge antes la caja para que el nivel nuevo cuente desde ahora`() = runTest {
        // Dados 10 segundos en la caja (110 monedas)
        abrirPantalla(segundosDesdeRecogida = 10L)
        assertEquals(110L, estado.pendiente)

        viewModel.mejorarZona(CAFETERIA)
        runCurrent()

        // Entonces el dinero es 100 − 92 + 110 y la caja empieza de cero
        assertEquals(118L, estado.dinero)
        assertEquals(0L, estado.pendiente)
    }

    @Test
    fun `dos pulsaciones rapidas en mejorar solo mejoran una vez`() = runTest {
        repositorio.club.value = repositorio.club.value.copy(dinero = 1_000L)
        abrirPantalla()

        viewModel.mejorarZona(CAFETERIA)
        viewModel.mejorarZona(CAFETERIA)
        runCurrent()

        assertEquals(1, repositorio.llamadasAMejorar)
        assertEquals(2, estado.zona(CAFETERIA)?.nivel)
    }

    @Test
    fun `mejorar recepcion sube el tope de la caja`() = runTest {
        repositorio.club.value = repositorio.club.value.copy(dinero = 1_000L)
        abrirPantalla()
        assertEquals(7_200L * 11L, estado.topeCaja)

        viewModel.mejorarZona(RECEPCION)
        runCurrent()

        assertEquals(2 * 7_200L * 11L, estado.topeCaja)
    }

    // --- HU-08: datos del Detalle ---

    @Test
    fun `el detalle sabe cuanto falta para la mejora`() = runTest {
        // Las pistas cuestan 230 y hay 100
        abrirPantalla()

        val pistas = estado.zona(PISTAS)
        assertEquals(130L, pistas?.faltanParaMejorar)
        assertEquals(5L, pistas?.ingresosPorSegundo)
        assertEquals(10L, pistas?.ingresosSiguienteNivel)
        assertEquals(0L, estado.zona(CAFETERIA)?.faltanParaMejorar)
    }

    @Test
    fun `la recepcion muestra las horas de caja en lugar de ingresos`() = runTest {
        abrirPantalla()

        val recepcion = estado.zona(RECEPCION)
        assertEquals(2L, recepcion?.horasDeCaja)
        assertEquals(4L, recepcion?.horasDeCajaSiguienteNivel)
        assertEquals(0L, estado.zona(PISTAS)?.horasDeCaja)
    }

    @Test
    fun `una zona que no existe no hace nada`() = runTest {
        abrirPantalla()

        viewModel.mejorarZona("piscina")
        runCurrent()

        assertEquals(0, repositorio.llamadasAMejorar)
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

    // --- HU-13: aviso de caja llena ---

    private fun activarNotificaciones() {
        repositorio.club.value = repositorio.club.value.copy(notificacionesActivas = true)
    }

    @Test
    fun `con las notificaciones activas recoger programa el aviso para cuando se llene`() = runTest {
        activarNotificaciones()
        abrirPantalla(segundosDesdeRecogida = 3_600L)

        viewModel.recogerCaja()
        runCurrent()

        // Caja vacía y recepción en nivel 1: se llena en 2 h
        assertEquals(7_200L, avisos.avisoPendiente)
    }

    @Test
    fun `dos recogidas dejan un unico aviso, el de la ultima`() = runTest {
        activarNotificaciones()
        abrirPantalla(segundosDesdeRecogida = 3_600L)
        viewModel.recogerCaja()
        runCurrent()
        pasanSegundos(60)
        viewModel.recogerCaja()
        runCurrent()

        assertEquals(2, avisos.vecesProgramado)
        assertEquals(7_200L, avisos.avisoPendiente)
    }

    @Test
    fun `sin notificaciones activas no se programa ningun aviso`() = runTest {
        abrirPantalla(segundosDesdeRecogida = 3_600L)

        viewModel.recogerCaja()
        runCurrent()

        assertNull(avisos.avisoPendiente)
    }

    @Test
    fun `mejorar la recepcion programa el aviso con el tope nuevo`() = runTest {
        activarNotificaciones()
        repositorio.club.value = repositorio.club.value.copy(dinero = 1_000L)
        abrirPantalla()

        viewModel.mejorarZona(RECEPCION)
        runCurrent()

        // Recepción en nivel 2: 4 h de caja
        assertEquals(14_400L, avisos.avisoPendiente)
    }

    @Test
    fun `si recoger falla no se programa el aviso`() = runTest {
        activarNotificaciones()
        repositorio.errorAlRecoger = ErrorClub.SinConexion()
        abrirPantalla(segundosDesdeRecogida = 3_600L)

        viewModel.recogerCaja()
        runCurrent()

        assertNull(avisos.avisoPendiente)
    }

    @Test
    fun `el estado sabe cuanto falta para que se llene la caja`() = runTest {
        abrirPantalla(segundosDesdeRecogida = 5_400L)

        assertEquals(1_800L, estado.segundosHastaLlenar)
    }

    // --- HU-14: interruptor de notificaciones ---

    @Test
    fun `activar las notificaciones las guarda y programa el aviso con lo que falta`() = runTest {
        abrirPantalla(segundosDesdeRecogida = 5_400L)

        viewModel.cambiarNotificaciones(true)
        runCurrent()

        assertTrue(repositorio.club.value.notificacionesActivas)
        assertTrue(estado.notificacionesActivas)
        assertEquals(1_800L, avisos.avisoPendiente)
    }

    @Test
    fun `desactivar las notificaciones cancela el aviso`() = runTest {
        activarNotificaciones()
        abrirPantalla()
        viewModel.cambiarNotificaciones(true)
        runCurrent()

        viewModel.cambiarNotificaciones(false)
        runCurrent()

        assertFalse(repositorio.club.value.notificacionesActivas)
        assertNull(avisos.avisoPendiente)
    }

    @Test
    fun `si no se puede guardar se avisa y no queda ningun aviso programado`() = runTest {
        repositorio.errorAlCambiarNotificaciones = ErrorClub.SinConexion()
        abrirPantalla()

        viewModel.cambiarNotificaciones(true)
        runCurrent()

        assertEquals(R.string.error_sin_conexion, estado.errorOperacion)
        assertNull(avisos.avisoPendiente)
    }

    // --- HU-19: sin conexión ---

    @Test
    fun `sin conexion recoger avisa al momento y no llama al repositorio`() = runTest {
        abrirPantalla(segundosDesdeRecogida = 3_600L)
        conexion.conectado.value = false
        runCurrent()

        viewModel.recogerCaja()
        runCurrent()

        assertEquals(R.string.error_sin_conexion, estado.errorOperacion)
        assertEquals(0, repositorio.llamadasARecoger)
        // El club se sigue viendo con lo que había: la caja sigue llena
        assertEquals(39_600L, estado.pendiente)
    }

    @Test
    fun `sin conexion mejorar avisa y no llama al repositorio`() = runTest {
        abrirPantalla()
        conexion.conectado.value = false
        runCurrent()

        viewModel.mejorarZona(CAFETERIA)
        runCurrent()

        assertEquals(R.string.error_sin_conexion, estado.errorOperacion)
        assertEquals(0, repositorio.llamadasAMejorar)
    }

    @Test
    fun `al volver la conexion se puede recoger otra vez`() = runTest {
        abrirPantalla(segundosDesdeRecogida = 3_600L)
        conexion.conectado.value = false
        runCurrent()
        conexion.conectado.value = true
        runCurrent()

        viewModel.recogerCaja()
        runCurrent()

        assertEquals(1, repositorio.llamadasARecoger)
        assertEquals(0L, estado.pendiente)
    }

    // --- HU-20: animación al recoger ---

    @Test
    fun `al recoger se guarda lo cobrado para la animacion y se borra al terminarla`() = runTest {
        abrirPantalla(segundosDesdeRecogida = 3_600L)

        viewModel.recogerCaja()
        runCurrent()
        assertEquals(39_600L, estado.monedasRecogidas)

        viewModel.animacionMostrada()
        runCurrent()
        assertNull(estado.monedasRecogidas)
    }

    @Test
    fun `si recoger falla no hay animacion`() = runTest {
        repositorio.errorAlRecoger = ErrorClub.Desconocido()
        abrirPantalla(segundosDesdeRecogida = 3_600L)

        viewModel.recogerCaja()
        runCurrent()

        assertNull(estado.monedasRecogidas)
    }

    // --- Escudo del club (HU-22) ---

    @Test
    fun `un club sin escudo se carga igual que siempre`() = runTest {
        abrirPantalla()

        assertFalse(estado.cargando)
        assertNull(estado.escudo)
        assertFalse(estado.guardandoEscudo)
    }

    @Test
    fun `cambiar el escudo guarda la foto y la muestra`() = runTest {
        abrirPantalla()

        viewModel.cambiarEscudo(FOTO)
        runCurrent()

        assertArrayEquals(FOTO, repositorio.club.value.escudo)
        assertArrayEquals(FOTO, estado.escudo)
        assertNull(estado.errorOperacion)
    }

    @Test
    fun `quitar el escudo lo borra del club`() = runTest {
        repositorio.club.value = repositorio.club.value.copy(escudo = FOTO)
        abrirPantalla()

        viewModel.quitarEscudo()
        runCurrent()

        assertNull(repositorio.club.value.escudo)
        assertNull(estado.escudo)
    }

    @Test
    fun `mientras se guarda el escudo no se guarda otro`() = runTest {
        // Dado un repositorio que tarda en responder
        repositorio.demoraAlCambiarEscudo = 2_000L
        abrirPantalla()

        // Cuando se pulsa dos veces seguidas
        viewModel.cambiarEscudo(FOTO)
        viewModel.quitarEscudo()
        runCurrent()

        // Entonces solo cuenta la primera
        assertTrue(estado.guardandoEscudo)
        pasanSegundos(3)
        assertFalse(estado.guardandoEscudo)
        assertEquals(1, repositorio.llamadasACambiarEscudo)
        assertArrayEquals(FOTO, estado.escudo)
    }

    @Test
    fun `si no se puede guardar el escudo se avisa y sigue el anterior`() = runTest {
        repositorio.club.value = repositorio.club.value.copy(escudo = FOTO)
        repositorio.errorAlCambiarEscudo = ErrorClub.Desconocido()
        abrirPantalla()

        viewModel.quitarEscudo()
        runCurrent()

        assertEquals(R.string.error_desconocido, estado.errorOperacion)
        assertFalse(estado.guardandoEscudo)
        assertArrayEquals(FOTO, estado.escudo)
    }

    @Test
    fun `sin conexion cambiar el escudo avisa y no llama al repositorio`() = runTest {
        conexion.conectado.value = false
        abrirPantalla()

        viewModel.cambiarEscudo(FOTO)
        runCurrent()

        assertEquals(R.string.error_sin_conexion, estado.errorOperacion)
        assertEquals(0, repositorio.llamadasACambiarEscudo)
    }

    // --- Ranking (HU-23) ---

    @Test
    fun `recoger suma lo cobrado al total del ranking`() = runTest {
        abrirPantalla(segundosDesdeRecogida = 10)
        viewModel.recogerCaja()
        runCurrent()
        pasanSegundos(5)
        viewModel.recogerCaja()
        runCurrent()

        // 15 segundos a 11 monedas por segundo, sin las 100 iniciales: no se han ganado recogiendo.
        assertEquals(165L, totalEnElRanking())
        assertEquals(265L, estado.dinero)
    }

    @Test
    fun `mejorar suma la caja al ranking y no resta lo gastado`() = runTest {
        repositorio.club.value = repositorio.club.value.copy(dinero = 1_000L)
        abrirPantalla(segundosDesdeRecogida = 10)

        viewModel.mejorarZona(PISTAS)
        runCurrent()

        assertEquals(1_000L - 230L + 110L, estado.dinero)
        assertEquals(110L, totalEnElRanking())
    }

    @Test
    fun `mejorar con la caja vacia no mete el club en el ranking`() = runTest {
        abrirPantalla(segundosDesdeRecogida = 0)

        viewModel.mejorarZona(CAFETERIA)
        runCurrent()

        assertEquals(8L, estado.dinero)
        assertNull(totalEnElRanking())
    }

    private fun totalEnElRanking(): Long? = repositorio.ranking.value[FakeClubRepository.MI_UID]?.totalGanado

    private companion object {
        /** Cualquier secuencia de bytes: al ViewModel le da igual que sea una foto de verdad. */
        val FOTO = byteArrayOf(1, 2, 3)
    }
}
