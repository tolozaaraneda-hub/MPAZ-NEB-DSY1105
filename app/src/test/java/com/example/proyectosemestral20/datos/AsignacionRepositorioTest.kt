package com.example.proyectosemestral20.datos

import com.example.proyectosemestral20.datos.local.DaoLocal
import com.example.proyectosemestral20.datos.remoto.ApiResultados
import com.example.proyectosemestral20.datos.remoto.PeticionAsignacion
import com.example.proyectosemestral20.datos.remoto.PeticionObservacion
import com.example.proyectosemestral20.datos.remoto.PeticionRespuesta
import com.example.proyectosemestral20.datos.repositorio.AsignacionRepositorio
import com.example.proyectosemestral20.modelo.Asignacion
import com.example.proyectosemestral20.modelo.Resultado
import com.example.proyectosemestral20.modelo.ResumenAvance
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

/**
 * Pruebas del repositorio de asignaciones y resultados.
 *
 * Este repositorio combina la persistencia remota (microservicio) con la base
 * local, por eso se mockean las dos dependencias: la interfaz de Retrofit y el
 * DAO de SQLite.
 */
class AsignacionRepositorioTest {

    private val api: ApiResultados = mockk()
    private val dao: DaoLocal = mockk()
    private val repositorio = AsignacionRepositorio(api, dao)

    private val asignacion = Asignacion(
        id = 1,
        estudianteFicticio = "Estudiante Ficticio 1",
        actividadId = 5,
        nombreActividad = "Lectura: El zorro y la chinche",
        codigoTemporal = "1234",
        estado = "PENDIENTE",
        intentosPermitidos = 3
    )

    @Test
    fun `listar devuelve las asignaciones del microservicio`() = runTest {
        coEvery { api.listarAsignaciones() } returns listOf(asignacion)

        val resultado = repositorio.listar()

        assertTrue(resultado.isSuccess)
        assertEquals(1, resultado.getOrNull()?.size)
    }

    @Test
    fun `buscarPorCodigo guarda el codigo y el estudiante en la base local`() = runTest {
        coEvery { api.obtenerPorCodigo("1234") } returns asignacion
        every { dao.guardarDatoSesion(any(), any()) } just Runs

        val resultado = repositorio.buscarPorCodigo("1234")

        assertTrue(resultado.isSuccess)
        verify { dao.guardarDatoSesion(DaoLocal.CLAVE_ULTIMO_CODIGO, "1234") }
        verify { dao.guardarDatoSesion(DaoLocal.CLAVE_ULTIMO_ESTUDIANTE, "Estudiante Ficticio 1") }
    }

    @Test
    fun `buscarPorCodigo con codigo invalido devuelve failure y no guarda nada`() = runTest {
        val cuerpo = "{\"mensaje\":\"no valido\"}".toResponseBody("application/json".toMediaType())
        coEvery { api.obtenerPorCodigo("0000") } throws
                retrofit2.HttpException(Response.error<Asignacion>(404, cuerpo))

        val resultado = repositorio.buscarPorCodigo("0000")

        assertTrue(resultado.isFailure)
        verify(exactly = 0) { dao.guardarDatoSesion(any(), any()) }
    }

    @Test
    fun `crear envia la peticion de asignacion y devuelve el codigo generado`() = runTest {
        val peticion = PeticionAsignacion(
            estudianteFicticio = "Estudiante Ficticio 1",
            actividadId = 5,
            nombreActividad = "Lectura: El zorro y la chinche",
            modulo = "LECTURA",
            curso = 2,
            dificultad = "BASICA",
            asistenteResponsable = "Asistente de prueba",
            intentosPermitidos = 3
        )
        coEvery { api.crearAsignacion(peticion) } returns asignacion

        val resultado = repositorio.crear(peticion)

        assertEquals("1234", resultado.getOrNull()?.codigoTemporal)
        coVerify { api.crearAsignacion(peticion) }
    }

    @Test
    fun `guardarObservacion envia la observacion dentro del cuerpo`() = runTest {
        val texto = "Necesita apoyo en vocabulario"
        coEvery {
            api.guardarObservacion(1, PeticionObservacion(texto))
        } returns asignacion.copy(observacionPedagogica = texto)

        val resultado = repositorio.guardarObservacion(1, texto)

        assertEquals(texto, resultado.getOrNull()?.observacionPedagogica)
    }

    @Test
    fun `cambiarEstado finaliza la asignacion`() = runTest {
        coEvery {
            api.cambiarEstadoAsignacion(1, "FINALIZADA")
        } returns asignacion.copy(estado = "FINALIZADA")

        val resultado = repositorio.cambiarEstado(1, "FINALIZADA")

        assertEquals("FINALIZADA", resultado.getOrNull()?.estado)
    }

    @Test
    fun `eliminar devuelve failure cuando el microservicio responde con error`() = runTest {
        val cuerpo = "".toResponseBody("application/json".toMediaType())
        coEvery { api.eliminarAsignacion(7) } returns Response.error(500, cuerpo)

        val resultado = repositorio.eliminar(7)

        assertTrue(resultado.isFailure)
    }

    @Test
    fun `eliminar es exitoso cuando el microservicio confirma el borrado`() = runTest {
        coEvery { api.eliminarAsignacion(1) } returns Response.success(Unit)

        assertTrue(repositorio.eliminar(1).isSuccess)
    }

    @Test
    fun `registrarRespuesta devuelve el resultado guardado con su numero de intento`() = runTest {
        val peticion = PeticionRespuesta(
            asignacionId = 1,
            preguntaId = 10,
            enunciado = "Donde se encontraba la chinche brillante?",
            respuestaEntregada = "Sobre una hoja",
            correcta = true
        )
        coEvery { api.registrarRespuesta(peticion) } returns Resultado(
            id = 1,
            asignacionId = 1,
            correcta = true,
            numeroIntento = 1
        )

        val resultado = repositorio.registrarRespuesta(peticion)

        assertEquals(1, resultado.getOrNull()?.numeroIntento)
        assertTrue(resultado.getOrNull()?.correcta == true)
    }

    @Test
    fun `registrarRespuesta sin conexion devuelve failure`() = runTest {
        val peticion = PeticionRespuesta(1, 10, "enunciado", "8", true)
        coEvery { api.registrarRespuesta(peticion) } throws IOException("Failed to connect")

        assertTrue(repositorio.registrarRespuesta(peticion).isFailure)
    }

    @Test
    fun `listarResultados devuelve el historial de la asignacion`() = runTest {
        coEvery { api.listarResultados(1) } returns listOf(
            Resultado(id = 1, asignacionId = 1, numeroIntento = 1),
            Resultado(id = 2, asignacionId = 1, numeroIntento = 2)
        )

        assertEquals(2, repositorio.listarResultados(1).getOrNull()?.size)
    }

    @Test
    fun `obtenerResumen devuelve aciertos y errores`() = runTest {
        coEvery { api.obtenerResumen(1) } returns ResumenAvance(
            asignacionId = 1,
            totalRespuestas = 5,
            aciertos = 3,
            errores = 2
        )

        val resumen = repositorio.obtenerResumen(1).getOrNull()

        assertEquals(3L, resumen?.aciertos)
        assertEquals(2L, resumen?.errores)
    }

    @Test
    fun `el ultimo codigo y estudiante se leen de la base local`() {
        every { dao.leerDatoSesion(DaoLocal.CLAVE_ULTIMO_CODIGO) } returns "4321"
        every { dao.leerDatoSesion(DaoLocal.CLAVE_ULTIMO_ESTUDIANTE) } returns "Estudiante Ficticio 2"

        assertEquals("4321", repositorio.ultimoCodigoGuardado())
        assertEquals("Estudiante Ficticio 2", repositorio.ultimoEstudianteGuardado())
    }

    @Test
    fun `si la base local esta vacia el ultimo codigo es un texto vacio`() {
        every { dao.leerDatoSesion(DaoLocal.CLAVE_ULTIMO_CODIGO) } returns null

        assertEquals("", repositorio.ultimoCodigoGuardado())
    }
}
