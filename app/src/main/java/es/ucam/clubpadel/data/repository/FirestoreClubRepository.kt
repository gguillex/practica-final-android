package es.ucam.clubpadel.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Transaction
import es.ucam.clubpadel.data.model.Club
import es.ucam.clubpadel.data.model.ReglasJuego
import es.ucam.clubpadel.data.model.Zona
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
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
    private val reloj: Reloj,
) : ClubRepository {

    /**
     * `callbackFlow` convierte el *listener* de Firestore (un callback) en un `Flow`:
     * cada snapshot nuevo se envía con `trySend`, y `awaitClose` quita el listener cuando
     * nadie recoge el `Flow` (por ejemplo, al salir del juego), para no dejar escuchas abiertas.
     */
    override fun observarClub(): Flow<Club> = callbackFlow {
        val registro = documentoDelUsuario().addSnapshotListener { documento, error ->
            when {
                error != null -> close(error.comoErrorClub())
                documento == null -> close(ErrorClub.Desconocido())
                documento.exists() -> trySend(documento.aClub())
                // Sin conexión y sin caché, Firestore responde "no existe" desde la caché local:
                // no es que falte el club, es que todavía no se ha podido leer.
                documento.metadata.isFromCache -> close(ErrorClub.SinConexion())
                else -> close(ErrorClub.ClubNoEncontrado())
            }
        }
        awaitClose { registro.remove() }
    }

    override fun observarZonas(): Flow<List<Zona>> = callbackFlow {
        val registro = documentoDelUsuario().collection(EsquemaFirestore.ZONAS)
            .addSnapshotListener { consulta, error ->
                when {
                    error != null -> close(error.comoErrorClub())
                    consulta == null -> close(ErrorClub.Desconocido())
                    !consulta.isEmpty -> trySend(consulta.documents.aZonas())
                    consulta.metadata.isFromCache -> close(ErrorClub.SinConexion())
                    else -> close(ErrorClub.ClubNoEncontrado())
                }
            }
        awaitClose { registro.remove() }
    }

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

    /**
     * Recoge la caja en una transacción de Firestore (HU-05).
     *
     * `runTransaction` lee el club **en el servidor**, calcula con `ReglasJuego` y escribe; si
     * otra escritura cambia el club entretanto, Firestore repite la función con los datos
     * nuevos. Así dos pulsaciones rápidas (o dos móviles) no cobran dos veces: la segunda lee
     * la `ultimaRecogida` que acaba de escribir la primera y su pendiente es casi 0.
     *
     * Lo pendiente se calcula con la hora del móvil, pero lo que se guarda es la hora del
     * servidor (D6). Adelantar el reloj del móvil daría como mucho una caja llena: el tope la limita.
     */
    override suspend fun recogerCaja(): Result<Long> = conErroresDeClub {
        val usuario = documentoDelUsuario()
        firestore.runTransaction { transaccion ->
            val leido = transaccion.leerClub(usuario)
            val cobrado = leido.pendienteAhora()
            transaccion.update(
                usuario,
                mapOf(
                    EsquemaFirestore.DINERO to leido.dinero + cobrado,
                    EsquemaFirestore.ULTIMA_RECOGIDA to FieldValue.serverTimestamp(),
                ),
            )
            cobrado
        }.await()
    }

    /**
     * Mejora una zona en una transacción (HU-06).
     *
     * El saldo se comprueba con el dinero leído **dentro** de la transacción, no con el que
     * enseña la pantalla: si entretanto se gastó desde otro móvil, la mejora falla y el saldo
     * nunca queda negativo.
     *
     * Además recoge la caja: lo pendiente se calcula con los niveles actuales, y si no se cobrara
     * antes, el nivel nuevo multiplicaría también lo ganado antes de mejorar.
     */
    override suspend fun mejorarZona(zonaId: String): Result<Unit> = conErroresDeClub {
        val usuario = documentoDelUsuario()
        val documentoZona = usuario.collection(EsquemaFirestore.ZONAS).document(zonaId)
        firestore.runTransaction { transaccion ->
            val leido = transaccion.leerClub(usuario)
            val nivel = ReglasJuego.nivelDe(leido.zonas, zonaId)
            if (nivel == 0) throw ErrorClub.ZonaNoEncontrada()
            if (!ReglasJuego.puedeMejorar(leido.dinero, zonaId, nivel)) throw ErrorClub.SaldoInsuficiente()

            val coste = ReglasJuego.costeMejora(zonaId, nivel)
            transaccion.update(
                usuario,
                mapOf(
                    EsquemaFirestore.DINERO to leido.dinero - coste + leido.pendienteAhora(),
                    EsquemaFirestore.ULTIMA_RECOGIDA to FieldValue.serverTimestamp(),
                ),
            )
            transaccion.update(documentoZona, EsquemaFirestore.NIVEL, nivel + 1)
        }.await()
    }

    /** El club tal y como se ha leído dentro de una transacción. */
    private data class ClubLeido(
        val dinero: Long,
        val ultimaRecogidaMillis: Long?,
        val zonas: List<Zona>,
    )

    /**
     * Lee `users/{uid}` y sus 5 zonas dentro de la transacción. En una transacción hay que
     * hacer todas las lecturas antes de la primera escritura.
     */
    private fun Transaction.leerClub(usuario: DocumentReference): ClubLeido {
        val club = get(usuario)
        if (!club.exists()) throw ErrorClub.ClubNoEncontrado()
        val zonas = ReglasJuego.ZONAS.mapNotNull { zonaId ->
            val nivel = get(usuario.collection(EsquemaFirestore.ZONAS).document(zonaId))
                .getLong(EsquemaFirestore.NIVEL) ?: return@mapNotNull null
            Zona(id = zonaId, nivel = nivel.toInt())
        }
        return ClubLeido(
            dinero = club.getLong(EsquemaFirestore.DINERO) ?: 0L,
            ultimaRecogidaMillis = club.getTimestamp(EsquemaFirestore.ULTIMA_RECOGIDA)?.toDate()?.time,
            zonas = zonas,
        )
    }

    /** Lo que hay en la caja ahora mismo, con las fórmulas de `ReglasJuego`. */
    private fun ClubLeido.pendienteAhora(): Long {
        val ultima = ultimaRecogidaMillis ?: return 0L
        return ReglasJuego.pendiente((reloj.ahoraMillis() - ultima) / 1_000, zonas)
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

/** Convierte el documento `users/{uid}` en un [Club]. */
private fun DocumentSnapshot.aClub(): Club = Club(
    nombreClub = getString(EsquemaFirestore.NOMBRE_CLUB).orEmpty(),
    dinero = getLong(EsquemaFirestore.DINERO) ?: 0L,
    // Justo después de escribir serverTimestamp(), el valor local aún no ha vuelto del servidor:
    // ESTIMATE da la hora estimada en lugar de null mientras tanto.
    ultimaRecogidaMillis = getTimestamp(
        EsquemaFirestore.ULTIMA_RECOGIDA,
        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
    )?.toDate()?.time,
    notificacionesActivas = getBoolean(EsquemaFirestore.NOTIFICACIONES_ACTIVAS) ?: false,
)

/** Convierte los documentos de `zonas` en la lista de [Zona] en el orden de `ReglasJuego.ZONAS`. */
private fun List<DocumentSnapshot>.aZonas(): List<Zona> =
    mapNotNull { documento ->
        val nivel = documento.getLong(EsquemaFirestore.NIVEL) ?: return@mapNotNull null
        Zona(id = documento.id, nivel = nivel.toInt())
    }
        .filter { it.id in ReglasJuego.ZONAS }
        .sortedBy { ReglasJuego.ZONAS.indexOf(it.id) }

/**
 * Traduce una excepción de Firestore a un [ErrorClub].
 *
 * Si se lanza un [ErrorClub] dentro de una transacción, Firestore puede devolverlo envuelto
 * en otra excepción: por eso se mira también la causa.
 */
internal fun Exception.comoErrorClub(): ErrorClub {
    val causa = cause
    return when {
        this is ErrorClub -> this
        causa is ErrorClub -> causa
        this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.UNAVAILABLE ->
            ErrorClub.SinConexion(this)
        // Las reglas niegan el acceso cuando no hay sesión o el uid no es el del club.
        this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            ErrorClub.SinSesion()
        else -> ErrorClub.Desconocido(this)
    }
}
