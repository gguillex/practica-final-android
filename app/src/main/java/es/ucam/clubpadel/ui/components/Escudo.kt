package es.ucam.clubpadel.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.theme.Lima

/**
 * Convierte el JPEG del escudo en una imagen de Compose, o `null` si no hay escudo o si los bytes
 * no son una imagen (así un dato estropeado se ve como un club sin escudo, no como un fallo).
 *
 * `remember(jpeg)` evita descodificarla en cada recomposición: el estado del club cambia una
 * vez por segundo por el contador de la caja, pero el escudo es el mismo.
 */
@Composable
fun rememberImagenEscudo(jpeg: ByteArray?): ImageBitmap? = remember(jpeg) {
    jpeg?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }?.asImageBitmap()
}

/** El escudo del club (HU-22) en un círculo con borde lima, en el Perfil y en la cabecera de Inicio. */
@Composable
fun ImagenEscudo(imagen: ImageBitmap, tamano: Dp, modifier: Modifier = Modifier) {
    Image(
        bitmap = imagen,
        contentDescription = stringResource(R.string.escudo_descripcion),
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .border(2.dp, Lima, CircleShape),
    )
}
