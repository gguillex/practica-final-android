package es.ucam.clubpadel.data.model

import es.ucam.clubpadel.data.model.ReglasJuego.ACADEMIA
import es.ucam.clubpadel.data.model.ReglasJuego.CAFETERIA
import es.ucam.clubpadel.data.model.ReglasJuego.PISTAS
import es.ucam.clubpadel.data.model.ReglasJuego.RECEPCION
import es.ucam.clubpadel.data.model.ReglasJuego.TIENDA
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Criterio de aceptación de TT-08: tests de ingresos, coste, tope, pendiente, aspecto,
 * pistas y visitantes en verde.
 */
class ReglasJuegoTest {

    private val zonasIniciales = ReglasJuego.zonasIniciales()

    private fun zonasCon(vararg niveles: Pair<String, Int>): List<Zona> =
        zonasIniciales.map { zona -> zona.copy(nivel = niveles.toMap()[zona.id] ?: zona.nivel) }

    // --- Club inicial ---

    @Test
    fun `un club nuevo tiene las 5 zonas en nivel 1`() {
        assertEquals(listOf(PISTAS, CAFETERIA, TIENDA, ACADEMIA, RECEPCION), zonasIniciales.map { it.id })
        assertTrue(zonasIniciales.all { it.nivel == 1 })
        assertEquals(100L, ReglasJuego.DINERO_INICIAL)
    }

    // --- Ingresos ---

    @Test
    fun `los ingresos de una zona son la base por el nivel`() {
        assertEquals(5L, ReglasJuego.ingresosPorSegundo(PISTAS, 1))
        assertEquals(15L, ReglasJuego.ingresosPorSegundo(PISTAS, 3))
        assertEquals(6L, ReglasJuego.ingresosPorSegundo(ACADEMIA, 2))
    }

    @Test
    fun `recepcion no genera ingresos`() {
        assertEquals(0L, ReglasJuego.ingresosPorSegundo(RECEPCION, 7))
    }

    @Test
    fun `un club nuevo ingresa 11 monedas por segundo`() {
        // 5 + 2 + 1 + 3 + 0
        assertEquals(11L, ReglasJuego.ingresosTotalesPorSegundo(zonasIniciales))
    }

    @Test
    fun `una zona desconocida no genera ingresos`() {
        assertEquals(0L, ReglasJuego.ingresosPorSegundo("piscina", 5))
    }

    // --- Coste de mejora ---

    @Test
    fun `el coste crece un 15 por ciento por nivel y redondea hacia abajo`() {
        assertEquals(80L, ReglasJuego.costeMejora(CAFETERIA, 0))
        assertEquals(230L, ReglasJuego.costeMejora(PISTAS, 1)) // 200 · 1,15
        assertEquals(264L, ReglasJuego.costeMejora(PISTAS, 2)) // 264,5
        assertEquals(57L, ReglasJuego.costeMejora(TIENDA, 1)) // 57,5
        assertEquals(809L, ReglasJuego.costeMejora(PISTAS, 10)) // 809,11
    }

    @Test
    fun `una zona desconocida no se puede pagar nunca`() {
        assertFalse(ReglasJuego.puedeMejorar(Long.MAX_VALUE - 1, "piscina", 1))
    }

    @Test
    fun `con el saldo exacto se puede mejorar y con una moneda menos no`() {
        assertTrue(ReglasJuego.puedeMejorar(dinero = 230L, zonaId = PISTAS, nivel = 1))
        assertFalse(ReglasJuego.puedeMejorar(dinero = 229L, zonaId = PISTAS, nivel = 1))
    }

    // --- Tope de la caja ---

    @Test
    fun `el tope son 2 horas por nivel de recepcion`() {
        assertEquals(7_200L, ReglasJuego.topeSegundos(1))
        assertEquals(21_600L, ReglasJuego.topeSegundos(3))
    }

    @Test
    fun `el tope en monedas es el tope en segundos por los ingresos`() {
        assertEquals(7_200L * 11L, ReglasJuego.topeMonedas(zonasIniciales))
    }

    // --- Pendiente de recoger ---

    @Test
    fun `una hora despues de recoger hay una hora de ingresos en la caja`() {
        // Dado un club nuevo que recogió hace 1 hora
        val segundos = 3_600L

        // Cuando se calcula lo pendiente
        val pendiente = ReglasJuego.pendiente(segundos, zonasIniciales)

        // Entonces son 3600 s · 11 monedas/s
        assertEquals(39_600L, pendiente)
    }

    @Test
    fun `la caja no pasa del tope aunque pase mas tiempo`() {
        // Dado recepción en nivel 1 (tope de 2 horas) y 3 horas sin recoger
        val pendiente = ReglasJuego.pendiente(3 * 3_600L, zonasIniciales)

        // Entonces solo cuentan 2 horas
        assertEquals(7_200L * 11L, pendiente)
    }

    @Test
    fun `subir recepcion amplia el tope de la caja`() {
        val zonas = zonasCon(RECEPCION to 2)
        assertEquals(3 * 3_600L * 11L, ReglasJuego.pendiente(3 * 3_600L, zonas))
    }

    @Test
    fun `un tiempo negativo cuenta como caja vacia`() {
        assertEquals(0L, ReglasJuego.pendiente(-50L, zonasIniciales))
    }

    @Test
    fun `recien recogida la caja esta vacia`() {
        assertEquals(0L, ReglasJuego.pendiente(0L, zonasIniciales))
    }

    @Test
    fun `el pendiente se reparte por zona y suma el total`() {
        val porZona = ReglasJuego.pendientePorZona(10L, zonasIniciales)

        assertEquals(
            mapOf(PISTAS to 50L, CAFETERIA to 20L, TIENDA to 10L, ACADEMIA to 30L, RECEPCION to 0L),
            porZona,
        )
        assertEquals(porZona.values.sum(), ReglasJuego.pendiente(10L, zonasIniciales))
    }

    // --- Aspecto, pistas y visitantes ---

    @Test
    fun `el aspecto cambia en los niveles 5 y 10`() {
        assertEquals(1, ReglasJuego.aspectoDe(1))
        assertEquals(1, ReglasJuego.aspectoDe(4))
        assertEquals(2, ReglasJuego.aspectoDe(5))
        assertEquals(2, ReglasJuego.aspectoDe(9))
        assertEquals(3, ReglasJuego.aspectoDe(10))
        assertEquals(3, ReglasJuego.aspectoDe(25))
    }

    @Test
    fun `hay una pista por nivel hasta un maximo de 6`() {
        assertEquals(1, ReglasJuego.pistasConstruidas(1))
        assertEquals(6, ReglasJuego.pistasConstruidas(6))
        assertEquals(6, ReglasJuego.pistasConstruidas(9))
    }

    @Test
    fun `hay 4 jugadores por pista construida`() {
        assertEquals(12, ReglasJuego.jugadoresEnPista(3))
        assertEquals(24, ReglasJuego.jugadoresEnPista(8))
    }

    @Test
    fun `los visitantes son los jugadores mas 2 por nivel de recepcion`() {
        assertEquals(6, ReglasJuego.visitantes(nivelPistas = 1, nivelRecepcion = 1))
        assertEquals(16, ReglasJuego.visitantes(nivelPistas = 3, nivelRecepcion = 2))
    }

    // --- Velocidad de la demo (HU-21) ---

    @Test
    fun `el modo demo esta desactivado en la version normal`() {
        assertFalse(ReglasJuego.MODO_DEMO)
        assertEquals(1L, ReglasJuego.factorVelocidad)
    }

    @Test
    fun `en modo demo un minuto real da una hora de ingresos`() {
        val unaHoraNormal = ReglasJuego.pendiente(3_600, zonasIniciales, factor = 1)
        assertEquals(unaHoraNormal, ReglasJuego.pendiente(60, zonasIniciales, factor = 60))
    }

    @Test
    fun `en modo demo la caja tampoco pasa del tope`() {
        // Tope de 2 h con recepción en nivel 1: con x60 se llena en 120 s reales.
        val tope = ReglasJuego.topeMonedas(zonasIniciales)
        assertEquals(tope, ReglasJuego.pendiente(120, zonasIniciales, factor = 60))
        assertEquals(tope, ReglasJuego.pendiente(10_000, zonasIniciales, factor = 60))
    }

    @Test
    fun `la caja vacia tarda el tope en llenarse`() {
        assertEquals(7_200L, ReglasJuego.segundosHastaLlenar(0, nivelRecepcion = 1, factor = 1))
        assertEquals(14_400L, ReglasJuego.segundosHastaLlenar(0, nivelRecepcion = 2, factor = 1))
        assertEquals(120L, ReglasJuego.segundosHastaLlenar(0, nivelRecepcion = 1, factor = 60))
    }

    @Test
    fun `el tiempo hasta llenar descuenta lo que ya se ha acumulado`() {
        assertEquals(1_800L, ReglasJuego.segundosHastaLlenar(5_400, nivelRecepcion = 1, factor = 1))
        assertEquals(0L, ReglasJuego.segundosHastaLlenar(9_000, nivelRecepcion = 1, factor = 1))
        assertEquals(1L, ReglasJuego.segundosHastaLlenar(119, nivelRecepcion = 1, factor = 60))
        // Con factor 7, tras 1028 s reales faltan 4 s de juego: se redondea hacia arriba a 1 s real, no a 0.
        assertEquals(1L, ReglasJuego.segundosHastaLlenar(1_028, nivelRecepcion = 1, factor = 7))
    }

    @Test
    fun `nivelDe devuelve 0 si la zona no esta en la lista`() {
        assertEquals(1, ReglasJuego.nivelDe(zonasIniciales, PISTAS))
        assertEquals(0, ReglasJuego.nivelDe(emptyList(), PISTAS))
    }
}
