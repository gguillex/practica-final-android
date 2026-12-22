package es.ucam.clubpadel.ui.perfil

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.ucam.clubpadel.R
import es.ucam.clubpadel.notifications.Notificaciones
import es.ucam.clubpadel.ui.auth.AuthViewModel
import es.ucam.clubpadel.ui.club.ClubViewModel
import es.ucam.clubpadel.ui.components.ContenidoSegunEstado
import es.ucam.clubpadel.ui.components.EfectoErrorEnSnackbar
import es.ucam.clubpadel.ui.components.ImagenEscudo
import es.ucam.clubpadel.ui.components.TarjetaClub
import es.ucam.clubpadel.ui.components.rememberImagenEscudo
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import es.ucam.clubpadel.ui.theme.Lima
import es.ucam.clubpadel.ui.theme.Marino
import es.ucam.clubpadel.ui.theme.TextoCabeceraSuave

/**
 * Perfil (HU-10) con el escudo del club (HU-22) y el interruptor de notificaciones (HU-14).
 *
 * Usa dos ViewModels, cada uno para lo suyo: el [ClubViewModel] compartido para el club y la
 * preferencia de notificaciones, y un [AuthViewModel] para el email y cerrar sesión (HU-03).
 *
 * El permiso `POST_NOTIFICATIONS` se pide aquí y no en el ViewModel: pedir un permiso necesita
 * la `Activity` (lo hace `rememberLauncherForActivityResult`), y el ViewModel no puede conocerla.
 * Por lo mismo, la cámara y su permiso están en [rememberCamaraEscudo].
 */
@Composable
fun PerfilRoute(
    clubViewModel: ClubViewModel,
    onSesionCerrada: () -> Unit,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val clubUiState by clubViewModel.uiState.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Si el usuario da o quita el permiso en Ajustes y vuelve, se vuelve a mirar al volver a la pantalla.
    var tienePermiso by remember { mutableStateOf(Notificaciones.tienePermiso(contexto)) }
    // rememberSaveable: si se deniega, el interruptor sigue desactivado aunque se gire el móvil.
    var permisoDenegado by rememberSaveable { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        tienePermiso = Notificaciones.tienePermiso(contexto)
        if (tienePermiso) permisoDenegado = false
        onPauseOrDispose { }
    }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        tienePermiso = concedido
        if (concedido) clubViewModel.cambiarNotificaciones(true) else permisoDenegado = true
    }

    val camara = rememberCamaraEscudo(onFoto = clubViewModel::cambiarEscudo)

    LaunchedEffect(authUiState.sesionCerrada) {
        if (authUiState.sesionCerrada) {
            authViewModel.navegacionRealizada()
            onSesionCerrada()
        }
    }
    EfectoErrorEnSnackbar(
        error = clubUiState.errorOperacion,
        snackbarHostState = snackbarHostState,
        onErrorMostrado = clubViewModel::errorMostrado,
    )

    PerfilScreen(
        cargando = clubUiState.cargando,
        error = clubUiState.error,
        nombreClub = clubUiState.nombreClub,
        email = authViewModel.emailActual,
        notificacionesActivas = clubUiState.notificacionesActivas && tienePermiso,
        permisoDenegado = permisoDenegado,
        escudo = clubUiState.escudo,
        guardandoEscudo = clubUiState.guardandoEscudo,
        avisoCamara = camara.aviso,
        snackbarHostState = snackbarHostState,
        onHacerFotoClick = camara.hacerFoto,
        onQuitarEscudoClick = clubViewModel::quitarEscudo,
        onAbrirAjustesAppClick = {
            // La ficha de la app: desde ella se llega al permiso de la cámara.
            val ajustes = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", contexto.packageName, null))
            contexto.startActivity(ajustes)
        },
        onNotificacionesChange = { activar ->
            when {
                !activar -> clubViewModel.cambiarNotificaciones(false)
                tienePermiso -> clubViewModel.cambiarNotificaciones(true)
                // Solo desde Android 13 hay que pedirlo; antes, tienePermiso ya es true.
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                    pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onAbrirAjustesClick = {
            val ajustes = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, contexto.packageName)
            contexto.startActivity(ajustes)
        },
        onReintentarClick = clubViewModel::reintentar,
        onCerrarSesionClick = authViewModel::cerrarSesion,
        modifier = modifier,
    )
}

/**
 * Perfil sin estado. El botón de cerrar sesión está fuera del estado de carga: si el club no
 * se puede cargar, el jugador tiene que poder salir igualmente.
 *
 * @param permisoDenegado el usuario ha denegado el permiso: el interruptor queda desactivado
 * y un texto explica cómo activarlo desde los ajustes (HU-14).
 * @param escudo foto del escudo en JPEG, o `null`: entonces se ven las iniciales (HU-22).
 * @param avisoCamara por qué no se ha hecho la última foto, si es que ha fallado.
 */
@Composable
fun PerfilScreen(
    cargando: Boolean,
    @StringRes error: Int?,
    nombreClub: String,
    email: String,
    notificacionesActivas: Boolean,
    permisoDenegado: Boolean,
    onNotificacionesChange: (Boolean) -> Unit,
    onAbrirAjustesClick: () -> Unit,
    onHacerFotoClick: () -> Unit,
    onQuitarEscudoClick: () -> Unit,
    onAbrirAjustesAppClick: () -> Unit,
    onReintentarClick: () -> Unit,
    onCerrarSesionClick: () -> Unit,
    modifier: Modifier = Modifier,
    escudo: ByteArray? = null,
    guardandoEscudo: Boolean = false,
    avisoCamara: AvisoCamara? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.perfil_titulo),
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() },
            )
            val ancho = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
            ContenidoSegunEstado(
                cargando = cargando,
                error = error,
                onReintentar = onReintentarClick,
                modifier = Modifier.heightIn(max = 320.dp),
            ) {
                Column(modifier = ancho, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    CabeceraClub(nombreClub = nombreClub, email = email, escudo = escudo)
                    TarjetaEscudo(
                        tieneEscudo = escudo != null,
                        guardando = guardandoEscudo,
                        aviso = avisoCamara,
                        onHacerFotoClick = onHacerFotoClick,
                        onQuitarClick = onQuitarEscudoClick,
                        onAbrirAjustesClick = onAbrirAjustesAppClick,
                    )
                    TarjetaNotificaciones(
                        activas = notificacionesActivas,
                        permisoDenegado = permisoDenegado,
                        onCambio = onNotificacionesChange,
                        onAbrirAjustesClick = onAbrirAjustesClick,
                    )
                }
            }
            BotonCerrarSesion(onClick = onCerrarSesionClick, modifier = ancho)
        }
        SnackbarHost(snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/**
 * Tarjeta marino con el escudo (o las iniciales del club en un círculo lima), el nombre y el email.
 * Es marino en los dos modos, como en el boceto, así que sus textos son siempre claros.
 */
@Composable
private fun CabeceraClub(nombreClub: String, email: String, escudo: ByteArray?, modifier: Modifier = Modifier) {
    val imagenEscudo = rememberImagenEscudo(escudo)
    Surface(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = Marino) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (imagenEscudo != null) {
                ImagenEscudo(imagen = imagenEscudo, tamano = 64.dp)
            } else {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Lima, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    // Las iniciales repiten el nombre, que se lee justo al lado: para TalkBack son decorativas.
                    Text(
                        text = inicialesDelClub(nombreClub),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Marino,
                        modifier = Modifier.clearAndSetSemantics { },
                    )
                }
            }
            Column {
                Text(
                    text = nombreClub,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (email.isNotEmpty()) {
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextoCabeceraSuave,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Tarjeta para poner o quitar el escudo (HU-22). Si la foto no se ha podido hacer, explica por
 * qué; si el permiso está bloqueado, ofrece abrir los ajustes. `FlowRow` baja el segundo botón a
 * otra línea cuando no caben los dos, por ejemplo con el texto grande.
 */
@Composable
private fun TarjetaEscudo(
    tieneEscudo: Boolean,
    guardando: Boolean,
    aviso: AvisoCamara?,
    onHacerFotoClick: () -> Unit,
    onQuitarClick: () -> Unit,
    onAbrirAjustesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TarjetaClub(modifier = modifier) {
        Text(text = stringResource(R.string.escudo_titulo), style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.escudo_explicacion),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            modifier = Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onHacerFotoClick,
                enabled = !guardando,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(
                    painterResource(R.drawable.ic_camara),
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Text(
                    text = stringResource(if (tieneEscudo) R.string.escudo_cambiar_foto else R.string.escudo_hacer_foto),
                    modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
                )
            }
            if (tieneEscudo) {
                TextButton(onClick = onQuitarClick, enabled = !guardando, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.escudo_quitar))
                }
            }
            if (guardando) {
                val descripcion = stringResource(R.string.cargando)
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    modifier = Modifier
                        .size(24.dp)
                        .semantics { contentDescription = descripcion },
                )
            }
        }
        if (aviso != null) {
            Text(
                text = stringResource(aviso.mensaje),
                style = MaterialTheme.typography.bodySmall,
                // Cancelar la foto no es un error: solo lo son los otros tres casos.
                color = if (aviso == AvisoCamara.FOTO_CANCELADA) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.error
                },
                modifier = Modifier
                    .padding(top = 12.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        if (aviso == AvisoCamara.PERMISO_BLOQUEADO) {
            TextButton(onClick = onAbrirAjustesClick, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.perfil_abrir_ajustes))
            }
        }
    }
}

/**
 * Interruptor del aviso de caja llena (HU-14). Toda la fila se puede pulsar (`toggleable` con
 * `Role.Switch`): es una zona táctil grande y TalkBack lee "Notificaciones, interruptor, activado".
 */
@Composable
private fun TarjetaNotificaciones(
    activas: Boolean,
    permisoDenegado: Boolean,
    onCambio: (Boolean) -> Unit,
    onAbrirAjustesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TarjetaClub(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .toggleable(
                    value = activas,
                    enabled = !permisoDenegado,
                    role = Role.Switch,
                    onValueChange = onCambio,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(R.string.perfil_notificaciones), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(R.string.perfil_notificaciones_descripcion),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // onCheckedChange = null: el cambio lo gestiona la fila entera.
            Switch(checked = activas, onCheckedChange = null, enabled = !permisoDenegado)
        }
        if (permisoDenegado) {
            Text(
                text = stringResource(R.string.perfil_permiso_denegado),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 12.dp),
            )
            TextButton(onClick = onAbrirAjustesClick, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.perfil_abrir_ajustes))
            }
        } else {
            Text(
                text = stringResource(R.string.perfil_permiso_explicacion),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

@Composable
private fun BotonCerrarSesion(onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 54.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            contentColor = MaterialTheme.colorScheme.error,
        ),
    ) {
        // El texto del botón ya dice lo que hace: el icono es decorativo.
        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
        Text(
            text = stringResource(R.string.perfil_cerrar_sesion),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
        )
    }
}

/**
 * Iniciales para el círculo del Perfil: la primera letra de las dos primeras palabras que no
 * sean "Club", "de" o "del". "Club Los Pinos" → "LP"; "Pádel Norte" → "PN".
 */
fun inicialesDelClub(nombre: String): String {
    val palabras = nombre.split(" ").filter { it.isNotBlank() }
    val importantes = palabras.filterNot { it.lowercase() in PALABRAS_VACIAS }.ifEmpty { palabras }
    return importantes.take(2).joinToString("") { it.first().uppercase() }
}

private val PALABRAS_VACIAS = setOf("club", "de", "del")

@Preview(showBackground = true)
@Composable
private fun PerfilScreenPreview() {
    ClubPadelTheme(oscuro = false) {
        PerfilScreen(
            cargando = false,
            error = null,
            nombreClub = "Club Los Pinos",
            email = "jugador@ejemplo.com",
            notificacionesActivas = true,
            permisoDenegado = false,
            onNotificacionesChange = {},
            onAbrirAjustesClick = {},
            onHacerFotoClick = {},
            onQuitarEscudoClick = {},
            onAbrirAjustesAppClick = {},
            onReintentarClick = {},
            onCerrarSesionClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PerfilPermisoDenegadoPreview() {
    ClubPadelTheme(oscuro = true) {
        PerfilScreen(
            cargando = false,
            error = null,
            nombreClub = "Club Los Pinos",
            email = "jugador@ejemplo.com",
            notificacionesActivas = false,
            permisoDenegado = true,
            avisoCamara = AvisoCamara.PERMISO_BLOQUEADO,
            onNotificacionesChange = {},
            onAbrirAjustesClick = {},
            onHacerFotoClick = {},
            onQuitarEscudoClick = {},
            onAbrirAjustesAppClick = {},
            onReintentarClick = {},
            onCerrarSesionClick = {},
        )
    }
}
