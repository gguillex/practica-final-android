package es.ucam.clubpadel.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import es.ucam.clubpadel.data.model.ReglasJuego
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * [ClubRepository] con Cloud Firestore. Es la única clase que conoce las rutas del club.
 *
 * Recibe `FirebaseAuth` para saber de quién es el club: el `uid` siempre sale de la sesión,
 * nunca de un parámetro, y así no se puede escribir en el club de otro por error.
 */
class FirestoreClubRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : ClubRepository {

    override suspend fun crearClub(nombreClub: String): Result<Unit> = conErroresDeClub {
        val usuario = documentoDelUsuario()
        // Un WriteBatch escribe los 6 documentos a la vez: o se crean todos o ninguno,
        // así nunca queda un club a medias (con dinero pero sin zonas).
        val lote = firestore.batch()
        lote.set(
            usuario,
            mapOf(
                EsquemaFirestore.NOMBRE_CLUB to nombreClub,
                EsquemaFirestore.DINERO to ReglasJuego.DINERO_INICIAL,
                // Hora del servidor, no del móvil (D6): la caja empieza a contar desde aquí.
                EsquemaFirestore.ULTIMA_RECOGIDA to FieldValue.serverTimestamp(),
                EsquemaFirestore.NOTIFICACIONES_ACTIVAS to false,
            ),
        )
        ReglasJuego.zonasIniciales().forEach { zona ->
            lote.set(
                usuario.collection(EsquemaFirestore.ZONAS).document(zona.id),
                mapOf(EsquemaFirestore.NIVEL to zona.nivel),
            )
        }
        lote.commit().await()
    }

    /** `users/{uid}` del usuario con sesión iniciada. Sin sesión lanza [ErrorClub.SinSesion]. */
    private fun documentoDelUsuario(): DocumentReference {
        val uid = auth.currentUser?.uid ?: throw ErrorClub.SinSesion()
        return firestore.collection(EsquemaFirestore.USERS).document(uid)
    }

    /** Ejecuta [bloque] y convierte cualquier excepción en un [ErrorClub]. */
    private inline fun <T> conErroresDeClub(bloque: () -> T): Result<T> =
        try {
            Result.success(bloque())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e.comoErrorClub())
        }
}

/** Traduce una excepción de Firestore a un [ErrorClub]. */
internal fun Exception.comoErrorClub(): ErrorClub = when {
    this is ErrorClub -> this
    this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.UNAVAILABLE ->
        ErrorClub.SinConexion(this)
    else -> ErrorClub.Desconocido(this)
}
