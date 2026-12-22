package es.ucam.clubpadel.ui.club

import androidx.annotation.StringRes

/**
 * Estado de las pantallas del juego (Inicio, Club, Detalle y Estadísticas), que comparten
 * el mismo `ClubViewModel`.
 *
 * Todos los números ya vienen calculados con `ReglasJuego`: las pantallas solo los pintan.
 * Los valores por defecto representan "cargando".
 *
 * @property error error al cargar el club: la pantalla entera muestra el mensaje y "Reintentar".
 * @property errorOperacion error al recoger o mejorar: se muestra un momento y se limpia con
 * `errorMostrado()`, sin tapar la pantalla.
 * @property monedasRecogidas lo cobrado en la última recogida, mientras se anima la moneda (HU-20).
 * @property zonaMejorando id de la zona que se está mejorando, para desactivar su botón.
 * @property segundosHastaLlenar segundos reales hasta que la caja llegue al tope (0 si ya está llena).
 * @property notificacionesActivas el jugador quiere el aviso de caja llena (HU-13, HU-14).
 * @property escudo foto del escudo en JPEG (HU-22), o `null` si el club no tiene.
 * @property guardandoEscudo se está guardando o quitando el escudo: sus botones se desactivan.
 */
data class ClubUiState(
    val cargando: Boolean = true,
    @param:StringRes val error: Int? = null,
    val nombreClub: String = "",
    val dinero: Long = 0L,
    val zonas: List<ZonaUi> = emptyList(),
    val ingresosPorSegundo: Long = 0L,
    val pendiente: Long = 0L,
    val topeCaja: Long = 0L,
    val segundosHastaLlenar: Long = 0L,
    val nivelRecepcion: Int = 0,
    val horasTope: Long = 0L,
    val notificacionesActivas: Boolean = false,
    val escudo: ByteArray? = null,
    val guardandoEscudo: Boolean = false,
    val jugadoresEnPista: Int = 0,
    val visitantes: Int = 0,
    val recogiendo: Boolean = false,
    val zonaMejorando: String? = null,
    @param:StringRes val errorOperacion: Int? = null,
    val monedasRecogidas: Long? = null,
) {
    /** La caja ha llegado al tope: deja de sumar hasta que se recoja. */
    val cajaLlena: Boolean get() = topeCaja > 0 && pendiente >= topeCaja

    /** Lo lleno que está la caja, de 0 a 1, para la barra de progreso. */
    val progresoCaja: Float get() = if (topeCaja > 0) pendiente.toFloat() / topeCaja else 0f

    /** Se puede recoger si hay algo en la caja y no hay otra recogida en marcha. */
    val sePuedeRecoger: Boolean get() = pendiente > 0 && !recogiendo

    fun zona(zonaId: String): ZonaUi? = zonas.firstOrNull { it.id == zonaId }
}

/**
 * Una zona lista para pintar: su nivel y los números que salen de él.
 *
 * @property sePuedeMejorar hay saldo para pagar la mejora. Si no, el botón Mejorar se desactiva.
 * @property faltanParaMejorar monedas que faltan para pagar la mejora (0 si ya hay saldo).
 * @property horasDeCaja horas de ingresos que caben en la caja con este nivel. Solo tiene
 * sentido en la recepción, que no genera dinero sino tope; en el resto es 0.
 * @property aspecto 1, 2 o 3: con qué imagen se dibuja en la escena (HU-15).
 * @property pistasConstruidas pistas dibujadas ahora y [pistasSiguienteNivel] tras mejorar (solo pistas).
 * @property porcentajeIngresos lo que aporta a los ingresos del club, de 0 a 100 (Detalle).
 * @property dineroTrasMejorar monedas que quedarían después de pagar la mejora ("Te quedarán…").
 */
data class ZonaUi(
    val id: String,
    val nivel: Int,
    val ingresosPorSegundo: Long,
    val ingresosSiguienteNivel: Long,
    val costeMejora: Long,
    val sePuedeMejorar: Boolean,
    val faltanParaMejorar: Long = 0L,
    val horasDeCaja: Long = 0L,
    val horasDeCajaSiguienteNivel: Long = 0L,
    val aspecto: Int = 1,
    val pistasConstruidas: Int = 0,
    val pistasSiguienteNivel: Int = 0,
    val porcentajeIngresos: Int = 0,
    val ingresosTotales: Long = 0L,
    val dineroTrasMejorar: Long = 0L,
)
