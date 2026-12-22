package es.ucam.clubpadel.ui.perfil

import org.junit.Assert.assertEquals
import org.junit.Test

/** Iniciales del círculo del Perfil, como en el boceto ("Club Los Pinos" → "LP"). */
class InicialesDelClubTest {

    @Test
    fun `se salta la palabra club y toma dos iniciales`() {
        assertEquals("LP", inicialesDelClub("Club Los Pinos"))
        assertEquals("PN", inicialesDelClub("Pádel Norte"))
        assertEquals("PM", inicialesDelClub("Club de Pádel Murcia"))
    }

    @Test
    fun `con una sola palabra sale una inicial`() {
        assertEquals("A", inicialesDelClub("ana"))
        assertEquals("C", inicialesDelClub("Club"))
        assertEquals("", inicialesDelClub(""))
    }
}
