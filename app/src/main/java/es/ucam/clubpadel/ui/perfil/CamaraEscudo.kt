package es.ucam.clubpadel.ui.perfil

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import es.ucam.clubpadel.R

/** Por qué no hay foto nueva. Cada caso tiene su mensaje en el Perfil y la app sigue funcionando. */
enum class AvisoCamara(@param:StringRes val mensaje: Int) {
    PERMISO_DENEGADO(R.string.escudo_permiso_denegado),

    /** Android ya no vuelve a preguntar: solo se puede cambiar en los ajustes. */
    PERMISO_BLOQUEADO(R.string.escudo_permiso_bloqueado),
    FOTO_CANCELADA(R.string.escudo_foto_cancelada),
    SIN_APP_DE_CAMARA(R.string.escudo_sin_camara),
}

/** Lo que el Perfil necesita de la cámara: el aviso que toca enseñar y cómo empezar a hacer la foto. */
class CamaraEscudo(val aviso: AvisoCamara?, val hacerFoto: () -> Unit)

/**
 * Hace la foto del escudo (HU-22) con la app de cámara del móvil.
 *
 * Son dos contratos de `ActivityResultContracts` encadenados:
 * 1. `RequestPermission` pide `CAMERA`, solo al pulsar el botón y si aún no se tiene.
 * 2. `TakePicturePreview` abre la cámara y devuelve una miniatura en un `Bitmap`, sin crear
 *    ningún archivo. Para un escudo de 256 px basta con esa miniatura.
 *
 * Va aparte de `PerfilRoute` porque todo esto necesita la `Activity` y no tiene nada que ver con
 * el ViewModel, que solo recibe el resultado en [onFoto].
 */
@Composable
fun rememberCamaraEscudo(onFoto: (ByteArray) -> Unit): CamaraEscudo {
    val contexto = LocalContext.current
    val actividad = LocalActivity.current
    var aviso by rememberSaveable { mutableStateOf<AvisoCamara?>(null) }

    // Si el usuario da el permiso en los ajustes y vuelve, el aviso del permiso ya no tiene sentido.
    LifecycleResumeEffect(Unit) {
        val esDelPermiso = aviso == AvisoCamara.PERMISO_DENEGADO || aviso == AvisoCamara.PERMISO_BLOQUEADO
        if (esDelPermiso && tienePermisoDeCamara(contexto)) aviso = null
        onPauseOrDispose { }
    }

    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { foto ->
        // null: se ha cerrado la cámara sin hacer la foto.
        if (foto == null) aviso = AvisoCamara.FOTO_CANCELADA else onFoto(foto.comoEscudoJpeg())
    }
    val abrirCamara = {
        try {
            camara.launch(null)
        } catch (_: ActivityNotFoundException) {
            aviso = AvisoCamara.SIN_APP_DE_CAMARA
        }
    }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        // Tras una negativa, "rationale" dice si Android dejará preguntar otra vez.
        val sePuedeRepetir = actividad != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(actividad, Manifest.permission.CAMERA)
        when {
            concedido -> abrirCamara()
            sePuedeRepetir -> aviso = AvisoCamara.PERMISO_DENEGADO
            else -> aviso = AvisoCamara.PERMISO_BLOQUEADO
        }
    }

    return CamaraEscudo(
        aviso = aviso,
        hacerFoto = {
            aviso = null
            if (tienePermisoDeCamara(contexto)) abrirCamara() else pedirPermiso.launch(Manifest.permission.CAMERA)
        },
    )
}

private fun tienePermisoDeCamara(contexto: Context): Boolean =
    ContextCompat.checkSelfPermission(contexto, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
