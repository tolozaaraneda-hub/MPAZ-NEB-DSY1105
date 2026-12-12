package com.example.proyectosemestral20.viewmodel

import com.example.proyectosemestral20.datos.repositorio.AsignacionRepositorio
import com.example.proyectosemestral20.modelo.Asignacion
import com.example.proyectosemestral20.modelo.PerfilUsuario
import com.example.proyectosemestral20.util.ReglaDispatcherPrincipal
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

/**
 * Pruebas del ViewModel de ingreso.
 *
 * Se mockea el repositorio para probar la logica del ingreso: validacion del
 * codigo, consulta al microservicio y traduccion de los errores tecnicos a
 * mensajes que entienda la asistente de aula.
 */
class LoginViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val repositorio: AsignacionRepositorio = mockk()

    private val asignacion = Asignacion(
        id = 1,
        estudianteFicticio = "Estudiante Ficticio 1",
        actividadId = 5,
        codigoTemporal = "1234"
    )

    private fun crearModelo(ultimoCodigo: String = ""): LoginViewModel {
        every { repositorio.ultimoCodigoGuardado() } returns ultimoCodigo
        return LoginViewModel(repositorio)
    }

    @Test
    fun `al abrir la pantalla se recupera el ultimo codigo de la base local`() {
        val modelo = crearModelo(ultimoCodigo = "4321")

        assertEquals("4321", modelo.estado.value.codigo)
    }

    @Test
    fun `cambiarCodigo descarta las letras y corta en cuatro digitos`() {
        val modelo = crearModelo()

        modelo.cambiarCodigo("12ab3456")

        assertEquals("1234", modelo.estado.value.codigo)
    }

    @Test
    fun `el perfil estudiante no puede ingresar con el codigo vacio`() {
        val modelo = crearModelo()

        assertFalse(modelo.estado.value.puedeIngresar)
    }

    @Test
    fun `la asistente y el docente pueden ingresar sin codigo`() {
        val modelo = crearModelo()

        modelo.cambiarPerfil(PerfilUsuario.ASISTENTE)

        assertTrue(modelo.estado.value.puedeIngresar)
    }

    @Test
    fun `un codigo incompleto muestra error y no consulta al microservicio`() {
        val modelo = crearModelo()
        var perfilRecibido: PerfilUsuario? = null

        modelo.cambiarCodigo("12")
        modelo.ingresar { perfil -> perfilRecibido = perfil }

        assertNotNull(modelo.estado.value.errorCodigo)
        assertNull(perfilRecibido)
        coVerify(exactly = 0) { repositorio.buscarPorCodigo(any()) }
    }

    @Test
    fun `con un codigo valido se entra a la sesion del estudiante`() = runTest {
        val modelo = crearModelo()
        coEvery { repositorio.buscarPorCodigo("1234") } returns Result.success(asignacion)
        var perfilRecibido: PerfilUsuario? = null

        modelo.cambiarCodigo("1234")
        modelo.ingresar { perfil -> perfilRecibido = perfil }

        assertEquals(PerfilUsuario.ESTUDIANTE, perfilRecibido)
        assertEquals("Estudiante Ficticio 1", modelo.estado.value.asignacionEncontrada?.estudianteFicticio)
        assertFalse(modelo.estado.value.cargando)
    }

    @Test
    fun `un codigo que no existe muestra el mensaje de sesion no encontrada`() = runTest {
        val modelo = crearModelo()
        val cuerpo = "{\"mensaje\":\"no valido\"}".toResponseBody("application/json".toMediaType())
        coEvery { repositorio.buscarPorCodigo("9999") } returns
                Result.failure(HttpException(Response.error<Asignacion>(404, cuerpo)))
        var perfilRecibido: PerfilUsuario? = null

        modelo.cambiarCodigo("9999")
        modelo.ingresar { perfil -> perfilRecibido = perfil }

        assertEquals(
            "El codigo no corresponde a ninguna sesion activa",
            modelo.estado.value.mensajeError
        )
        assertNull(perfilRecibido)
    }

    @Test
    fun `si los microservicios estan apagados se avisa el problema de conexion`() = runTest {
        val modelo = crearModelo()
        coEvery { repositorio.buscarPorCodigo("1234") } returns
                Result.failure(IOException("Failed to connect to /10.0.2.2:8082"))

        modelo.cambiarCodigo("1234")
        modelo.ingresar { }

        assertTrue(modelo.estado.value.mensajeError.orEmpty().contains("microservicios"))
    }

    @Test
    fun `el perfil asistente entra sin consultar el microservicio`() {
        val modelo = crearModelo()
        var perfilRecibido: PerfilUsuario? = null

        modelo.cambiarPerfil(PerfilUsuario.ASISTENTE)
        modelo.ingresar { perfil -> perfilRecibido = perfil }

        assertEquals(PerfilUsuario.ASISTENTE, perfilRecibido)
        coVerify(exactly = 0) { repositorio.buscarPorCodigo(any()) }
    }

    @Test
    fun `limpiarMensaje borra el error de la pantalla`() = runTest {
        val modelo = crearModelo()
        coEvery { repositorio.buscarPorCodigo("1234") } returns
                Result.failure(IOException("Failed to connect"))

        modelo.cambiarCodigo("1234")
        modelo.ingresar { }
        modelo.limpiarMensaje()

        assertNull(modelo.estado.value.mensajeError)
    }

    @Test
    fun `cambiar de perfil limpia los errores anteriores`() {
        val modelo = crearModelo()

        modelo.cambiarCodigo("12")
        modelo.ingresar { }
        modelo.cambiarPerfil(PerfilUsuario.DOCENTE)

        assertNull(modelo.estado.value.errorCodigo)
        assertEquals(PerfilUsuario.DOCENTE, modelo.estado.value.perfil)
    }
}
