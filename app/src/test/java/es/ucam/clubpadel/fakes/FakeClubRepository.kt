package es.ucam.clubpadel.fakes

import es.ucam.clubpadel.data.repository.ClubRepository
import es.ucam.clubpadel.data.repository.ErrorClub

/** [ClubRepository] falso para los tests: guarda los clubes creados en una lista. */
class FakeClubRepository : ClubRepository {

    val clubesCreados = mutableListOf<String>()
    var errorAlCrear: ErrorClub? = null

    override suspend fun crearClub(nombreClub: String): Result<Unit> {
        errorAlCrear?.let { return Result.failure(it) }
        clubesCreados += nombreClub
        return Result.success(Unit)
    }
}
