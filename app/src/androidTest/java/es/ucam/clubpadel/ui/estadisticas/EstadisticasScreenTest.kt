package es.ucam.clubpadel.ui.estadisticas

import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.platform.app.InstrumentationRegistry
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.time.LocalDate

/**
 * Estadísticas (HU-12) con una semana de ejemplo: se ven el gráfico, el reparto por zona y,
 * deslizando hacia arriba, hasta el día más antiguo de "Lo ganado cada día".
 *
 * Guarda dos capturas (arriba y al final de la lista) para comparar el aspecto antes y después
 * de cambios en la pantalla: `adb exec-out run-as es.ucam.clubpadel cat files/capturas/estadisticas-arriba.png`.
 */
class EstadisticasScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val contexto = instrumentacion.targetContext

    private val hoy = LocalDate.now()
    private val totales = listOf(52_800L, 61_600L, 74_800L, 38_720L, 92_400L, 105_600L, 140_800L)

    private val semana = EstadisticasUiState(
        cargando = false,
        dias = totales.mapIndexed { i, total -> DiaUi(hoy.minusDays(6L - i), total, esHoy = i == 6, esAyer = i == 5) },
        repartoPorZona = listOf(
            PorcentajeZona("pistas", 580L, 58),
            PorcentajeZona("academia", 230L, 23),
            PorcentajeZona("cafeteria", 150L, 15),
            PorcentajeZona("tienda", 40L, 4),
        ),
    )

    private fun texto(id: Int, vararg argumentos: Any): String = contexto.getString(id, *argumentos)

    private fun capturar(nombre: String) {
        composeRule.waitForIdle()
        Thread.sleep(PAUSA)
        val imagen: Bitmap = instrumentacion.uiAutomation.takeScreenshot()
        val carpeta = File(contexto.filesDir, "capturas").apply { mkdirs() }
        File(carpeta, "$nombre.png").outputStream().use { imagen.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun se_ven_las_tres_tarjetas_y_se_llega_al_dia_mas_antiguo() {
        composeRule.setContent {
            ClubPadelTheme(oscuro = false) { EstadisticasScreen(uiState = semana, onReintentarClick = {}, onVerRankingClick = {}) }
        }
        composeRule.onNodeWithText(texto(R.string.estadisticas_grafico_titulo)).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.estadisticas_por_zona)).assertIsDisplayed()
        // Hoy es el primer día de la lista.
        composeRule.onNodeWithText(texto(R.string.estadisticas_ganado, 140_800L.comoMonedas())).assertExists()
        capturar("estadisticas-arriba")

        repeat(DESLIZAMIENTOS) { composeRule.onRoot().performTouchInput { swipeUp() } }
        // El día más antiguo (hace 6 días) es el último de la lista.
        composeRule.onNodeWithText(texto(R.string.estadisticas_ganado, 52_800L.comoMonedas())).assertIsDisplayed()
        capturar("estadisticas-abajo")
    }

    private companion object {
        const val DESLIZAMIENTOS = 3
        const val PAUSA = 800L
    }
}
