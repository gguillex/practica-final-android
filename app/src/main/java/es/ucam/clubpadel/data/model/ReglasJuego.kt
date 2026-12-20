package es.ucam.clubpadel.data.model

import kotlin.math.floor
import kotlin.math.pow

/**
 * Todas las fórmulas y números del juego (TT-08).
 *
 * Son funciones puras: solo dependen de sus parámetros, no leen la hora ni Firestore.
 * Así se prueban con tests unitarios sin emulador y se pueden ajustar tocando un solo archivo.
 * Ningún número del juego vive fuera de aquí.
 *
 * El dinero son monedas enteras (`Long`) y los cálculos con decimales redondean hacia abajo.
 */
object ReglasJuego {

    // Identificadores de las zonas: son también los id de los documentos de Firestore
    // y el parámetro de la ruta del Detalle.
    const val PISTAS = "pistas"
    const val CAFETERIA = "cafeteria"
    const val TIENDA = "tienda"
    const val ACADEMIA = "academia"
    const val RECEPCION = "recepcion"

    /** Las 5 zonas en el orden en que se muestran. */
    val ZONAS: List<String> = listOf(PISTAS, CAFETERIA, TIENDA, ACADEMIA, RECEPCION)

    /** Estado de un club recién creado (HU-01). */
    const val DINERO_INICIAL = 100L
    const val NIVEL_INICIAL = 1

    /** El coste de mejora crece un 15 % por nivel. */
    const val CRECIMIENTO_COSTE = 1.15
    private const val MARGEN_REDONDEO = 1e-6

    /** Cada nivel de recepción permite acumular 2 horas de ingresos en la caja. */
    const val SEGUNDOS_DE_TOPE_POR_NIVEL = 7_200L

    // Números de ambientación de la escena (HU-15): se calculan, no se guardan.
    const val PISTAS_MAXIMAS = 6
    const val JUGADORES_POR_PISTA = 4
    const val VISITANTES_POR_NIVEL_DE_RECEPCION = 2
    const val NIVEL_ASPECTO_2 = 5
    const val NIVEL_ASPECTO_3 = 10

    /** Ingresos base en monedas por segundo. Recepción no genera: sube el tope de la caja. */
    private val INGRESOS_BASE: Map<String, Long> = mapOf(
        PISTAS to 5L,
        CAFETERIA to 2L,
        TIENDA to 1L,
        ACADEMIA to 3L,
        RECEPCION to 0L,
    )

    /** Coste base de mejora en monedas. */
    private val COSTE_BASE: Map<String, Long> = mapOf(
        PISTAS to 200L,
        CAFETERIA to 80L,
        TIENDA to 50L,
        ACADEMIA to 150L,
        RECEPCION to 100L,
    )

    /** Ingresos de una zona en monedas por segundo: `ingresosBase · nivel`. Una zona desconocida no genera. */
    fun ingresosPorSegundo(zonaId: String, nivel: Int): Long =
        (INGRESOS_BASE[zonaId] ?: 0L) * nivel.coerceAtLeast(0)

    /** Suma de los ingresos por segundo de todas las zonas del club. */
    fun ingresosTotalesPorSegundo(zonas: List<Zona>): Long =
        zonas.sumOf { ingresosPorSegundo(it.id, it.nivel) }

    /**
     * Coste de subir una zona desde [nivel] al siguiente: `costeBase · 1,15^nivel`, redondeado hacia abajo.
     *
     * Una zona desconocida devuelve `Long.MAX_VALUE` para que nunca se pueda pagar.
     */
    fun costeMejora(zonaId: String, nivel: Int): Long {
        val base = COSTE_BASE[zonaId] ?: return Long.MAX_VALUE
        // 1,15 no se representa exacto en Double: 200 · 1,15 da 229,99999999999997.
        // El margen evita que floor() lo deje en 229 en vez de 230.
        // toLong() satura en Long.MAX_VALUE si el número es enorme, así que no se desborda.
        return floor(base * CRECIMIENTO_COSTE.pow(nivel) + MARGEN_REDONDEO).toLong()
    }

    /** Si con [dinero] se puede pagar la mejora de la zona. Así el saldo nunca queda negativo. */
    fun puedeMejorar(dinero: Long, zonaId: String, nivel: Int): Boolean =
        dinero >= costeMejora(zonaId, nivel)

    /** Segundos de ingresos que caben en la caja: `7200 · nivel de recepción`. */
    fun topeSegundos(nivelRecepcion: Int): Long =
        SEGUNDOS_DE_TOPE_POR_NIVEL * nivelRecepcion.coerceAtLeast(0)

    /** Dinero máximo que puede acumular la caja con estas zonas. */
    fun topeMonedas(zonas: List<Zona>): Long =
        topeSegundos(nivelDe(zonas, RECEPCION)) * ingresosTotalesPorSegundo(zonas)

    /**
     * Segundos que cuentan para la caja: los transcurridos desde la última recogida, sin pasar del tope.
     *
     * Si el tiempo es negativo (el reloj del móvil va por detrás del servidor), cuenta como 0.
     */
    fun segundosAcumulados(segundosDesdeRecogida: Long, nivelRecepcion: Int): Long =
        segundosDesdeRecogida.coerceIn(0L, topeSegundos(nivelRecepcion))

    /**
     * Lo que ha ganado cada zona desde la última recogida: `min(tiempo, tope) · ingresos de la zona`.
     *
     * Se usa al recoger para sumar a la vez el total y el reparto por zona del historial.
     */
    fun pendientePorZona(segundosDesdeRecogida: Long, zonas: List<Zona>): Map<String, Long> {
        val segundos = segundosAcumulados(segundosDesdeRecogida, nivelDe(zonas, RECEPCION))
        return zonas.associate { it.id to segundos * ingresosPorSegundo(it.id, it.nivel) }
    }

    /** Dinero pendiente de recoger: `min(ahora − ultimaRecogida, tope) · Σ ingresos de las zonas`. */
    fun pendiente(segundosDesdeRecogida: Long, zonas: List<Zona>): Long =
        pendientePorZona(segundosDesdeRecogida, zonas).values.sum()

    /** Aspecto con el que se dibuja una zona: 1 (niveles 1 a 4), 2 (5 a 9) o 3 (10 o más). */
    fun aspectoDe(nivel: Int): Int = when {
        nivel >= NIVEL_ASPECTO_3 -> 3
        nivel >= NIVEL_ASPECTO_2 -> 2
        else -> 1
    }

    /** Pistas dibujadas en la escena: una por nivel, hasta 6. */
    fun pistasConstruidas(nivelPistas: Int): Int = nivelPistas.coerceIn(0, PISTAS_MAXIMAS)

    /** Jugadores en pista: 4 por pista construida. */
    fun jugadoresEnPista(nivelPistas: Int): Int = JUGADORES_POR_PISTA * pistasConstruidas(nivelPistas)

    /** Visitantes del club: los jugadores en pista más 2 por nivel de recepción. */
    fun visitantes(nivelPistas: Int, nivelRecepcion: Int): Int =
        jugadoresEnPista(nivelPistas) + VISITANTES_POR_NIVEL_DE_RECEPCION * nivelRecepcion.coerceAtLeast(0)

    /** Nivel de una zona dentro de la lista, o 0 si no está. */
    fun nivelDe(zonas: List<Zona>, zonaId: String): Int =
        zonas.firstOrNull { it.id == zonaId }?.nivel ?: 0

    /** Las 5 zonas de un club recién creado, todas en nivel 1. */
    fun zonasIniciales(): List<Zona> = ZONAS.map { Zona(id = it, nivel = NIVEL_INICIAL) }
}
