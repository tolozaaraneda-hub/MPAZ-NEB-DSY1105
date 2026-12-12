package com.example.proyectosemestral20.viewmodel

import com.example.proyectosemestral20.datos.repositorio.ActividadRepositorio
import com.example.proyectosemestral20.modelo.Actividad
import com.example.proyectosemestral20.modelo.Dificultades
import com.example.proyectosemestral20.modelo.EstadosActividad
import com.example.proyectosemestral20.modelo.Modulos
import com.example.proyectosemestral20.modelo.Pregunta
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
 * Pruebas del ViewModel del panel del docente.
 *
 * Es el CRUD completo del catalogo: aqui se prueba que el formulario valide
 * antes de enviar, que se use POST para crear y PUT para editar, y que el
 * cambio de estado y el borrado lleguen al microservicio.
 */
class DocenteViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val repositorio: ActividadRepositorio = mockk()

    private val actividad = Actividad(
        id = 1,
        nombre = "Lectura: El zorro y la chinche",
        modulo = Modulos.LECTURA,
        cursoRecomendado = 2,
        contenido = "Un pequeno zorro caminaba por el bosque...",
        objetivoPedagogico = "Identificar informacion explicita.",
        dificultad = Dificultades.BASICA,
        instrucciones = "Lee el texto y responde.",
        intentosPermitidos = 3,
        estado = EstadosActividad.DISPONIBLE,
        preguntas = listOf(
            Pregunta(
                id = 10,
                enunciado = "Donde se encontraba la chinche brillante?",
                alternativas = listOf("En un rio", "Sobre una hoja"),
                respuestaCorrecta = "Sobre una hoja"
            )
        )
    )

    private lateinit var modelo: DocenteViewModel

    @Before
    fun prepararModelo() {
        coEvery { repositorio.filtrar(any(), any(), any()) } returns Result.success(listOf(actividad))
        modelo = DocenteViewModel(repositorio)
    }

    private fun completarFormularioValido() {
        modelo.abrirFormularioNuevo()
        modelo.escribirNombre("Matematica: Sumas con reserva")
        modelo.cambiarModulo(Modulos.MATEMATICA)
        modelo.cambiarDificultad(Dificultades.INTERMEDIA)
        modelo.escribirCurso("3")
        modelo.escribirIntentos("4")
        modelo.escribirContenido("Resuelve las sumas reservando al pasar de diez.")
        modelo.escribirObjetivo("Aplicar la suma con reserva.")
        modelo.escribirInstrucciones("Ordena los numeros uno debajo del otro.")
    }

    @Test
    fun `cargarCatalogo trae las actividades del microservicio`() = runTest {
        modelo.cargarCatalogo()

        assertFalse(modelo.estado.value.cargando)
        assertEquals(1, modelo.estado.value.actividades.size)
    }

    @Test
    fun `si el microservicio esta apagado se avisa el puerto que falta`() = runTest {
        coEvery { repositorio.filtrar(any(), any(), any()) } returns
                Result.failure(IOException("Failed to connect"))

        modelo.cargarCatalogo()

        assertTrue(modelo.estado.value.mensajeError.orEmpty().contains("8081"))
    }

    @Test
    fun `el filtro por modulo viaja como parametro al microservicio`() = runTest {
        modelo.cambiarFiltroModulo(Modulos.MATEMATICA)

        assertEquals(Modulos.MATEMATICA, modelo.estado.value.moduloFiltro)
        coVerify { repositorio.filtrar(Modulos.MATEMATICA, null, null) }
    }

    @Test
    fun `abrir el formulario de edicion carga los datos de la actividad`() {
        modelo.abrirFormularioEdicion(actividad)

        val formulario = modelo.estado.value.formulario
        assertNotNull(formulario)
        assertTrue(formulario!!.esEdicion)
        assertEquals("Lectura: El zorro y la chinche", formulario.nombre)
        assertEquals("2", formulario.curso)
        assertEquals("3", formulario.intentos)
        assertEquals(1, formulario.preguntas.size)
    }

    @Test
    fun `cerrarFormulario descarta lo que se estaba escribiendo`() {
        modelo.abrirFormularioNuevo()
        modelo.cerrarFormulario()

        assertNull(modelo.estado.value.formulario)
    }

    @Test
    fun `un nombre muy corto marca error y el formulario no es valido`() {
        modelo.abrirFormularioNuevo()
        modelo.escribirNombre("Hola")

        val formulario = modelo.estado.value.formulario
        assertNotNull(formulario?.errorNombre)
        assertFalse(formulario!!.valido)
    }

    @Test
    fun `un curso fuera del rango del MVP marca error`() {
        modelo.abrirFormularioNuevo()
        modelo.escribirNombre("Lectura: texto de prueba")
        modelo.escribirCurso("7")

        assertEquals(
            "El MVP solo cubre de 1 a 4 basico",
            modelo.estado.value.formulario?.errorCurso
        )
    }

    @Test
    fun `escribirCurso solo acepta un digito`() {
        modelo.abrirFormularioNuevo()
        modelo.escribirCurso("a23")

        assertEquals("2", modelo.estado.value.formulario?.curso)
    }

    @Test
    fun `agregar una pregunta con menos de dos alternativas muestra error`() {
        modelo.abrirFormularioNuevo()
        modelo.escribirEnunciado("Donde vivia el zorro?")
        modelo.escribirAlternativaA("En el bosque")
        modelo.agregarPregunta()

        assertEquals(
            "Escribe al menos dos alternativas",
            modelo.estado.value.formulario?.errorPregunta
        )
        assertEquals(0, modelo.estado.value.formulario?.preguntas?.size)
    }

    @Test
    fun `agregar una pregunta con enunciado muy corto muestra error`() {
        modelo.abrirFormularioNuevo()
        modelo.escribirEnunciado("Que")
        modelo.escribirAlternativaA("Si")
        modelo.escribirAlternativaB("No")
        modelo.agregarPregunta()

        assertTrue(
            modelo.estado.value.formulario?.errorPregunta.orEmpty().contains("enunciado")
        )
    }

    @Test
    fun `agregar una pregunta valida la suma al formulario y limpia el editor`() {
        modelo.abrirFormularioNuevo()
        modelo.escribirEnunciado("Donde vivia el zorro?")
        modelo.escribirAlternativaA("En el bosque")
        modelo.escribirAlternativaB("En la ciudad")
        modelo.cambiarIndiceCorrecta(0)
        modelo.escribirRetroalimentacion("Lee la primera linea.")
        modelo.agregarPregunta()

        val formulario = modelo.estado.value.formulario
        assertEquals(1, formulario?.preguntas?.size)
        assertEquals("En el bosque", formulario?.preguntas?.first()?.respuestaCorrecta)
        assertEquals("explicita", formulario?.preguntas?.first()?.tipo)
        assertEquals("", formulario?.enunciado)
        assertEquals("", formulario?.alternativaA)
        assertNull(formulario?.errorPregunta)
    }

    @Test
    fun `en matematica la pregunta se guarda con tipo problema`() {
        modelo.abrirFormularioNuevo()
        modelo.cambiarModulo(Modulos.MATEMATICA)
        modelo.escribirEnunciado("Cuanto es 27 mas 18?")
        modelo.escribirAlternativaA("45")
        modelo.escribirAlternativaB("43")
        modelo.agregarPregunta()

        assertEquals("problema", modelo.estado.value.formulario?.preguntas?.first()?.tipo)
    }

    @Test
    fun `si la alternativa correcta marcada no existe se avisa`() {
        modelo.abrirFormularioNuevo()
        modelo.escribirEnunciado("Donde vivia el zorro?")
        modelo.escribirAlternativaA("En el bosque")
        modelo.escribirAlternativaB("En la ciudad")
        modelo.cambiarIndiceCorrecta(2)
        modelo.agregarPregunta()

        assertTrue(
            modelo.estado.value.formulario?.errorPregunta.orEmpty().contains("correcta")
        )
    }

    @Test
    fun `quitarPregunta borra la pregunta de la posicion indicada`() {
        modelo.abrirFormularioEdicion(actividad)
        modelo.quitarPregunta(0)

        assertEquals(0, modelo.estado.value.formulario?.preguntas?.size)
    }

    @Test
    fun `quitarPregunta ignora una posicion que no existe`() {
        modelo.abrirFormularioEdicion(actividad)
        modelo.quitarPregunta(9)

        assertEquals(1, modelo.estado.value.formulario?.preguntas?.size)
    }

    @Test
    fun `guardar una actividad nueva envia un POST al microservicio`() = runTest {
        val enviada = slot<Actividad>()
        coEvery { repositorio.crear(capture(enviada)) } returns Result.success(actividad)

        completarFormularioValido()
        modelo.guardar()

        assertEquals("Matematica: Sumas con reserva", enviada.captured.nombre)
        assertEquals(Modulos.MATEMATICA, enviada.captured.modulo)
        assertEquals(3, enviada.captured.cursoRecomendado)
        assertEquals(4, enviada.captured.intentosPermitidos)
        assertEquals("Actividad creada", modelo.estado.value.mensaje)
        assertNull(modelo.estado.value.formulario)
        coVerify(exactly = 0) { repositorio.actualizar(any(), any()) }
    }

    @Test
    fun `guardar una actividad existente envia un PUT con su id`() = runTest {
        coEvery { repositorio.actualizar(1, any()) } returns Result.success(actividad)

        modelo.abrirFormularioEdicion(actividad)
        modelo.escribirNombre("Lectura: nombre corregido")
        modelo.guardar()

        assertEquals("Actividad actualizada", modelo.estado.value.mensaje)
        coVerify(exactly = 1) { repositorio.actualizar(1, any()) }
        coVerify(exactly = 0) { repositorio.crear(any()) }
    }

    @Test
    fun `guardar con el formulario incompleto no llama al microservicio`() = runTest {
        modelo.abrirFormularioNuevo()
        modelo.escribirNombre("Hola")
        modelo.guardar()

        assertNotNull(modelo.estado.value.formulario?.errorNombre)
        coVerify(exactly = 0) { repositorio.crear(any()) }
    }

    @Test
    fun `si falla el guardado el formulario queda abierto con el error`() = runTest {
        coEvery { repositorio.crear(any()) } returns Result.failure(IOException("Failed to connect"))

        completarFormularioValido()
        modelo.guardar()

        assertNotNull(modelo.estado.value.formulario)
        assertFalse(modelo.estado.value.guardando)
        assertNotNull(modelo.estado.value.mensajeError)
    }

    @Test
    fun `cambiarEstado desactiva una actividad disponible`() = runTest {
        coEvery {
            repositorio.cambiarEstado(1, EstadosActividad.DESACTIVADA)
        } returns Result.success(actividad.copy(estado = EstadosActividad.DESACTIVADA))

        modelo.cambiarEstado(actividad)

        coVerify { repositorio.cambiarEstado(1, EstadosActividad.DESACTIVADA) }
        assertTrue(modelo.estado.value.mensaje.orEmpty().contains(EstadosActividad.DESACTIVADA))
    }

    @Test
    fun `cambiarEstado activa una actividad en borrador`() = runTest {
        val borrador = actividad.copy(estado = EstadosActividad.BORRADOR)
        coEvery {
            repositorio.cambiarEstado(1, EstadosActividad.DISPONIBLE)
        } returns Result.success(borrador.copy(estado = EstadosActividad.DISPONIBLE))

        modelo.cambiarEstado(borrador)

        coVerify { repositorio.cambiarEstado(1, EstadosActividad.DISPONIBLE) }
    }

    @Test
    fun `eliminar borra la actividad y refresca el catalogo`() = runTest {
        coEvery { repositorio.eliminar(1) } returns Result.success(Unit)

        modelo.eliminar(1)

        assertEquals("Actividad eliminada", modelo.estado.value.mensaje)
        coVerify { repositorio.filtrar(any(), any(), any()) }
    }

    @Test
    fun `si falla el borrado se muestra el error`() = runTest {
        coEvery { repositorio.eliminar(1) } returns Result.failure(IOException("Failed to connect"))

        modelo.eliminar(1)

        assertNotNull(modelo.estado.value.mensajeError)
    }

    @Test
    fun `limpiarMensajes borra los avisos`() = runTest {
        coEvery { repositorio.eliminar(1) } returns Result.success(Unit)

        modelo.eliminar(1)
        modelo.limpiarMensajes()

        assertNull(modelo.estado.value.mensaje)
    }
}
