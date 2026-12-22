package es.ucam.clubpadel.fakes

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

/**
 * Una "foto" apaisada para los tests del escudo (HU-22): fondo azul, una pelota lima en el centro
 * y dos franjas rojas en los lados, que tienen que desaparecer al recortar el cuadrado central.
 */
fun fotoDePrueba(ancho: Int = 320, alto: Int = 240): Bitmap {
    val foto = Bitmap.createBitmap(ancho, alto, Bitmap.Config.ARGB_8888)
    val margen = (ancho - alto) / 2f
    val lienzo = Canvas(foto)
    lienzo.drawColor(Color.RED)
    lienzo.drawRect(margen, 0f, ancho - margen, alto.toFloat(), Paint().apply { color = Color.rgb(30, 95, 168) })
    lienzo.drawCircle(ancho / 2f, alto / 2f, alto / 3f, Paint().apply { color = Color.rgb(200, 224, 74) })
    return foto
}
