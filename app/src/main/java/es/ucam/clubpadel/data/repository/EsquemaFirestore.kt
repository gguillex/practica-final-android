package es.ucam.clubpadel.data.repository

/**
 * Nombres de colecciones y campos de Firestore, escritos una sola vez.
 *
 * ```
 * users/{uid}                          nombreClub, dinero, ultimaRecogida, notificacionesActivas, escudo
 * users/{uid}/zonas/{zonaId}           nivel
 * users/{uid}/historial/{yyyy-MM-dd}   total, porZona
 * ranking/{uid}                        nombreClub, totalGanado
 * ```
 *
 * Si se escribe mal un nombre como texto suelto, Firestore no da error: lee un campo vacío.
 * Con constantes, una errata es un error de compilación.
 */
internal object EsquemaFirestore {
    const val USERS = "users"
    const val ZONAS = "zonas"
    const val HISTORIAL = "historial"
    const val RANKING = "ranking"

    const val NOMBRE_CLUB = "nombreClub"
    const val DINERO = "dinero"
    const val ULTIMA_RECOGIDA = "ultimaRecogida"
    const val NOTIFICACIONES_ACTIVAS = "notificacionesActivas"
    const val ESCUDO = "escudo"

    const val NIVEL = "nivel"

    const val TOTAL = "total"
    const val POR_ZONA = "porZona"

    const val TOTAL_GANADO = "totalGanado"
}
