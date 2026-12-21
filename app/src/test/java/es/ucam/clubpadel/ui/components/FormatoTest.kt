package es.ucam.clubpadel.ui.components

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Locale

/**
 * Los números con miles usan el separador del idioma del dispositivo, nunca uno fijo.
 * El test cambia el idioma por defecto de la JVM y lo deja como estaba al terminar.
 */
class FormatoTest {

    private lateinit var idiomaOriginal: Locale

    @Before
    fun guardarIdioma() {
        idiomaOriginal = Locale.getDefault()
    }

    @After
    fun restaurarIdioma() {
        Locale.setDefault(idiomaOriginal)
    }

    @Test
    fun `en espanol de Espana los miles van con punto`() {
        Locale.setDefault(Locale.forLanguageTag("es-ES"))
        assertEquals("140.400", 140_400L.comoMonedas())
        assertEquals("1.234.567", 1_234_567L.comoMonedas())
        assertEquals("12.000", 12_000.conMiles())
    }

    @Test
    fun `en ingles de Estados Unidos los miles van con coma`() {
        Locale.setDefault(Locale.US)
        assertEquals("140,400", 140_400L.comoMonedas())
        assertEquals("12,000", 12_000.conMiles())
    }

    @Test
    fun `los numeros pequenos no llevan separador`() {
        Locale.setDefault(Locale.forLanguageTag("es-ES"))
        assertEquals("26", 26L.comoMonedas())
        assertEquals("14", 14.conMiles())
    }
}
