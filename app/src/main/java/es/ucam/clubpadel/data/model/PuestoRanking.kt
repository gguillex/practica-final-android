package es.ucam.clubpadel.data.model

/**
 * Un club del ranking global (HU-23), tal y como se guarda en `ranking/{uid}`.
 *
 * @property id el `uid` de su dueño. Solo sirve para distinguir dos clubes que se llamen igual.
 * @property totalGanado todas las monedas cobradas desde que existe el ranking. No es el saldo:
 * así gastar en mejoras nunca hace bajar puestos.
 * @property esPropio es el club del jugador que está mirando el ranking.
 */
data class PuestoRanking(
    val id: String,
    val nombreClub: String,
    val totalGanado: Long,
    val esPropio: Boolean = false,
)
