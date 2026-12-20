package es.ucam.clubpadel.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

/**
 * Criterio de aceptación de TT-06: Hilt inyecta `FirebaseAuth` (y `FirebaseFirestore`).
 *
 * Se ejecuta en el emulador con `./gradlew connectedDebugAndroidTest`.
 * Los nombres de los tests instrumentados no llevan espacios: Android anterior a la API 30
 * no los admite en el bytecode.
 */
@HiltAndroidTest
class FirebaseModuleTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var firebaseAuth: FirebaseAuth

    @Inject
    lateinit var firestore: FirebaseFirestore

    @Before
    fun inyectar() {
        hiltRule.inject()
    }

    @Test
    fun hilt_inyecta_la_instancia_unica_de_firebaseAuth() {
        assertSame(FirebaseAuth.getInstance(), firebaseAuth)
    }

    @Test
    fun hilt_inyecta_la_instancia_unica_de_firestore() {
        assertSame(FirebaseFirestore.getInstance(), firestore)
    }
}
