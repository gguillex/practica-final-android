package es.ucam.clubpadel.capturas

import android.graphics.Bitmap
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import es.ucam.clubpadel.HiltTestActivity
import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.PuestoRanking
import es.ucam.clubpadel.data.model.RegistroDia
import es.ucam.clubpadel.data.model.Zona
import es.ucam.clubpadel.fakes.ConexionFalsa
import es.ucam.clubpadel.fakes.FakeAuthRepository
import es.ucam.clubpadel.fakes.FakeClubRepository
import es.ucam.clubpadel.fakes.fotoDePrueba
import es.ucam.clubpadel.ui.ClubPadelApp
import es.ucam.clubpadel.ui.perfil.comoEscudoJpeg
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.time.LocalDate
import javax.inject.Inject

/**
 * Hace capturas de las pantallas para el README (`docs/capturas`) con un club de ejemplo:
 * Club Los Pinos, 48.750 monedas, zonas en niveles variados (se ven los tres aspectos de las
 * imágenes) y la caja al 70 %. Para que los números salgan con punto, el emulador tiene que
 * estar en español de España (`adb shell cmd locale set-device-locale es-ES`).
 *
 * Sin un proyecto de Firebase real no se puede iniciar sesión, así que la app se monta con los
 * repositorios falsos. Las imágenes se guardan en la carpeta privada de la app; se sacan con:
 * `adb exec-out run-as es.ucam.clubpadel cat files/capturas/inicio.png > inicio.png`
 */
@HiltAndroidTest
class CapturasPantallaTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Inject
    lateinit var authRepository: FakeAuthRepository

    @Inject
    lateinit var clubRepository: FakeClubRepository

    @Inject
    lateinit var conexion: ConexionFalsa

    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val contexto = instrumentacion.targetContext

    private fun texto(@StringRes id: Int): String = contexto.getString(id)

    @Before
    fun prepararClubDeLosBocetos() {
        hiltRule.inject()
        authRepository.usuarioActual = "uid-jugador@ejemplo.com"
        val ahora = System.currentTimeMillis()
        clubRepository.club.value = clubRepository.club.value.copy(
            nombreClub = "Club Los Pinos",
            dinero = 48_750L,
            // Recepción en el nivel 4: tope de 8 h. 5 h 36 min sin recoger = 70 % de la caja.
            ultimaRecogidaMillis = ahora - 20_160_000L,
            notificacionesActivas = true,
            escudo = fotoDePrueba().comoEscudoJpeg(),
        )
        clubRepository.ranking.value = listOf(
            PuestoRanking("a", "Pádel Norte", 1_204_500L),
            PuestoRanking("b", "Smash Murcia", 862_140L),
            PuestoRanking(FakeClubRepository.MI_UID, "Club Los Pinos", 566_720L, esPropio = true),
            PuestoRanking("c", "La Red", 431_900L),
            PuestoRanking("d", "Bandeja y Víbora", 98_350L),
            PuestoRanking("e", "Pista Central", 12_300L),
        ).associateBy { it.id }
        // Niveles variados: pistas y tienda con el aspecto 2, cafetería con el 3, el resto con el 1.
        clubRepository.zonas.value = listOf(
            Zona("pistas", NIVEL_PISTAS), Zona("cafeteria", 10), Zona("tienda", 6), Zona("academia", 3), Zona("recepcion", 4),
        )
        val hoy = LocalDate.now()
        val totales = listOf(60L, 70L, 85L, 44L, 105L, 120L, 160L)
        clubRepository.historial.value = totales.mapIndexed { indice, valor ->
            val total = valor * 880L
            val fecha = hoy.minusDays(6L - indice)
            fecha to RegistroDia(
                fecha = fecha,
                total = total,
                porZona = mapOf(
                    "pistas" to total * 58 / 100,
                    "academia" to total * 23 / 100,
                    "cafeteria" to total * 15 / 100,
                    "tienda" to total * 4 / 100,
                ),
            )
        }.toMap()
    }

    private fun capturar(nombre: String) {
        composeRule.waitForIdle()
        Thread.sleep(PAUSA_ANIMACIONES)
        val imagen: Bitmap = instrumentacion.uiAutomation.takeScreenshot()
        val carpeta = File(contexto.filesDir, "capturas").apply { mkdirs() }
        File(carpeta, "$nombre.png").outputStream().use { imagen.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue(File(carpeta, "$nombre.png").exists())
    }

    @Test
    fun capturar_las_pantallas_del_juego() {
        // Como MainActivity: con enableEdgeToEdge los iconos de la barra de estado son oscuros
        // sobre el tema claro. HiltTestActivity no lo llama y saldrían blancos, casi invisibles.
        composeRule.runOnUiThread { composeRule.activity.enableEdgeToEdge() }
        composeRule.setContent {
            ClubPadelTheme(oscuro = false) { ClubPadelApp() }
        }
        capturar("inicio")

        composeRule.onNodeWithText(texto(R.string.inicio_entrar_al_club)).performClick()
        composeRule.onNodeWithContentDescription(contexto.getString(R.string.zona_descripcion_accesible, texto(R.string.zona_pistas), NIVEL_PISTAS)).performClick()
        capturar("club")
        composeRule.onNodeWithContentDescription(texto(R.string.panel_cerrar)).performClick()
        composeRule.onNodeWithText(texto(R.string.club_volver_inicio)).performClick()

        composeRule.onNodeWithText(texto(R.string.nav_estadisticas)).performClick()
        capturar("estadisticas")
        composeRule.onNodeWithText(texto(R.string.estadisticas_ver_ranking)).performClick()
        capturar("ranking")
        composeRule.onNodeWithContentDescription(texto(R.string.detalle_volver)).performClick()

        composeRule.onNodeWithText(texto(R.string.nav_perfil)).performClick()
        capturar("perfil")

        // HU-19: sin red sale el aviso y recoger explica que hace falta conexión.
        composeRule.onNodeWithText(texto(R.string.nav_inicio)).performClick()
        conexion.conectado.value = false
        composeRule.onNodeWithText(texto(R.string.sin_conexion_aviso)).assertExists()
        composeRule.onNodeWithText(texto(R.string.caja_recoger), substring = true).performClick()
        capturar("sin_conexion")
        composeRule.onNodeWithText(texto(R.string.error_sin_conexion)).assertExists()
    }

    private companion object {
        const val PAUSA_ANIMACIONES = 1_200L
        const val NIVEL_PISTAS = 5
    }
}
