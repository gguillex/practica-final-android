package es.ucam.clubpadel.ui.perfil

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import es.ucam.clubpadel.fakes.fotoDePrueba
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** HU-22: la foto se guarda en cuadrado, a 256 px y en JPEG. Es instrumentado porque usa `Bitmap` de verdad. */
class FotoEscudoTest {

    private fun comprobarCuadradoDe256(foto: Bitmap): Bitmap {
        val jpeg = foto.comoEscudoJpeg()

        // Todos los JPEG empiezan por los bytes FF D8.
        assertEquals(0xFF.toByte(), jpeg[0])
        assertEquals(0xD8.toByte(), jpeg[1])
        assertTrue("Ocupa ${jpeg.size} bytes", jpeg.size < 100_000)
        return BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size).also {
            assertEquals(LADO_ESCUDO, it.width)
            assertEquals(LADO_ESCUDO, it.height)
        }
    }

    @Test
    fun una_foto_apaisada_se_recorta_por_el_centro() {
        val escudo = comprobarCuadradoDe256(fotoDePrueba(ancho = 320, alto = 240))

        // El centro es la pelota lima y en los bordes ya no están las franjas rojas.
        assertTrue(Color.green(escudo.getPixel(128, 128)) > 180)
        assertTrue(Color.red(escudo.getPixel(6, 128)) < 120)
        assertTrue(Color.red(escudo.getPixel(249, 128)) < 120)
    }

    @Test
    fun una_foto_vertical_mas_pequena_tambien_sale_a_256() {
        comprobarCuadradoDe256(Bitmap.createBitmap(90, 160, Bitmap.Config.ARGB_8888))
    }
}
