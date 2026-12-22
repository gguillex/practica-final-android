package es.ucam.clubpadel.ui.perfil

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.ContextCompat
import androidx.test.platform.app.InstrumentationRegistry
import es.ucam.clubpadel.fakes.fotoDePrueba
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * HU-22: qué pasa si se deniega el permiso, se cancela la foto o no hay app de cámara.
 *
 * En lugar de abrir el diálogo y la cámara de verdad, se da un `ActivityResultRegistry` falso que
 * responde al momento con lo que diga cada test.
 */
class CamaraEscudoTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var camara: CamaraEscudo
    private val fotos = mutableListOf<ByteArray>()
    private val pedidos = mutableListOf<String>()

    private val yaTienePermiso = ContextCompat.checkSelfPermission(
        InstrumentationRegistry.getInstrumentation().targetContext,
        Manifest.permission.CAMERA,
    ) == PackageManager.PERMISSION_GRANTED

    private fun montar(concederPermiso: Boolean = true, hayCamara: Boolean = true, foto: Bitmap? = null) {
        val registro = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(
                requestCode: Int,
                contract: ActivityResultContract<I, O>,
                input: I,
                options: ActivityOptionsCompat?,
            ) {
                when (contract) {
                    is ActivityResultContracts.RequestPermission -> {
                        pedidos += "permiso"
                        dispatchResult(requestCode, concederPermiso)
                    }
                    is ActivityResultContracts.TakePicturePreview -> {
                        pedidos += "camara"
                        if (!hayCamara) throw ActivityNotFoundException()
                        dispatchResult(requestCode, foto)
                    }
                }
            }
        }
        val propietario = object : ActivityResultRegistryOwner {
            override val activityResultRegistry = registro
        }
        composeRule.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides propietario) {
                camara = rememberCamaraEscudo(onFoto = { fotos += it })
            }
        }
    }

    private fun hacerFoto() {
        composeRule.runOnIdle { camara.hacerFoto() }
        composeRule.waitForIdle()
    }

    @Test
    fun el_permiso_no_se_pide_hasta_pulsar_el_boton() {
        montar()
        composeRule.waitForIdle()

        assertTrue(pedidos.isEmpty())
        assertNull(camara.aviso)
    }

    @Test
    fun con_permiso_y_foto_se_entrega_el_jpeg_sin_ningun_aviso() {
        montar(foto = fotoDePrueba())

        hacerFoto()

        assertEquals(1, fotos.size)
        assertNull(camara.aviso)
        assertEquals("camara", pedidos.last())
    }

    @Test
    fun si_se_cancela_la_foto_se_avisa_y_no_se_guarda_nada() {
        montar(foto = null)

        hacerFoto()

        assertTrue(fotos.isEmpty())
        assertEquals(AvisoCamara.FOTO_CANCELADA, camara.aviso)
    }

    @Test
    fun sin_app_de_camara_se_avisa_y_la_app_no_se_cierra() {
        montar(hayCamara = false)

        hacerFoto()

        assertTrue(fotos.isEmpty())
        assertEquals(AvisoCamara.SIN_APP_DE_CAMARA, camara.aviso)
    }

    @Test
    fun si_se_deniega_el_permiso_no_se_abre_la_camara_y_se_avisa() {
        // Si el móvil de pruebas ya tiene el permiso dado, la app no lo pide y no hay nada que comprobar.
        if (yaTienePermiso) return
        montar(concederPermiso = false, foto = fotoDePrueba())

        hacerFoto()

        assertEquals(listOf("permiso"), pedidos)
        assertTrue(fotos.isEmpty())
        // Android no ofrece volver a preguntar (nunca se ha preguntado de verdad): se trata como bloqueado.
        assertEquals(AvisoCamara.PERMISO_BLOQUEADO, camara.aviso)
    }
}
