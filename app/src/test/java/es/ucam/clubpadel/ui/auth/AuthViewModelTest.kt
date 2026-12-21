package es.ucam.clubpadel.ui.auth

import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.repository.ErrorAuth
import es.ucam.clubpadel.data.repository.ErrorClub
import es.ucam.clubpadel.fakes.FakeAuthRepository
import es.ucam.clubpadel.fakes.FakeClubRepository
import es.ucam.clubpadel.fakes.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Tests de `AuthViewModel` con repositorios falsos: no tocan Firebase. */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = FakeAuthRepository()
    private val clubRepository = FakeClubRepository()
    private val viewModel = AuthViewModel(authRepository, clubRepository)

    private val estado get() = viewModel.uiState.value

    // --- HU-01: registro ---

    @Test
    fun `registrarse con datos validos crea la cuenta y el club y entra en el juego`() = runTest {
        // Cuando me registro con un email nuevo
        viewModel.registrar("ana@club.es", "secreta", "  Club Ana  ")
        advanceUntilIdle()

        // Entonces se crea la cuenta, se crea el club con el nombre sin espacios y se navega
        assertTrue("ana@club.es" in authRepository.cuentas)
        assertEquals(listOf("Club Ana"), clubRepository.clubesCreados)
        assertTrue(estado.sesionIniciada)
        assertFalse(estado.enCurso)
        assertNull(estado.error)
    }

    @Test
    fun `mientras se registra el boton queda desactivado`() = runTest {
        viewModel.registrar("ana@club.es", "secreta", "Club Ana")

        // Antes de que termine la corrutina
        assertTrue(estado.enCurso)

        advanceUntilIdle()
        assertFalse(estado.enCurso)
    }

    @Test
    fun `con un email repetido se muestra un error y no se crea el club`() = runTest {
        // Dado un email que ya tiene cuenta
        authRepository.cuentas["ana@club.es"] = "otra"

        // Cuando me registro con él
        viewModel.registrar("ana@club.es", "secreta", "Club Ana")
        advanceUntilIdle()

        // Entonces veo el error y no se crea nada
        assertEquals(R.string.error_email_repetido, estado.error)
        assertTrue(clubRepository.clubesCreados.isEmpty())
        assertFalse(estado.sesionIniciada)
    }

    @Test
    fun `con algun campo vacio no se llama a Firebase`() = runTest {
        viewModel.registrar("ana@club.es", "secreta", "   ")
        advanceUntilIdle()

        assertEquals(R.string.error_campos_vacios, estado.error)
        assertEquals(0, authRepository.llamadasARegistrar)
    }

    @Test
    fun `un email sin arroba no es valido`() = runTest {
        viewModel.registrar("ana.club.es", "secreta", "Club Ana")
        advanceUntilIdle()

        assertEquals(R.string.error_email_no_valido, estado.error)
        assertEquals(0, authRepository.llamadasARegistrar)
    }

    @Test
    fun `una contrasena de menos de 6 caracteres no es valida`() = runTest {
        viewModel.registrar("ana@club.es", "12345", "Club Ana")
        advanceUntilIdle()

        assertEquals(R.string.error_contrasena_corta, estado.error)
    }

    @Test
    fun `un nombre de club de mas de 30 caracteres no es valido`() = runTest {
        viewModel.registrar("ana@club.es", "secreta", "x".repeat(31))
        advanceUntilIdle()

        assertEquals(R.string.error_nombre_club_largo, estado.error)
    }

    @Test
    fun `si el club no se puede crear se borra la cuenta para poder reintentar`() = runTest {
        // Dado que Firestore falla al crear el club
        clubRepository.errorAlCrear = ErrorClub.Desconocido()

        // Cuando me registro
        viewModel.registrar("ana@club.es", "secreta", "Club Ana")
        advanceUntilIdle()

        // Entonces se borra la cuenta recién creada y veo el error
        assertEquals(1, authRepository.cuentasEliminadas)
        assertFalse("ana@club.es" in authRepository.cuentas)
        assertNull(authRepository.usuarioActual)
        assertEquals(R.string.error_crear_club, estado.error)
        assertFalse(estado.sesionIniciada)
    }

    @Test
    fun `sin conexion al crear el club se avisa de la red`() = runTest {
        clubRepository.errorAlCrear = ErrorClub.SinConexion()

        viewModel.registrar("ana@club.es", "secreta", "Club Ana")
        advanceUntilIdle()

        assertEquals(R.string.error_sin_conexion, estado.error)
    }

    @Test
    fun `sin conexion al registrar se avisa de la red`() = runTest {
        authRepository.errorAlRegistrar = ErrorAuth.SinConexion()

        viewModel.registrar("ana@club.es", "secreta", "Club Ana")
        advanceUntilIdle()

        assertEquals(R.string.error_sin_conexion, estado.error)
        assertFalse(estado.enCurso)
    }

    @Test
    fun `dos pulsaciones rapidas solo registran una vez`() = runTest {
        viewModel.registrar("ana@club.es", "secreta", "Club Ana")
        viewModel.registrar("ana@club.es", "secreta", "Club Ana")
        advanceUntilIdle()

        assertEquals(1, authRepository.llamadasARegistrar)
        assertEquals(1, clubRepository.clubesCreados.size)
    }

    @Test
    fun `tras navegar se limpia el efecto para que no se repita`() = runTest {
        viewModel.registrar("ana@club.es", "secreta", "Club Ana")
        advanceUntilIdle()

        viewModel.navegacionRealizada()

        assertFalse(estado.sesionIniciada)
    }

    // --- HU-02: inicio de sesión ---

    @Test
    fun `con una cuenta existente iniciar sesion entra en el juego`() = runTest {
        // Dado que tengo cuenta
        authRepository.cuentas["ana@club.es"] = "secreta"

        // Cuando inicio sesión
        viewModel.iniciarSesion(" ana@club.es ", "secreta")
        advanceUntilIdle()

        // Entonces entro en Inicio y la sesión queda guardada
        assertTrue(estado.sesionIniciada)
        assertNull(estado.error)
        assertTrue(viewModel.haySesionIniciada)
    }

    @Test
    fun `con la contrasena erronea se muestra un error`() = runTest {
        authRepository.cuentas["ana@club.es"] = "secreta"

        viewModel.iniciarSesion("ana@club.es", "otra")
        advanceUntilIdle()

        assertEquals(R.string.error_credenciales, estado.error)
        assertFalse(estado.sesionIniciada)
        assertFalse(estado.enCurso)
        assertFalse(viewModel.haySesionIniciada)
    }

    @Test
    fun `iniciar sesion sin rellenar los campos no llama a Firebase`() = runTest {
        viewModel.iniciarSesion("", "")
        advanceUntilIdle()

        assertEquals(R.string.error_campos_vacios, estado.error)
        assertEquals(0, authRepository.llamadasAIniciarSesion)
    }

    @Test
    fun `iniciar sesion con un email mal escrito no llama a Firebase`() = runTest {
        viewModel.iniciarSesion("ana@club", "secreta")
        advanceUntilIdle()

        assertEquals(R.string.error_email_no_valido, estado.error)
        assertEquals(0, authRepository.llamadasAIniciarSesion)
    }

    @Test
    fun `demasiados intentos fallidos se explican al jugador`() = runTest {
        authRepository.errorAlIniciarSesion = ErrorAuth.DemasiadosIntentos()

        viewModel.iniciarSesion("ana@club.es", "secreta")
        advanceUntilIdle()

        assertEquals(R.string.error_demasiados_intentos, estado.error)
    }

    @Test
    fun `dos pulsaciones rapidas en entrar solo inician sesion una vez`() = runTest {
        authRepository.cuentas["ana@club.es"] = "secreta"

        viewModel.iniciarSesion("ana@club.es", "secreta")
        viewModel.iniciarSesion("ana@club.es", "secreta")
        advanceUntilIdle()

        assertEquals(1, authRepository.llamadasAIniciarSesion)
    }

    @Test
    fun `si Firebase recuerda la sesion la app sabe que hay sesion iniciada`() {
        // Dado que la última vez no se cerró sesión
        authRepository.usuarioActual = "uid-ana"

        // Entonces el ViewModel lo sabe sin hacer ninguna petición
        assertTrue(viewModel.haySesionIniciada)
    }

    @Test
    fun `sin sesion guardada la app empieza sin sesion`() {
        assertFalse(viewModel.haySesionIniciada)
    }

    // --- HU-03: cerrar sesión ---

    @Test
    fun `cerrar sesion olvida la sesion y vuelve al login`() {
        // Dado que tengo la sesión iniciada
        authRepository.usuarioActual = "uid-ana"

        // Cuando cierro sesión
        viewModel.cerrarSesion()

        // Entonces Firebase la olvida y la pantalla debe volver al login
        assertNull(authRepository.usuarioActual)
        assertFalse(viewModel.haySesionIniciada)
        assertTrue(estado.sesionCerrada)
    }

    @Test
    fun `tras volver al login se limpia el efecto de cerrar sesion`() {
        authRepository.usuarioActual = "uid-ana"
        viewModel.cerrarSesion()

        viewModel.navegacionRealizada()

        assertFalse(estado.sesionCerrada)
    }

    @Test
    fun `un nuevo intento borra el error anterior`() = runTest {
        viewModel.registrar("", "", "")
        assertEquals(R.string.error_campos_vacios, estado.error)

        viewModel.registrar("ana@club.es", "secreta", "Club Ana")
        assertNull(estado.error)
    }

    // --- HU-14: email de la cuenta en la cabecera del Perfil ---

    @Test
    fun `el perfil muestra el email de la cuenta con sesion y vacio sin sesion`() {
        assertEquals("", viewModel.emailActual)

        authRepository.usuarioActual = authRepository.uidDe("ana@club.es")

        assertEquals("ana@club.es", viewModel.emailActual)
    }
}
