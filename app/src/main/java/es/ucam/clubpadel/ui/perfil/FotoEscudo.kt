package es.ucam.clubpadel.ui.perfil

import android.graphics.Bitmap
import androidx.core.graphics.scale
import java.io.ByteArrayOutputStream

/** Lado del escudo en píxeles. El círculo del Perfil mide 64 dp: 256 px bastan hasta en pantallas de densidad 4. */
const val LADO_ESCUDO = 256
private const val CALIDAD_JPEG = 85

/**
 * Prepara la foto de la cámara para guardarla (HU-22): recorta el cuadrado del centro, lo
 * escala a [LADO_ESCUDO] px y lo comprime en JPEG.
 *
 * Se hace en la capa de interfaz porque `Bitmap` es una clase de Android: al ViewModel solo le
 * llega el `ByteArray`.
 */
fun Bitmap.comoEscudoJpeg(): ByteArray {
    val lado = minOf(width, height)
    val cuadrado = Bitmap.createBitmap(this, (width - lado) / 2, (height - lado) / 2, lado, lado)
    val escalado = cuadrado.scale(LADO_ESCUDO, LADO_ESCUDO)
    return ByteArrayOutputStream().use { salida ->
        escalado.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPEG, salida)
        salida.toByteArray()
    }
}
