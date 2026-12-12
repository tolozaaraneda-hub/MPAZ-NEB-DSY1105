package com.example.proyectosemestral20.dominio

/**
 * Validaciones de los formularios.
 * Estan en una clase aparte y sin dependencias de Android para que la logica
 * no quede acoplada a los Composables y se pueda probar con pruebas unitarias.
 */
object Validaciones {

    const val LARGO_CODIGO = 4

    /** El codigo temporal son exactamente 4 digitos. */
    fun validarCodigoTemporal(codigo: String): String? {
        val limpio = codigo.trim()
        return when {
            limpio.isEmpty() -> "Debes escribir el codigo que te entrego tu asistente"
            !limpio.all { it.isDigit() } -> "El codigo solo puede tener numeros"
            limpio.length != LARGO_CODIGO -> "El codigo tiene $LARGO_CODIGO digitos"
            else -> null
        }
    }

    /** La respuesta de matematica debe ser un numero entero. */
    fun validarRespuestaNumerica(respuesta: String): String? {
        val limpio = respuesta.trim()
        return when {
            limpio.isEmpty() -> "Escribe tu resultado"
            limpio.toIntOrNull() == null -> "Solo se permiten numeros enteros"
            limpio.toInt() < 0 -> "El resultado no puede ser negativo"
            else -> null
        }
    }

    /** Nombre de actividad del formulario del docente. */
    fun validarNombreActividad(nombre: String): String? {
        val limpio = nombre.trim()
        return when {
            limpio.isEmpty() -> "El nombre es obligatorio"
            limpio.length < 5 -> "El nombre debe tener al menos 5 caracteres"
            limpio.length > 120 -> "El nombre no puede superar los 120 caracteres"
            else -> null
        }
    }

    /** Solo se trabaja de 1 a 4 basico segun las restricciones del caso. */
    fun validarCurso(curso: String): String? {
        val numero = curso.trim().toIntOrNull()
        return when {
            curso.isBlank() -> "Indica el curso"
            numero == null -> "El curso debe ser un numero"
            numero < 1 || numero > 4 -> "El MVP solo cubre de 1 a 4 basico"
            else -> null
        }
    }

    fun validarIntentos(intentos: String): String? {
        val numero = intentos.trim().toIntOrNull()
        return when {
            intentos.isBlank() -> "Indica los intentos permitidos"
            numero == null -> "Los intentos deben ser un numero"
            numero < 1 -> "Debe permitir al menos un intento"
            numero > 10 -> "El maximo es 10 intentos"
            else -> null
        }
    }

    fun validarNombreEstudiante(nombre: String): String? {
        val limpio = nombre.trim()
        return when {
            limpio.isEmpty() -> "Indica el estudiante ficticio"
            limpio.length < 3 -> "Debe tener al menos 3 caracteres"
            else -> null
        }
    }

    fun validarObservacion(texto: String): String? {
        return if (texto.trim().length > 400) "La observacion no puede superar los 400 caracteres" else null
    }

    /**
     * Compara la respuesta del estudiante con la correcta sin distinguir
     * mayusculas ni espacios de mas.
     */
    fun esRespuestaCorrecta(entregada: String, correcta: String): Boolean {
        return entregada.trim().equals(correcta.trim(), ignoreCase = true)
    }

    /** Un formulario es valido cuando ninguna de sus validaciones devolvio error. */
    fun formularioValido(vararg errores: String?): Boolean {
        return errores.all { it == null }
    }
}
