package es.ucam.clubpadel.ui.auth

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import es.ucam.clubpadel.R

/*
 * Piezas comunes de los formularios de Login y Registro, para que las dos pantallas
 * se vean y se comporten igual.
 */

/**
 * Columna centrada y con scroll para un formulario. `imePadding` deja sitio al teclado y el
 * scroll permite llegar al botón en móviles pequeños o en horizontal.
 */
@Composable
internal fun FormularioAuth(
    @StringRes titulo: Int,
    @StringRes subtitulo: Int,
    modifier: Modifier = Modifier,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(titulo),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(subtitulo),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        // En tablet el formulario no se estira a todo el ancho.
        Column(
            modifier = Modifier.widthIn(max = 480.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = contenido,
        )
    }
}

/**
 * Campo de texto de una línea con etiqueta e icono.
 *
 * Usa la versión de Compose basada en [TextFieldState]: el texto lo guarda el propio estado
 * (creado con `rememberTextFieldState()`, que sobrevive a la rotación) y no hace falta
 * `value` + `onValueChange`.
 */
@Composable
internal fun CampoTexto(
    estado: TextFieldState,
    @StringRes etiqueta: Int,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    teclado: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
) {
    OutlinedTextField(
        state = estado,
        modifier = modifier.fillMaxWidth(),
        enabled = habilitado,
        label = { Text(stringResource(etiqueta)) },
        // La etiqueta ya dice qué es el campo: el icono es decorativo.
        leadingIcon = { Icon(icono, contentDescription = null) },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = teclado,
    )
}

/** Campo de email con el teclado de email. */
@Composable
internal fun CampoEmail(
    estado: TextFieldState,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
) {
    CampoTexto(
        estado = estado,
        etiqueta = R.string.campo_email,
        icono = Icons.Filled.Email,
        modifier = modifier,
        habilitado = habilitado,
        teclado = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
    )
}

/**
 * Campo de contraseña oculta, con un botón de texto para mostrarla.
 *
 * `OutlinedSecureTextField` es el campo de Material 3 para contraseñas: oculta el texto y no
 * deja copiarlo. La visibilidad es estado de interfaz, así que vive aquí con `rememberSaveable`
 * y no en el ViewModel.
 */
@Composable
internal fun CampoContrasena(
    estado: TextFieldState,
    onEnviar: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    OutlinedSecureTextField(
        state = estado,
        modifier = modifier.fillMaxWidth(),
        enabled = habilitado,
        label = { Text(stringResource(R.string.campo_contrasena)) },
        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
        trailingIcon = {
            TextButton(onClick = { visible = !visible }) {
                Text(stringResource(if (visible) R.string.contrasena_ocultar else R.string.contrasena_mostrar))
            }
        },
        textObfuscationMode = if (visible) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        // "Hecho" en el teclado envía el formulario, igual que pulsar el botón.
        onKeyboardAction = { onEnviar() },
    )
}

/**
 * Mensaje de error del formulario. `liveRegion` hace que TalkBack lo lea en cuanto aparece,
 * sin que el usuario tenga que buscarlo.
 */
@Composable
internal fun MensajeErrorAuth(
    @StringRes error: Int?,
    modifier: Modifier = Modifier,
) {
    if (error == null) return
    Text(
        text = stringResource(error),
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
    )
}

/** Botón principal del formulario: mientras hay una petición en curso se desactiva y muestra una rueda. */
@Composable
internal fun BotonAuth(
    @StringRes texto: Int,
    enCurso: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = !enCurso,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
    ) {
        if (enCurso) {
            val descripcion = stringResource(R.string.cargando)
            CircularProgressIndicator(
                modifier = Modifier
                    .size(24.dp)
                    .semantics { contentDescription = descripcion },
                strokeWidth = 2.dp,
            )
        } else {
            Text(stringResource(texto))
        }
    }
}
