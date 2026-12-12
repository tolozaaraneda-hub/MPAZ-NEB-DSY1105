package com.example.proyectosemestral20.datos

import com.example.proyectosemestral20.datos.remoto.ApiActividades
import com.example.proyectosemestral20.datos.repositorio.ActividadRepositorio
import com.example.proyectosemestral20.modelo.Actividad
import com.example.proyectosemestral20.modelo.Dificultades
import com.example.proyectosemestral20.modelo.EstadosActividad
import com.example.proyectosemestral20.modelo.Modulos
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

/**
 * Pruebas del repositorio del catalogo.
 *
 * Se mockea la interfaz de Retrofit, asi se prueba que el repositorio devuelve
 * Result.success cuando el microservicio responde bien y Result.failure cuando
 * falla, sin necesidad de levantar el servidor.
 */
class ActividadRepositorioTest {

    private val api: ApiActividades = mockk()
    private val repositorio = ActividadRepositorio(api)

    private val actividad = Actividad(
        id = 1,
        nombre = "Lectura: El zorro y la chinche",
        modulo = Modulos.LECTURA,
        cursoRecomendado = 2,
        dificultad = Dificultades.BASICA,
        estado = EstadosActividad.DISPONIBLE
    )

    @Test
    fun `listarTodas devuelve la lista del microservicio`() = runTest {
        coEvery { api.listar(null, null, null) } returns listOf(actividad)

        val resultado = repositorio.listarTodas()

        assertTrue(resultado.isSuccess)
        assertEquals(1, resultado.getOrNull()?.size)
        assertEquals("Lectura: El zorro y la chinche", resultado.getOrNull()?.first()?.nombre)
    }

    @Test
    fun `listarTodas devuelve failure cuando no hay conexion`() = runTest {
        coEvery { api.listar(null, null, null) } throws IOException("Failed to connect")

        val resultado = repositorio.listarTodas()

        assertTrue(resultado.isFailure)
        assertTrue(resultado.exceptionOrNull()?.message?.contains("Failed to connect") == true)
    }

    @Test
    fun `filtrar envia los tres parametros al microservicio`() = runTest {
        coEvery { api.listar(Modulos.LECTURA, 2, Dificultades.BASICA) } returns listOf(actividad)

        val resultado = repositorio.filtrar(Modulos.LECTURA, 2, Dificultades.BASICA)

        assertTrue(resultado.isSuccess)
        coVerify(exactly = 1) { api.listar(Modulos.LECTURA, 2, Dificultades.BASICA) }
    }

    @Test
    fun `listarDisponibles pide solo las actividades autorizadas`() = runTest {
        coEvery { api.listarDisponibles(Modulos.MATEMATICA) } returns emptyList()

        val resultado = repositorio.listarDisponibles(Modulos.MATEMATICA)

        assertTrue(resultado.isSuccess)
        assertEquals(0, resultado.getOrNull()?.size)
    }

    @Test
    fun `obtener devuelve la actividad por su id`() = runTest {
        coEvery { api.obtener(1) } returns actividad

        val resultado = repositorio.obtener(1)

        assertEquals(1L, resultado.getOrNull()?.id)
    }

    @Test
    fun `crear envia la actividad nueva y devuelve la guardada`() = runTest {
        val nueva = actividad.copy(id = 0, nombre = "Matematica: Sumas con reserva")
        coEvery { api.crear(nueva) } returns nueva.copy(id = 9)

        val resultado = repositorio.crear(nueva)

        assertEquals(9L, resultado.getOrNull()?.id)
        coVerify { api.crear(nueva) }
    }

    @Test
    fun `actualizar envia el id y los datos editados`() = runTest {
        val editada = actividad.copy(nombre = "Lectura: nombre corregido")
        coEvery { api.actualizar(1, editada) } returns editada

        val resultado = repositorio.actualizar(1, editada)

        assertEquals("Lectura: nombre corregido", resultado.getOrNull()?.nombre)
    }

    @Test
    fun `cambiarEstado manda el nuevo estado como parametro`() = runTest {
        coEvery {
            api.cambiarEstado(1, EstadosActividad.DESACTIVADA)
        } returns actividad.copy(estado = EstadosActividad.DESACTIVADA)

        val resultado = repositorio.cambiarEstado(1, EstadosActividad.DESACTIVADA)

        assertEquals(EstadosActividad.DESACTIVADA, resultado.getOrNull()?.estado)
    }

    @Test
    fun `eliminar es exitoso cuando el microservicio responde sin contenido`() = runTest {
        coEvery { api.eliminar(1) } returns Response.success(Unit)

        val resultado = repositorio.eliminar(1)

        assertTrue(resultado.isSuccess)
    }

    @Test
    fun `eliminar devuelve failure cuando el microservicio responde con error`() = runTest {
        val cuerpo = "{\"mensaje\":\"no existe\"}".toResponseBody("application/json".toMediaType())
        coEvery { api.eliminar(99) } returns Response.error(404, cuerpo)

        val resultado = repositorio.eliminar(99)

        assertTrue(resultado.isFailure)
        assertTrue(resultado.exceptionOrNull()?.message?.contains("404") == true)
    }
}
