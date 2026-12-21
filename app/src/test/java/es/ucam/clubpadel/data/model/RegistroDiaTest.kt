package es.ucam.clubpadel.data.model

import es.ucam.clubpadel.data.model.ReglasJuego.ACADEMIA
import es.ucam.clubpadel.data.model.ReglasJuego.CAFETERIA
import es.ucam.clubpadel.data.model.ReglasJuego.PISTAS
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** Criterio de aceptación de HU-11: dos recogidas del mismo día suman, en total y por zona. */
class RegistroDiaTest {

    private val dia = LocalDate.of(2026, 12, 21)

    @Test
    fun `el id del documento es la fecha en formato yyyy-MM-dd`() {
        assertEquals("2026-12-21", RegistroDia(dia).clave)
        assertEquals("2027-01-05", RegistroDia.claveDe(LocalDate.of(2027, 1, 5)))
    }

    @Test
    fun `dos recogidas del mismo dia suman en total y por zona`() {
        val trasLaPrimera = RegistroDia(dia).mas(mapOf(PISTAS to 500L, CAFETERIA to 200L))
        val trasLaSegunda = trasLaPrimera.mas(mapOf(PISTAS to 50L, CAFETERIA to 20L))

        assertEquals(770L, trasLaSegunda.total)
        assertEquals(mapOf(PISTAS to 550L, CAFETERIA to 220L), trasLaSegunda.porZona)
    }

    @Test
    fun `una zona que no estaba se anade al reparto`() {
        val registro = RegistroDia(dia, total = 100L, porZona = mapOf(PISTAS to 100L))
            .mas(mapOf(ACADEMIA to 30L))

        assertEquals(130L, registro.total)
        assertEquals(mapOf(PISTAS to 100L, ACADEMIA to 30L), registro.porZona)
    }
}
