package es.ucam.clubpadel.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

/**
 * Si el móvil tiene conexión a internet (HU-19).
 *
 * Es una interfaz, como los repositorios de Firebase, para que los ViewModels no conozcan
 * `ConnectivityManager` y en los tests se pueda simular "sin conexión" con un falso.
 */
interface ConexionRepository {

    /** `true` mientras hay una red con internet. Emite el valor actual nada más empezar a observar. */
    fun observarConexion(): Flow<Boolean>
}

/**
 * [ConexionRepository] con `ConnectivityManager` de Android.
 *
 * `registerDefaultNetworkCallback` avisa cada vez que cambia la red por defecto (wifi, datos o
 * ninguna, por ejemplo al activar el modo avión). `callbackFlow` convierte esos avisos en un
 * `Flow` y `awaitClose` quita el callback cuando nadie lo observa, igual que las escuchas de
 * Firestore. Necesita el permiso `ACCESS_NETWORK_STATE`, que no hay que pedir al usuario.
 */
class AndroidConexionRepository @Inject constructor(
    @param:ApplicationContext private val contexto: Context,
) : ConexionRepository {

    override fun observarConexion(): Flow<Boolean> = callbackFlow {
        val gestor = contexto.getSystemService(ConnectivityManager::class.java)
        // Valor inicial: si al empezar no hay ninguna red, el callback no avisaría de nada.
        trySend(gestor.tieneInternet(gestor.activeNetwork))

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(red: Network, capacidades: NetworkCapabilities) {
                trySend(capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))
            }

            override fun onLost(red: Network) {
                trySend(false)
            }
        }
        gestor.registerDefaultNetworkCallback(callback)
        awaitClose { gestor.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()

    private fun ConnectivityManager.tieneInternet(red: Network?): Boolean =
        getNetworkCapabilities(red)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
}
