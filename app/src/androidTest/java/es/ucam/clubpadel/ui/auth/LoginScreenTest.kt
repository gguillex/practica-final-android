package es.ucam.clubpadel.ui.auth

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** TT-15: test de interfaz del login sobre la pantalla sin estado. */
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext

    private fun texto(@StringRes id: Int): String = contexto.getString(id)

    private val envios = mutableListOf<Pair<String, String>>()
    private var irARegistro = 0

    private fun mostrar(estado: AuthUiState = AuthUiState()) {
        composeRule.setContent {
            ClubPadelTheme {
                LoginScreen(
                    uiState = estado,
                    onEntrarClick = { email, contrasena -> envios += email to contrasena },
                    onIrARegistroClick = { irARegistro++ },
                )
            }
        }
    }

    @Test
    fun entrar_envia_el_email_y_la_contrasena_escritos() {
        mostrar()

        composeRule.onNodeWithText(texto(R.string.campo_email)).performTextInput("ana@club.es")
        composeRule.onNodeWithText(texto(R.string.campo_contrasena)).performTextInput("secreta")
        composeRule.onNodeWithText(texto(R.string.login_boton)).performClick()

        assertEquals(listOf("ana@club.es" to "secreta"), envios)
    }

    @Test
    fun con_credenciales_erroneas_se_ve_el_mensaje_y_se_puede_ir_al_registro() {
        mostrar(AuthUiState(error = R.string.error_credenciales))

        composeRule.onNodeWithText(texto(R.string.error_credenciales)).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.login_ir_a_registro)).performClick()

        assertEquals(1, irARegistro)
    }
}
