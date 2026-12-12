package com.example.proyectosemestral20.dominio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de las validaciones de los formularios.
 *
 * Se prueban aqui porque Validaciones no depende de Android: es la logica que
 * decide si un formulario se puede enviar, y es la misma que usan la pantalla
 * de ingreso, el panel de la asistente y el panel del docente.
 */
class ValidacionesTest {

    // Codigo temporal de la sesion del estudiante

    @Test
    fun `codigo de cuatro digitos es valido`() {
        assertNull(Validaciones.validarCodigoTemporal("1234"))
    }

    @Test
    fun `codigo vacio avisa que falta escribirlo`() {
        val error = Validaciones.validarCodigoTemporal("")
        assertNotNull(error)
        assertTrue(error!!.contains("codigo"))
    }

    @Test
    fun `codigo con letras no es valido`() {
        assertEquals("El codigo solo puede tener numeros", Validaciones.validarCodigoTemporal("12a4"))
    }

    @Test
    fun `codigo de largo distinto a cuatro no es valido`() {
        assertNotNull(Validaciones.validarCodigoTemporal("123"))
        assertNotNull(Validaciones.validarCodigoTemporal("12345"))
    }

    @Test
    fun `codigo con espacios alrededor se acepta`() {
        assertNull(Validaciones.validarCodigoTemporal("  1234  "))
    }

    // Respuesta numerica del modulo de Matematica

    @Test
    fun `respuesta numerica entera es valida`() {
        assertNull(Validaciones.validarRespuestaNumerica("45"))
    }

    @Test
    fun `respuesta numerica vacia no es valida`() {
        assertEquals("Escribe tu resultado", Validaciones.validarRespuestaNumerica("  "))
    }

    @Test
    fun `respuesta con coma o texto no es valida`() {
        assertNotNull(Validaciones.validarRespuestaNumerica("4,5"))
        assertNotNull(Validaciones.validarRespuestaNumerica("ocho"))
    }

    @Test
    fun `respuesta negativa no es valida`() {
        assertEquals("El resultado no puede ser negativo", Validaciones.validarRespuestaNumerica("-3"))
    }

    // Nombre de la actividad del formulario del docente

    @Test
    fun `nombre de actividad con largo correcto es valido`() {
        assertNull(Validaciones.validarNombreActividad("Lectura: El zorro y la chinche"))
    }

    @Test
    fun `nombre de actividad vacio no es valido`() {
        assertEquals("El nombre es obligatorio", Validaciones.validarNombreActividad("   "))
    }

    @Test
    fun `nombre de actividad muy corto no es valido`() {
        assertNotNull(Validaciones.validarNombreActividad("Hola"))
    }

    @Test
    fun `nombre de actividad muy largo no es valido`() {
        assertNotNull(Validaciones.validarNombreActividad("a".repeat(121)))
    }

    // Curso: el MVP solo cubre de 1 a 4 basico

    @Test
    fun `cursos de uno a cuatro son validos`() {
        (1..4).forEach { curso ->
            assertNull("El curso $curso deberia ser valido", Validaciones.validarCurso(curso.toString()))
        }
    }

    @Test
    fun `curso fuera del rango del MVP no es valido`() {
        assertEquals("El MVP solo cubre de 1 a 4 basico", Validaciones.validarCurso("5"))
        assertEquals("El MVP solo cubre de 1 a 4 basico", Validaciones.validarCurso("0"))
    }

    @Test
    fun `curso vacio o no numerico no es valido`() {
        assertEquals("Indica el curso", Validaciones.validarCurso(""))
        assertEquals("El curso debe ser un numero", Validaciones.validarCurso("dos"))
    }

    // Intentos permitidos

    @Test
    fun `intentos entre uno y diez son validos`() {
        assertNull(Validaciones.validarIntentos("1"))
        assertNull(Validaciones.validarIntentos("10"))
    }

    @Test
    fun `intentos fuera de rango no son validos`() {
        assertEquals("Debe permitir al menos un intento", Validaciones.validarIntentos("0"))
        assertEquals("El maximo es 10 intentos", Validaciones.validarIntentos("11"))
    }

    @Test
    fun `intentos vacios o no numericos no son validos`() {
        assertEquals("Indica los intentos permitidos", Validaciones.validarIntentos(" "))
        assertEquals("Los intentos deben ser un numero", Validaciones.validarIntentos("tres"))
    }

    // Estudiante ficticio y observacion pedagogica

    @Test
    fun `nombre de estudiante de tres o mas caracteres es valido`() {
        assertNull(Validaciones.validarNombreEstudiante("Ana"))
    }

    @Test
    fun `nombre de estudiante vacio o muy corto no es valido`() {
        assertEquals("Indica el estudiante ficticio", Validaciones.validarNombreEstudiante(""))
        assertNotNull(Validaciones.validarNombreEstudiante("Jo"))
    }

    @Test
    fun `observacion de hasta cuatrocientos caracteres es valida`() {
        assertNull(Validaciones.validarObservacion("a".repeat(400)))
    }

    @Test
    fun `observacion de mas de cuatrocientos caracteres no es valida`() {
        assertNotNull(Validaciones.validarObservacion("a".repeat(401)))
    }

    // Comparacion de la respuesta del estudiante

    @Test
    fun `la respuesta correcta no distingue mayusculas ni espacios`() {
        assertTrue(Validaciones.esRespuestaCorrecta(" sobre una HOJA ", "Sobre una hoja"))
    }

    @Test
    fun `una respuesta distinta se marca como incorrecta`() {
        assertFalse(Validaciones.esRespuestaCorrecta("En un rio", "Sobre una hoja"))
    }

    // Validacion del formulario completo

    @Test
    fun `el formulario es valido cuando no hay errores`() {
        assertTrue(Validaciones.formularioValido(null, null, null))
    }

    @Test
    fun `el formulario no es valido si algun campo tiene error`() {
        assertFalse(Validaciones.formularioValido(null, "El nombre es obligatorio", null))
    }
}
