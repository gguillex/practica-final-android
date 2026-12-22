package es.ucam.clubpadel.ui.navigation

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

/** HU-17: qué navegación toca según el ancho, con los umbrales de Material 3. */
class AnchoVentanaTest {

    @Test
    fun `un movil en vertical es compact`() {
        assertEquals(AnchoVentana.COMPACT, AnchoVentana.de(411.dp))
        assertEquals(AnchoVentana.COMPACT, AnchoVentana.de(599.dp))
    }

    @Test
    fun `una tablet en vertical es medium`() {
        assertEquals(AnchoVentana.MEDIUM, AnchoVentana.de(600.dp))
        assertEquals(AnchoVentana.MEDIUM, AnchoVentana.de(800.dp))
    }

    @Test
    fun `una tablet en horizontal es expanded`() {
        assertEquals(AnchoVentana.EXPANDED, AnchoVentana.de(840.dp))
        assertEquals(AnchoVentana.EXPANDED, AnchoVentana.de(1_280.dp))
    }
}
