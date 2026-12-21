package es.ucam.clubpadel.ui.club.escena

import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.ReglasJuego
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** TT-13: cada zona tiene sus tres imágenes y su hueco tiene la proporción de la imagen. */
class ImagenesClubTest {

    @Test
    fun `cada zona tiene una imagen distinta para cada aspecto`() {
        val imagenes = ReglasJuego.ZONAS.flatMap { zonaId ->
            (1..ImagenesClub.ASPECTOS).map { aspecto -> ImagenesClub.imagenDeZona(zonaId, aspecto) }
        }
        assertEquals(ReglasJuego.ZONAS.size * ImagenesClub.ASPECTOS, imagenes.toSet().size)
    }

    @Test
    fun `las imagenes se buscan por su nombre`() {
        assertEquals("cafeteria_2", ImagenesClub.nombreDeZona(ReglasJuego.CAFETERIA, 2))
        assertEquals(R.drawable.cafeteria_2, ImagenesClub.imagenDeZona(ReglasJuego.CAFETERIA, 2))
        assertEquals(R.drawable.fondo_club, ImagenesClub.recurso(ImagenesClub.FONDO))
    }

    @Test
    fun `el hueco de cada edificio tiene la proporcion de su imagen`() {
        listOf(ReglasJuego.CAFETERIA, ReglasJuego.TIENDA, ReglasJuego.ACADEMIA, ReglasJuego.RECEPCION).forEach { zonaId ->
            val hueco = MundoClub.HUECOS.getValue(zonaId)
            // Ancho y alto del hueco en las mismas unidades (las del boceto, 390 × 844).
            val proporcion = (hueco.ancho * MundoClub.ANCHO_BOCETO) / (hueco.alto * MundoClub.ALTO_BOCETO)
            assertEquals(zonaId, ImagenesClub.PROPORCIONES.getValue(zonaId), proporcion, 0.001f)
        }
        assertEquals(1.875f, ImagenesClub.PROPORCIONES.getValue(ReglasJuego.CAFETERIA), 0.001f)
        assertEquals(0.545f, ImagenesClub.PROPORCIONES.getValue(ReglasJuego.PISTAS), 0.001f)
    }

    @Test
    fun `los huecos no se solapan`() {
        val huecos = MundoClub.HUECOS.entries.toList()
        huecos.forEachIndexed { i, (zonaA, a) ->
            huecos.drop(i + 1).forEach { (zonaB, b) ->
                val separadosEnX = a.x + a.ancho <= b.x || b.x + b.ancho <= a.x
                val separadosEnY = a.y + a.alto <= b.y || b.y + b.alto <= a.y
                assertTrue("$zonaA y $zonaB se solapan", separadosEnX || separadosEnY)
            }
        }
    }
}
