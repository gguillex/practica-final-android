package es.ucam.clubpadel.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.navigation.toRoute
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import es.ucam.clubpadel.HiltTestActivity
import es.ucam.clubpadel.R
import es.ucam.clubpadel.fakes.FakeAuthRepository
import es.ucam.clubpadel.fakes.FakeClubRepository
import es.ucam.clubpadel.ui.ClubPadelApp
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

/**
 * Criterios de aceptación de TT-07, HU-01, HU-02 y HU-03: se navega entre las pantallas,
 * la sesión se recuerda al abrir la app y la pila se limpia
 * tras iniciar y cerrar sesión.
 *
 * Usa un `TestNavHostController` para poder preguntar en qué destino está la app.
 * Se ejecuta en el emulador con `./gradlew connectedDebugAndroidTest`.
 */
@HiltAndroidTest
class NavegacionTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    // HiltTestActivity (solo en debug) deja que las pantallas pidan sus ViewModels a Hilt.
    // Los repositorios son los falsos de RepositoriosFalsosModule: no se toca Firebase.
    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Inject
    lateinit var authRepository: FakeAuthRepository

    @Inject
    lateinit var clubRepository: FakeClubRepository

    private lateinit var navController: TestNavHostController

    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext

    private fun texto(@StringRes id: Int): String = contexto.getString(id)

    private fun pulsar(@StringRes id: Int) {
        composeRule.onNodeWithText(texto(id)).performClick()
    }

    private fun escribir(@StringRes campo: Int, valor: String) {
        composeRule.onNodeWithText(texto(campo)).performTextInput(valor)
    }

    private fun registrarse() {
        pulsar(R.string.login_ir_a_registro)
        escribir(R.string.campo_nombre_club, "Club de prueba")
        escribir(R.string.campo_email, "nueva@club.es")
        escribir(R.string.campo_contrasena, "secreta")
        pulsar(R.string.registro_boton)
        composeRule.waitForIdle()
    }

    /** Inicia sesión desde el login con una cuenta que ya existe en el repositorio falso. */
    private fun iniciarSesion() {
        authRepository.cuentas[EMAIL] = CONTRASENA
        escribir(R.string.campo_email, EMAIL)
        escribir(R.string.campo_contrasena, CONTRASENA)
        pulsar(R.string.login_boton)
        composeRule.waitForIdle()
    }

    private inline fun <reified T : Any> estaEn(): Boolean =
        navController.currentDestination?.hasRoute<T>() == true

    private inline fun <reified T : Any> estaEnLaPila(): Boolean =
        navController.backStack.any { it.destination.hasRoute<T>() }

    @Before
    fun inyectar() {
        hiltRule.inject()
    }

    /** Se llama al principio de cada test, después de preparar los repositorios falsos. */
    private fun montarLaApp() {
        composeRule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            ClubPadelTheme {
                ClubPadelApp(navController = navController)
            }
        }
    }

    @Test
    fun la_app_empieza_en_login_sin_barra_de_navegacion() {
        montarLaApp()

        assertTrue(estaEn<Rutas.Login>())
        composeRule.onNodeWithText(texto(R.string.nav_estadisticas)).assertDoesNotExist()
    }

    @Test
    fun con_la_sesion_recordada_la_app_empieza_en_inicio() {
        // Dado que Firebase recuerda la sesión de la última vez
        authRepository.usuarioActual = "uid-$EMAIL"

        // Cuando se abre la app
        montarLaApp()

        // Entonces se entra directamente en Inicio, sin pasar por el login
        assertTrue(estaEn<Rutas.Inicio>())
        assertFalse(estaEnLaPila<Rutas.Login>())
    }

    @Test
    fun login_abre_registro_y_volver_regresa_al_login() {
        montarLaApp()

        pulsar(R.string.login_ir_a_registro)
        assertTrue(estaEn<Rutas.Registro>())

        pulsar(R.string.registro_ir_a_login)
        assertTrue(estaEn<Rutas.Login>())
    }

    @Test
    fun iniciar_sesion_lleva_a_inicio_y_saca_el_login_de_la_pila() {
        montarLaApp()

        iniciarSesion()

        assertTrue(estaEn<Rutas.Inicio>())
        assertFalse(estaEnLaPila<Rutas.Login>())
        composeRule.onNodeWithText(texto(R.string.nav_estadisticas)).assertIsDisplayed()
    }

    @Test
    fun con_la_contrasena_erronea_se_queda_en_login_con_un_error() {
        montarLaApp()
        authRepository.cuentas[EMAIL] = CONTRASENA

        escribir(R.string.campo_email, EMAIL)
        escribir(R.string.campo_contrasena, "otra-contrasena")
        pulsar(R.string.login_boton)
        composeRule.waitForIdle()

        assertTrue(estaEn<Rutas.Login>())
        composeRule.onNodeWithText(texto(R.string.error_credenciales)).assertIsDisplayed()
    }

    @Test
    fun registrarse_lleva_a_inicio_y_saca_el_registro_de_la_pila() {
        montarLaApp()

        registrarse()

        assertTrue(estaEn<Rutas.Inicio>())
        assertFalse(estaEnLaPila<Rutas.Registro>())
        assertFalse(estaEnLaPila<Rutas.Login>())
    }

    @Test
    fun registrarse_con_un_email_repetido_muestra_un_error() {
        montarLaApp()
        authRepository.cuentas["nueva@club.es"] = "otra"

        registrarse()

        assertTrue(estaEn<Rutas.Registro>())
        composeRule.onNodeWithText(texto(R.string.error_email_repetido)).assertIsDisplayed()
    }

    /**
     * En Expanded (tablet en horizontal) tocar una zona no navega: su detalle sale a la derecha
     * (HU-18). Los tests que solo tienen sentido en un ancho terminan sin hacer nada en el otro
     * (con `Assume` la actividad de Hilt no llega a cerrarse bien y el test falla).
     */
    private val esExpanded: Boolean
        get() = contexto.resources.configuration.screenWidthDp >= 840

    @Test
    fun en_expanded_tocar_una_zona_muestra_su_detalle_sin_navegar() {
        if (!esExpanded) return
        montarLaApp()
        iniciarSesion()

        composeRule.onNodeWithText(texto(R.string.zona_cafeteria)).performScrollTo().performClick()
        composeRule.waitForIdle()

        assertTrue(estaEn<Rutas.Inicio>())
        composeRule.onNodeWithText(contexto.getString(R.string.detalle_nombre_nivel, texto(R.string.zona_cafeteria), 1)).assertIsDisplayed()
    }

    @Test
    fun el_detalle_recibe_el_identificador_de_la_zona() {
        if (esExpanded) return
        montarLaApp()
        iniciarSesion()

        composeRule.onNodeWithText(texto(R.string.inicio_tus_zonas)).performScrollTo()
        pulsar(R.string.zona_pistas)

        assertTrue(estaEn<Rutas.Detalle>())
        val detalle: Rutas.Detalle = navController.currentBackStackEntry!!.toRoute()
        assertEquals("pistas", detalle.zonaId)
        composeRule.onNodeWithText(contexto.getString(R.string.panel_mejorar_por, 230L.comoMonedas())).assertIsDisplayed()

        // El botón de volver regresa a Inicio
        composeRule.onNodeWithContentDescription(texto(R.string.detalle_volver)).performClick()
        composeRule.waitForIdle()
        assertTrue(estaEn<Rutas.Inicio>())
    }

    @Test
    fun mejorar_desde_el_detalle_sube_el_nivel_y_descuenta_el_coste() {
        if (esExpanded) return
        montarLaApp()
        iniciarSesion()

        // La cafetería cuesta 92 y el club de prueba tiene 100 monedas
        composeRule.onNodeWithText(texto(R.string.inicio_tus_zonas)).performScrollTo()
        composeRule.onNodeWithText(texto(R.string.zona_cafeteria)).performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(contexto.getString(R.string.panel_mejorar_por, 92L.comoMonedas())).performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(contexto.getString(R.string.zona_nivel, 2)).assertIsDisplayed()
        assertEquals(8L, clubRepository.club.value.dinero)
        // Sin saldo para el siguiente nivel, el botón queda desactivado
        composeRule.onNodeWithText(contexto.getString(R.string.panel_mejorar_por, 105L.comoMonedas())).assertIsNotEnabled()
    }

    @Test
    fun el_club_oculta_la_barra_y_vuelve_a_inicio() {
        montarLaApp()
        iniciarSesion()

        pulsar(R.string.inicio_entrar_al_club)

        assertTrue(estaEn<Rutas.Club>())
        composeRule.onNodeWithText(texto(R.string.nav_estadisticas)).assertDoesNotExist()

        pulsar(R.string.club_volver_inicio)
        assertTrue(estaEn<Rutas.Inicio>())
    }

    @Test
    fun la_barra_navega_a_estadisticas_y_a_perfil() {
        montarLaApp()
        iniciarSesion()

        pulsar(R.string.nav_estadisticas)
        assertTrue(estaEn<Rutas.Estadisticas>())

        pulsar(R.string.nav_perfil)
        assertTrue(estaEn<Rutas.Perfil>())
        composeRule.onNodeWithText("Club de prueba").assertIsDisplayed()
        // Inicio se queda en la base de la pila: Atrás desde una pestaña vuelve a Inicio.
        assertTrue(estaEnLaPila<Rutas.Inicio>())
        assertFalse(estaEnLaPila<Rutas.Estadisticas>())
    }

    @Test
    fun el_ranking_se_abre_desde_estadisticas_y_volver_regresa() {
        montarLaApp()
        iniciarSesion()

        pulsar(R.string.nav_estadisticas)
        pulsar(R.string.estadisticas_ver_ranking)
        composeRule.waitForIdle()

        assertTrue(estaEn<Rutas.Ranking>())
        composeRule.onNodeWithText(texto(R.string.ranking_vacio)).assertIsDisplayed()

        composeRule.onNodeWithContentDescription(texto(R.string.detalle_volver)).performClick()
        composeRule.waitForIdle()
        assertTrue(estaEn<Rutas.Estadisticas>())
    }

    @Test
    fun cerrar_sesion_vuelve_al_login_y_vacia_la_pila_del_juego() {
        montarLaApp()
        iniciarSesion()

        pulsar(R.string.nav_perfil)
        pulsar(R.string.perfil_cerrar_sesion)
        // La vuelta a Login la hace un LaunchedEffect: hay que esperar a que se ejecute.
        composeRule.waitForIdle()

        assertTrue(estaEn<Rutas.Login>())
        assertFalse(estaEnLaPila<Rutas.Inicio>())
        assertFalse(estaEnLaPila<Rutas.Perfil>())
        // La sesión se ha olvidado de verdad: al reabrir la app se empezaría en Login.
        assertNull(authRepository.usuarioActual)
    }

    private companion object {
        const val EMAIL = "prueba@club.es"
        const val CONTRASENA = "secreta"
    }
}
