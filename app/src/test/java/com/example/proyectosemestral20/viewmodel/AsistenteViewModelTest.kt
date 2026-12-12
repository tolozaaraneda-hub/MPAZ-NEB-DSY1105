package com.example.proyectosemestral20.viewmodel

import com.example.proyectosemestral20.datos.remoto.PeticionAsignacion
import com.example.proyectosemestral20.datos.repositorio.ActividadRepositorio
import com.example.proyectosemestral20.datos.repositorio.AsignacionRepositorio
import com.example.proyectosemestral20.modelo.Actividad
import com.example.proyectosemestral20.modelo.Asignacion
import com.example.proyectosemestral20.modelo.Dificultades
import com.example.proyectosemestral20.modelo.EstadosActividad
import com.example.proyectosemestral20.modelo.Modulos
import com.example.proyectosemestral20.modelo.ResumenAvance
import com.example.proyectosemestral20.util.ReglaDispatcherPrincipal
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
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
 * Pruebas del ViewModel del panel de la asistente de aula.
 *
 * Cubre el filtrado del catalogo autorizado, la creacion de la asignacion con
 * su codigo temporal y el seguimiento del avance.
 */
class AsistenteViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val actividadRepositorio: ActividadRepositorio = mockk()
    private val asignacionRepositorio: AsignacionRepositorio = mockk()

    private val lectura = Actividad(
        id = 1,
        nombre = "Lectura: El zorro y la chinche",
        modulo = Modulos.LECTURA,
        cursoRecomendado = 2,
        dificultad = Dificultades.BASICA,
        estado = EstadosActividad.DISPONIBLE,
        intentosPermitidos = 3
    )

    private val matematica = Actividad(
        id = 2,
        nombre = "Matematica: Restas simples hasta 20",
        modulo = Modulos.MATEMATICA,
        cursoRecomendado = 4,
        dificultad = Dificultades.AVANZADA,
        estado = EstadosActividad.DISPONIBLE,
        intentosPermitidos = 5
    )

    private val asignacionCreada = Asignacion(
        id = 1,
        estudianteFicticio = "Estudiante Ficticio 1",
        actividadId = 1,
        nombreActividad = "Lectura: El zorro y la chinche",
        codigoTemporal = "4821",
        estado = "PENDIENTE",
        intentosPermitidos = 3
    )

    private lateinit var modelo: AsistenteViewModel

    @Before
    fun prepararModelo() {
        every { asignacionRepositorio.ultimoEstudianteGuardado() } returns ""
        coEvery { actividadRepositorio.listarDisponibles(any()) } returns
                Result.success(listOf(lectura, matematica))
        coEvery { asignacionRepositorio.listar() } returns Result.success(listOf(asignacionCreada))
        coEvery { asignacionRepositorio.obtenerResumen(any()) } returns Result.success(
            ResumenAvance(asignacionId = 1, totalRespuestas = 2, aciertos = 1, errores = 1)
        )

        modelo = AsistenteViewModel(actividadRepositorio, asignacionRepositorio)
    }

    @Test
    fun `al abrir el panel se recupera el ultimo estudiante usado`() {
        every { asignacionRepositorio.ultimoEstudianteGuardado() } returns "Estudiante Ficticio 9"

        val otroModelo = AsistenteViewModel(actividadRepositorio, asignacionRepositorio)

        assertEquals("Estudiante Ficticio 9", otroModelo.estado.value.estudiante)
    }

    @Test
    fun `cargarActividades trae solo las actividades disponibles`() = runTest {
        modelo.cargarActividades()

        assertFalse(modelo.estado.value.cargando)
        assertEquals(2, modelo.estado.value.actividades.size)
    }

    @Test
    fun `el filtro de curso se aplica sobre la lista traida`() = runTest {
        modelo.cambiarFiltroCurso(2)

        assertEquals(1, modelo.estado.value.actividades.size)
        assertEquals("Lectura: El zorro y la chinche", modelo.estado.value.actividades.first().nombre)
    }

    @Test
    fun `el filtro de dificultad deja solo las actividades de ese nivel`() = runTest {
        modelo.cambiarFiltroDificultad(Dificultades.AVANZADA)

        assertEquals(1, modelo.estado.value.actividades.size)
        assertEquals(Dificultades.AVANZADA, modelo.estado.value.actividades.first().dificultad)
    }

    @Test
    fun `el filtro de modulo viaja al microservicio`() = runTest {
        modelo.cambiarFiltroModulo(Modulos.LECTURA)

        coVerify { actividadRepositorio.listarDisponibles(Modulos.LECTURA) }
        assertEquals(Modulos.LECTURA, modelo.estado.value.moduloFiltro)
    }

    @Test
    fun `si el microservicio no responde se muestra el aviso de conexion`() = runTest {
        coEvery { actividadRepositorio.listarDisponibles(any()) } returns
                Result.failure(IOException("Failed to connect"))

        modelo.cargarActividades()

        assertTrue(modelo.estado.value.mensajeError.orEmpty().contains("microservicios"))
    }

    @Test
    fun `seleccionar una actividad copia sus intentos al formulario`() = runTest {
        modelo.cargarActividades()
        modelo.seleccionarActividad(matematica)

        assertEquals("5", modelo.estado.value.intentos)
        assertEquals(2L, modelo.estado.value.actividadSeleccionada?.id)
    }

    @Test
    fun `no se puede asignar sin elegir una actividad del catalogo`() = runTest {
        modelo.escribirEstudiante("Estudiante Ficticio 1")
        modelo.crearAsignacion()

        assertTrue(modelo.estado.value.mensajeError.orEmpty().contains("elige una actividad"))
        coVerify(exactly = 0) { asignacionRepositorio.crear(any()) }
    }

    @Test
    fun `no se puede asignar con el nombre del estudiante vacio`() = runTest {
        modelo.seleccionarActividad(lectura)
        modelo.escribirEstudiante("")
        modelo.crearAsignacion()

        assertNotNull(modelo.estado.value.errorEstudiante)
        assertFalse(modelo.estado.value.puedeAsignar)
        coVerify(exactly = 0) { asignacionRepositorio.crear(any()) }
    }

    @Test
    fun `no se puede asignar con intentos fuera de rango`() = runTest {
        modelo.seleccionarActividad(lectura)
        modelo.escribirEstudiante("Estudiante Ficticio 1")
        modelo.escribirIntentos("99")
        modelo.crearAsignacion()

        assertNotNull(modelo.estado.value.errorIntentos)
        coVerify(exactly = 0) { asignacionRepositorio.crear(any()) }
    }

    @Test
    fun `escribirIntentos descarta las letras y deja como maximo dos digitos`() {
        modelo.escribirIntentos("a1b2c3")

        assertEquals("12", modelo.estado.value.intentos)
    }

    @Test
    fun `crear la asignacion deja a la vista el codigo temporal generado`() = runTest {
        val peticion = slot<PeticionAsignacion>()
        coEvery { asignacionRepositorio.crear(capture(peticion)) } returns Result.success(asignacionCreada)

        modelo.seleccionarActividad(lectura)
        modelo.escribirEstudiante("Estudiante Ficticio 1")
        modelo.crearAsignacion()

        val estado = modelo.estado.value
        assertEquals("4821", estado.asignacionCreada?.codigoTemporal)
        assertTrue(estado.mensaje.orEmpty().contains("4821"))
        assertFalse(estado.creando)

        // La peticion se arma con los datos de la actividad elegida.
        assertEquals(1L, peticion.captured.actividadId)
        assertEquals(Modulos.LECTURA, peticion.captured.modulo)
        assertEquals(2, peticion.captured.curso)
        assertEquals(AsistenteViewModel.ASISTENTE_PRUEBA, peticion.captured.asistenteResponsable)
    }

    @Test
    fun `si falla la creacion se avisa y no queda codigo generado`() = runTest {
        coEvery { asignacionRepositorio.crear(any()) } returns
                Result.failure(IOException("Failed to connect"))

        modelo.seleccionarActividad(lectura)
        modelo.escribirEstudiante("Estudiante Ficticio 1")
        modelo.crearAsignacion()

        assertNull(modelo.estado.value.asignacionCreada)
        assertNotNull(modelo.estado.value.mensajeError)
    }

    @Test
    fun `cargarAsignaciones trae el listado con el resumen de cada una`() = runTest {
        modelo.cargarAsignaciones()

        val estado = modelo.estado.value
        assertEquals(1, estado.asignaciones.size)
        assertEquals(1L, estado.resumenes[1L]?.aciertos)
    }

    @Test
    fun `una observacion de mas de cuatrocientos caracteres no se guarda`() = runTest {
        modelo.seleccionarAsignacion(asignacionCreada)
        modelo.escribirObservacion("a".repeat(401))
        modelo.guardarObservacion()

        assertNotNull(modelo.estado.value.errorObservacion)
        coVerify(exactly = 0) { asignacionRepositorio.guardarObservacion(any(), any()) }
    }

    @Test
    fun `guardar la observacion cierra el detalle y refresca el listado`() = runTest {
        coEvery { asignacionRepositorio.guardarObservacion(1, "Avanzo en vocabulario") } returns
                Result.success(asignacionCreada.copy(observacionPedagogica = "Avanzo en vocabulario"))

        modelo.seleccionarAsignacion(asignacionCreada)
        modelo.escribirObservacion("Avanzo en vocabulario")
        modelo.guardarObservacion()

        assertNull(modelo.estado.value.asignacionEnFoco)
        assertEquals("Observacion guardada", modelo.estado.value.mensaje)
        coVerify { asignacionRepositorio.guardarObservacion(1, "Avanzo en vocabulario") }
    }

    @Test
    fun `seleccionar una asignacion carga su observacion anterior`() {
        modelo.seleccionarAsignacion(asignacionCreada.copy(observacionPedagogica = "Texto previo"))

        assertEquals("Texto previo", modelo.estado.value.observacion)
    }

    @Test
    fun `cerrarDetalle limpia la asignacion en foco`() {
        modelo.seleccionarAsignacion(asignacionCreada)
        modelo.cerrarDetalle()

        assertNull(modelo.estado.value.asignacionEnFoco)
        assertEquals("", modelo.estado.value.observacion)
    }

    @Test
    fun `finalizar una asignacion la marca como finalizada en el microservicio`() = runTest {
        coEvery { asignacionRepositorio.cambiarEstado(1, "FINALIZADA") } returns
                Result.success(asignacionCreada.copy(estado = "FINALIZADA"))

        modelo.finalizarAsignacion(1)

        assertEquals("Asignacion finalizada", modelo.estado.value.mensaje)
        coVerify { asignacionRepositorio.cambiarEstado(1, "FINALIZADA") }
    }

    @Test
    fun `eliminar una asignacion avisa y refresca el listado`() = runTest {
        coEvery { asignacionRepositorio.eliminar(1) } returns Result.success(Unit)

        modelo.eliminarAsignacion(1)

        assertEquals("Asignacion eliminada", modelo.estado.value.mensaje)
        coVerify { asignacionRepositorio.listar() }
    }

    @Test
    fun `limpiarMensajes borra los avisos de la pantalla`() = runTest {
        coEvery { asignacionRepositorio.eliminar(1) } returns Result.success(Unit)

        modelo.eliminarAsignacion(1)
        modelo.limpiarMensajes()

        assertNull(modelo.estado.value.mensaje)
        assertNull(modelo.estado.value.mensajeError)
    }
}
