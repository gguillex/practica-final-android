package es.ucam.clubpadel.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Rutas de navegación *type-safe* (D9).
 *
 * Cada destino es un tipo `@Serializable`: un `data object` si no recibe nada y una
 * `data class` si recibe parámetros. Si se escribe mal una ruta o falta un parámetro,
 * el error sale al compilar y no con la app en marcha, como pasaría con rutas de texto.
 *
 * Van dentro de `Rutas` para no chocar con los modelos de datos (`Rutas.Club` frente a `Club`).
 */
object Rutas {

    /** Grafo de autenticación: lo que se ve sin sesión iniciada. */
    @Serializable
    data object GrafoAuth

    @Serializable
    data object Login

    @Serializable
    data object Registro

    /**
     * Grafo del juego: lo que se ve con sesión iniciada.
     *
     * Agrupa las pantallas que comparten `ClubViewModel`: el ViewModel se guarda en la
     * entrada de este grafo y vive mientras se navega entre ellas (ver `viewModelDelGrafoJuego`).
     */
    @Serializable
    data object GrafoJuego

    @Serializable
    data object Inicio

    /** Escena 2D del club a pantalla completa, sin barra de navegación. */
    @Serializable
    data object Club

    /** Detalle de una zona: recibe su identificador (`pistas`, `cafeteria`, `tienda`, `academia` o `recepcion`). */
    @Serializable
    data class Detalle(val zonaId: String)

    @Serializable
    data object Estadisticas

    /** Los clubes que más han ganado (HU-23). Se abre desde Estadísticas. */
    @Serializable
    data object Ranking

    @Serializable
    data object Perfil
}
