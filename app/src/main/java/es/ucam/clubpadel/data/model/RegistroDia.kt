package es.ucam.clubpadel.data.model

import java.time.LocalDate

/**
 * Lo recogido en un día, tal y como se guarda en `users/{uid}/historial/{yyyy-MM-dd}` (HU-11).
 *
 * El id del documento es la fecha ([clave]): así cada día tiene un único documento y dos
 * recogidas del mismo día suman en él en lugar de crear dos.
 *
 * @property total monedas recogidas ese día.
 * @property porZona monedas de cada zona (`pistas`, `cafeteria`…). La suma de los valores es [total].
 */
data class RegistroDia(
    val fecha: LocalDate,
    val total: Long = 0L,
    val porZona: Map<String, Long> = emptyMap(),
) {
    /** Id del documento del día: la fecha en formato ISO, `2026-12-21`. */
    val clave: String get() = claveDe(fecha)

    /**
     * El registro después de sumarle una recogida. Es lo mismo que hace Firestore con
     * `FieldValue.increment` en la transacción; aquí se usa en los tests y en el repositorio falso.
     */
    fun mas(recogidoPorZona: Map<String, Long>): RegistroDia {
        val zonas = (porZona.keys + recogidoPorZona.keys)
            .associateWith { (porZona[it] ?: 0L) + (recogidoPorZona[it] ?: 0L) }
        return copy(total = total + recogidoPorZona.values.sum(), porZona = zonas)
    }

    companion object {
        /** `yyyy-MM-dd`: `LocalDate.toString()` ya escribe la fecha así. Ordenado como texto, queda ordenado por fecha. */
        fun claveDe(fecha: LocalDate): String = fecha.toString()
    }
}
