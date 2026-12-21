package es.ucam.clubpadel.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.theme.Lima
import es.ucam.clubpadel.ui.theme.Marino

/**
 * Botón lima con texto marino de los bocetos (Recoger, Mejorar, Entrar al club).
 *
 * @param conMoneda pone la moneda delante del texto ("Recoger 140.400", "Mejorar por 304").
 * @param cargando muestra una rueda en lugar del texto mientras la operación está en marcha.
 */
@Composable
fun BotonLima(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    conMoneda: Boolean = false,
    cargando: Boolean = false,
    alto: Dp = 48.dp,
    forma: Shape = RoundedCornerShape(14.dp),
    sombra: Boolean = false,
    contenidoFinal: @Composable RowScope.() -> Unit = {},
) {
    Button(
        onClick = onClick,
        enabled = enabled && !cargando,
        shape = forma,
        colors = ButtonDefaults.buttonColors(
            containerColor = Lima,
            contentColor = Marino,
            // Desactivado sigue siendo lima, más apagado, para que se lea el texto.
            disabledContainerColor = Lima.copy(alpha = 0.45f),
            disabledContentColor = Marino.copy(alpha = 0.6f),
        ),
        contentPadding = PaddingValues(horizontal = 18.dp),
        modifier = modifier
            .then(if (sombra) Modifier.shadow(4.dp, forma, ambientColor = Marino, spotColor = Marino) else Modifier)
            .heightIn(min = alto),
    ) {
        if (cargando) {
            val descripcion = stringResource(R.string.cargando)
            CircularProgressIndicator(
                color = Marino,
                strokeWidth = 2.dp,
                modifier = Modifier
                    .size(22.dp)
                    .semantics { contentDescription = descripcion },
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (conMoneda) IconoMoneda()
                Text(text = texto, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                contenidoFinal()
            }
        }
    }
}

/**
 * Píldora marino semitransparente de la interfaz flotante del Club (44 dp de alto, esquinas de 22 dp).
 * Si recibe [onClick] es un botón; si no, solo informa.
 */
@Composable
fun PildoraMarino(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    alto: Dp = 44.dp,
    relleno: PaddingValues = PaddingValues(horizontal = 14.dp),
    contenido: @Composable RowScope.() -> Unit,
) {
    val forma = RoundedCornerShape(alto / 2)
    val color = Marino.copy(alpha = 0.94f)
    val fila: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(relleno),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            content = contenido,
        )
    }
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier.heightIn(min = alto), shape = forma, color = color, contentColor = Color.White) {
            Row(verticalAlignment = Alignment.CenterVertically) { fila() }
        }
    } else {
        Surface(modifier = modifier.heightIn(min = alto), shape = forma, color = color, contentColor = Color.White) {
            Row(verticalAlignment = Alignment.CenterVertically) { fila() }
        }
    }
}
