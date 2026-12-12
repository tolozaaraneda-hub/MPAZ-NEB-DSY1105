package com.example.proyectosemestral20.viewmodel

import com.example.proyectosemestral20.datos.remoto.PeticionRespuesta
import com.example.proyectosemestral20.datos.repositorio.ActividadRepositorio
import com.example.proyectosemestral20.datos.repositorio.AsignacionRepositorio
import com.example.proyectosemestral20.datos.repositorio.InsigniaRepositorio
import com.example.proyectosemestral20.modelo.Actividad
import com.example.proyectosemestral20.modelo.Asignacion
import com.example.proyectosemestral20.modelo.Insignia
import com.example.proyectosemestral20.modelo.Modulos
import com.example.proyectosemestral20.modelo.Pregunta
import com.example.proyectosemestral20.modelo.Resultado
import com.example.proyectosemestral20.modelo.ResumenAvance
import com.example.proyectosemestral20.util.ReglaDispatcherPrincipal
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas del ViewModel de la sesion del estudiante.
 *
 * Es la logica mas importante de la app: carga la actividad asignada, compara
 * la respuesta con la correcta, la registra en el microservicio de resultados
 * y pide una insignia a la API externa cuando el estudiante acierta.
 */
class EstudianteViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val asignacionRepositorio: AsignacionRepositorio = mockk()
    private val actividadRepositorio: ActividadRepositorio = mockk()
    private val insigniaRepositorio: InsigniaRepositorio = mockk()

    private val asignacion = Asignacion(
        id = 1,
        estudianteFicticio = "Estudiante Ficticio 1",
        actividadId = 5,
        nombreActividad = "Lectura: El zorro y la chinche",
        modulo = Modulos.LECTURA,
        curso = 2,
        dificultad = "BASICA",
        codigoTemporal = "1234",
        estado = "EN_DESARROLLO",
        intentosPermitidos = 3,
        intentosUsados = 0
    )

    private val actividad = Actividad(
        id = 5,
        nombre = "Lectura: El zorro y la chinche",
        modulo = Modulos.LECTURA,
        cursoRecomendado = 2,
        contenido = "Un pequeno zorro caminaba por el bosque...",
        preguntas = listOf(
            Pregunta(
                id = 10,
                enunciado = "Donde se encontraba la chinche brillante?",
                alternativas = listOf("En un rio", "Sobre una hoja"),
                respuestaCorrecta = "Sobre una hoja",
                retroalimentacion = "La respuesta aparece en la segunda linea."
            ),
            Pregunta(
                id = 11,
                enunciado = "Como le respondio la chinche al zorro?",
                alternativas = listOf("Gritando", "Cantando"),
                respuestaCorrecta = "Cantando",
                retroalimentacion = "Fijate en la ultima parte del texto."
            )
        )
    )

    private val resumen = ResumenAvance(
        asignacionId = 1,
        estudianteFicticio = "Estudiante Ficticio 1",
        totalRespuestas = 1,
        aciertos = 1,
        errores = 0
    )

    private lateinit var modelo: EstudianteViewModel

    @Before
    fun prepararSesionCargada() {
        coEvery { asignacionRepositorio.buscarPorCodigo("1234") } returns Result.success(asignacion)
        coEvery { actividadRepositorio.obtener(5) } returns Result.success(actividad)
        coEvery { asignacionRepositorio.obtenerResumen(1) } returns Result.success(resumen)

        modelo = EstudianteViewModel(
            asignacionRepositorio,
            actividadRepositorio,
            insigniaRepositorio
        )
    }

    @Test
    fun `cargarSesion trae la asignacion y su actividad`() = runTest {
        modelo.cargarSesion("1234")

        val estado = modelo.estado.value
        assertFalse(estado.cargando)
        assertEquals("Estudiante Ficticio 1", estado.asignacion?.estudianteFicticio)
        assertEquals(2, estado.totalPreguntas)
        assertEquals("Donde se encontraba la chinche brillante?", estado.preguntaActual?.enunciado)
        assertEquals(3, estado.intentosRestantes)
    }

    @Test
    fun `cargarSesion con un codigo invalido deja el mensaje de error`() = runTest {
        coEvery { asignacionRepositorio.buscarPorCodigo("0000") } returns
                Result.failure(IOException("Failed to connect"))

        modelo.cargarSesion("0000")

        assertFalse(modelo.estado.value.cargando)
        assertTrue(modelo.estado.value.mensajeError.orEmpty().contains("conexion"))
    }

    @Test
    fun `una respuesta correcta registra el resultado y entrega una insignia`() = runTest {
        val peticion = slot<PeticionRespuesta>()
        coEvery { asignacionRepositorio.registrarRespuesta(capture(peticion)) } returns
                Result.success(Resultado(id = 1, asignacionId = 1, correcta = true, numeroIntento = 1))
        coEvery { insigniaRepositorio.ganarInsignia(any()) } returns
                Result.success(Insignia(numero = 25, nombre = "Pikachu"))

        modelo.cargarSesion("1234")
        modelo.seleccionarAlternativa("Sobre una hoja")
        modelo.enviarRespuesta(esNumerica = false)

        val estado = modelo.estado.value
        assertTrue(estado.ultimaCorrecta)
        assertTrue(estado.mensajeFeedback.orEmpty().startsWith("Muy bien"))
        assertEquals("Pikachu", estado.insigniaGanada?.nombre)
        assertTrue(peticion.captured.correcta)
        assertEquals(1L, peticion.captured.asignacionId)
    }

    @Test
    fun `una respuesta incorrecta invita a intentar de nuevo y no pide insignia`() = runTest {
        coEvery { asignacionRepositorio.registrarRespuesta(any()) } returns
                Result.success(Resultado(id = 2, asignacionId = 1, correcta = false, numeroIntento = 1))

        modelo.cargarSesion("1234")
        modelo.seleccionarAlternativa("En un rio")
        modelo.enviarRespuesta(esNumerica = false)

        val estado = modelo.estado.value
        assertFalse(estado.ultimaCorrecta)
        assertTrue(estado.mensajeFeedback.orEmpty().startsWith("Intentalo otra vez"))
        assertNull(estado.insigniaGanada)
        coVerify(exactly = 0) { insigniaRepositorio.ganarInsignia(any()) }
    }

    @Test
    fun `cada respuesta enviada descuenta un intento`() = runTest {
        coEvery { asignacionRepositorio.registrarRespuesta(any()) } returns
                Result.success(Resultado(id = 3, asignacionId = 1, correcta = false, numeroIntento = 1))

        modelo.cargarSesion("1234")
        modelo.seleccionarAlternativa("En un rio")
        modelo.enviarRespuesta(esNumerica = false)

        assertEquals(2, modelo.estado.value.intentosRestantes)
    }

    @Test
    fun `no se puede enviar una alternativa vacia`() = runTest {
        modelo.cargarSesion("1234")
        modelo.enviarRespuesta(esNumerica = false)

        assertEquals("Selecciona una alternativa antes de enviar", modelo.estado.value.errorRespuesta)
        coVerify(exactly = 0) { asignacionRepositorio.registrarRespuesta(any()) }
    }

    @Test
    fun `en matematica la respuesta tiene que ser un numero entero`() = runTest {
        modelo.cargarSesion("1234")
        modelo.escribirRespuesta("ocho")
        modelo.enviarRespuesta(esNumerica = true)

        assertEquals("Solo se permiten numeros enteros", modelo.estado.value.errorRespuesta)
        coVerify(exactly = 0) { asignacionRepositorio.registrarRespuesta(any()) }
    }

    @Test
    fun `cuando se agotan los intentos no se aceptan mas respuestas`() = runTest {
        coEvery { asignacionRepositorio.buscarPorCodigo("1234") } returns
                Result.success(asignacion.copy(intentosUsados = 3))

        modelo.cargarSesion("1234")
        modelo.seleccionarAlternativa("Sobre una hoja")
        modelo.enviarRespuesta(esNumerica = false)

        assertTrue(modelo.estado.value.sinIntentos)
        assertEquals(
            "Ya usaste todos los intentos de esta actividad",
            modelo.estado.value.errorRespuesta
        )
        coVerify(exactly = 0) { asignacionRepositorio.registrarRespuesta(any()) }
    }

    @Test
    fun `siguientePregunta avanza y limpia la respuesta anterior`() = runTest {
        coEvery { asignacionRepositorio.registrarRespuesta(any()) } returns
                Result.success(Resultado(id = 4, asignacionId = 1, correcta = false, numeroIntento = 1))

        modelo.cargarSesion("1234")
        modelo.seleccionarAlternativa("En un rio")
        modelo.enviarRespuesta(esNumerica = false)
        modelo.siguientePregunta()

        val estado = modelo.estado.value
        assertEquals(1, estado.indicePregunta)
        assertEquals("Como le respondio la chinche al zorro?", estado.preguntaActual?.enunciado)
        assertEquals("", estado.respuesta)
        assertNull(estado.mensajeFeedback)
    }

    @Test
    fun `en la ultima pregunta ya no hay siguiente`() = runTest {
        modelo.cargarSesion("1234")
        modelo.siguientePregunta()

        assertFalse(modelo.estado.value.hayPreguntaSiguiente)
    }

    @Test
    fun `el progreso avanza junto con las preguntas`() = runTest {
        modelo.cargarSesion("1234")
        assertEquals(0.5f, modelo.estado.value.progreso, 0.01f)

        modelo.siguientePregunta()
        assertEquals(1.0f, modelo.estado.value.progreso, 0.01f)
    }

    @Test
    fun `finalizarSesion marca la asignacion como finalizada en el microservicio`() = runTest {
        coEvery { asignacionRepositorio.cambiarEstado(1, "FINALIZADA") } returns
                Result.success(asignacion.copy(estado = "FINALIZADA"))

        modelo.cargarSesion("1234")
        modelo.finalizarSesion()

        assertTrue(modelo.estado.value.sesionFinalizada)
        assertEquals("FINALIZADA", modelo.estado.value.asignacion?.estado)
        coVerify(exactly = 1) { asignacionRepositorio.cambiarEstado(1, "FINALIZADA") }
    }

    @Test
    fun `si falla el cierre de la sesion se avisa y no se marca como finalizada`() = runTest {
        coEvery { asignacionRepositorio.cambiarEstado(1, "FINALIZADA") } returns
                Result.failure(IOException("Failed to connect"))

        modelo.cargarSesion("1234")
        modelo.finalizarSesion()

        assertFalse(modelo.estado.value.sesionFinalizada)
        assertNotNull(modelo.estado.value.mensajeError)
    }

    @Test
    fun `ocultarInsignia y limpiarMensajeError limpian el estado de la pantalla`() = runTest {
        coEvery { asignacionRepositorio.registrarRespuesta(any()) } returns
                Result.success(Resultado(id = 5, asignacionId = 1, correcta = true, numeroIntento = 1))
        coEvery { insigniaRepositorio.ganarInsignia(any()) } returns
                Result.success(Insignia(numero = 1, nombre = "Bulbasaur"))

        modelo.cargarSesion("1234")
        modelo.seleccionarAlternativa("Sobre una hoja")
        modelo.enviarRespuesta(esNumerica = false)
        modelo.ocultarInsignia()
        modelo.limpiarMensajeError()

        assertNull(modelo.estado.value.insigniaGanada)
        assertNull(modelo.estado.value.mensajeError)
    }

    @Test
    fun `si la API externa falla la actividad sigue funcionando`() = runTest {
        coEvery { asignacionRepositorio.registrarRespuesta(any()) } returns
                Result.success(Resultado(id = 6, asignacionId = 1, correcta = true, numeroIntento = 1))
        coEvery { insigniaRepositorio.ganarInsignia(any()) } returns
                Result.failure(IOException("PokeAPI no responde"))

        modelo.cargarSesion("1234")
        modelo.seleccionarAlternativa("Sobre una hoja")
        modelo.enviarRespuesta(esNumerica = false)

        assertNull(modelo.estado.value.insigniaGanada)
        assertTrue(modelo.estado.value.ultimaCorrecta)
        assertNull(modelo.estado.value.mensajeError)
    }
}
