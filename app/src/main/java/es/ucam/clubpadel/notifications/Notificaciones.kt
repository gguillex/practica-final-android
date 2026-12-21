package es.ucam.clubpadel.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import es.ucam.clubpadel.MainActivity
import es.ucam.clubpadel.R

/**
 * Canal y notificación de caja llena (HU-13).
 *
 * Es código de Android puro (necesita `Context`), así que vive aquí y no en el ViewModel: el
 * ViewModel solo pide "avísame dentro de X segundos" a [ProgramadorAvisos].
 */
object Notificaciones {

    const val CANAL_CAJA_LLENA = "caja_llena"
    private const val ID_CAJA_LLENA = 1

    /**
     * Crea el canal de notificaciones. Desde Android 8 cada notificación va en un canal, y el
     * usuario puede silenciar cada canal en los ajustes. Crearlo otra vez no hace nada.
     */
    fun crearCanal(contexto: Context) {
        val canal = NotificationChannel(
            CANAL_CAJA_LLENA,
            contexto.getString(R.string.notificacion_canal_nombre),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = contexto.getString(R.string.notificacion_canal_descripcion) }
        contexto.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    /** Si la app puede publicar notificaciones: el usuario no las ha bloqueado y, desde Android 13, ha dado el permiso. */
    fun sePuedeNotificar(contexto: Context): Boolean =
        tienePermiso(contexto) && NotificationManagerCompat.from(contexto).areNotificationsEnabled()

    /** `POST_NOTIFICATIONS` solo existe desde Android 13 (API 33); antes no hacía falta pedirlo. */
    fun tienePermiso(contexto: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /**
     * Publica "¡La caja de tu club está llena!". Al tocarla se abre la app.
     * Si el permiso se ha retirado, no hace nada (la app nunca se cierra por eso).
     */
    fun mostrarCajaLlena(contexto: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        // FLAG_IMMUTABLE es obligatorio desde Android 12: nadie puede cambiar el Intent que se abre.
        val abrirApp = PendingIntent.getActivity(
            contexto,
            0,
            Intent(contexto, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notificacion = NotificationCompat.Builder(contexto, CANAL_CAJA_LLENA)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(contexto.getString(R.string.notificacion_caja_llena_titulo))
            .setContentText(contexto.getString(R.string.notificacion_caja_llena_texto))
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(contexto).notify(ID_CAJA_LLENA, notificacion)
    }
}
