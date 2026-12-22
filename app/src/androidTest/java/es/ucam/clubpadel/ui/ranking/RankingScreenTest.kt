package es.ucam.clubpadel.ui.ranking

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.platform.app.InstrumentationRegistry
import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.PuestoRanking
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** HU-23 sobre la pantalla sin estado: lista con el club propio destacado, carga, vacío y sin conexión. */
class RankingScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext

    private fun texto(@StringRes id: Int, vararg argumentos: Any): String = contexto.getString(id, *argumentos)

    private var reintentos = 0
    private var vueltas = 0

    private fun mostrar(estado: RankingUiState) {
        composeRule.setContent {
            ClubPadelTheme {
                RankingScreen(uiState = estado, onReintentarClick = { reintentos++ }, onVolverClick = { vueltas++ })
            }
        }
    }

    /** 20 clubes de mayor a menor; el propio es el del [puestoPropio]. */
    private fun veinteClubes(puestoPropio: Int?) = RankingUiState(
        cargando = false,
        puestos = (1..20).map { PuestoRanking("c$it", "Club $it", (21 - it) * 1_000L, esPropio = it == puestoPropio) },
    )

    @Test
    fun el_club_propio_se_destaca_y_los_demas_no() {
        mostrar(veinteClubes(puestoPropio = 2))

        composeRule.onNodeWithContentDescription(texto(R.string.ranking_descripcion, 1, "Club 1", 20_000L.comoMonedas())).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(texto(R.string.ranking_descripcion_propio, 2, "Club 2", 19_000L.comoMonedas())).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.ranking_explicacion)).assertIsDisplayed()
    }

    @Test
    fun se_llega_hasta_el_puesto_20_y_se_explica_que_falta_el_propio() {
        mostrar(veinteClubes(puestoPropio = null))

        composeRule.onNodeWithText(texto(R.string.ranking_falta_el_propio)).assertIsDisplayed()
        val ultimo = texto(R.string.ranking_descripcion, 20, "Club 20", 1_000L.comoMonedas())
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasContentDescription(ultimo))
        composeRule.onNodeWithContentDescription(ultimo).assertIsDisplayed()
    }

    @Test
    fun sin_clubes_se_explica_como_aparecer() {
        mostrar(RankingUiState(cargando = false))

        composeRule.onNodeWithText(texto(R.string.ranking_vacio)).assertIsDisplayed()
    }

    @Test
    fun mientras_carga_se_ve_la_rueda_y_se_puede_volver() {
        mostrar(RankingUiState(cargando = true))

        composeRule.onNodeWithContentDescription(texto(R.string.cargando)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(texto(R.string.detalle_volver)).performClick()
        assertEquals(1, vueltas)
    }

    @Test
    fun sin_conexion_se_muestra_el_error_y_se_puede_reintentar() {
        mostrar(RankingUiState(cargando = false, error = R.string.error_sin_conexion))

        composeRule.onNodeWithText(texto(R.string.error_sin_conexion)).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.reintentar)).performClick()
        assertEquals(1, reintentos)
    }
}
