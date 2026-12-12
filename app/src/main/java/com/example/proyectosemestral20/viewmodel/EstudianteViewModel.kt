package com.example.proyectosemestral20.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectosemestral20.datos.remoto.PeticionRespuesta
import com.example.proyectosemestral20.datos.repositorio.ActividadRepositorio
import com.example.proyectosemestral20.datos.repositorio.AsignacionRepositorio
import com.example.proyectosemestral20.datos.repositorio.InsigniaRepositorio
import com.example.proyectosemestral20.dominio.Validaciones
import com.example.proyectosemestral20.modelo.Actividad
import com.example.proyectosemestral20.modelo.Asignacion
import com.example.proyectosemestral20.modelo.Insignia
import com.example.proyectosemestral20.modelo.Pregunta
import com.example.proyectosemestral20.modelo.ResumenAvance
import com.example.proyectosemestral20.nucleo.Contenedor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la sesion de trabajo del estudiante. */
data class EstadoEstudiante(
    val cargando: Boolean = false,
    val asignacion: Asignacion? = null,
    val actividad: Actividad? = null,
    val indicePregunta: Int = 0,
    val respuesta: String = "",
    val errorRespuesta: String? = null,
    val enviando: Boolean = false,
    val mensajeFeedback: String? = null,
    val ultimaCorrecta: Boolean = false,
    val insigniaGanada: Insignia? = null,
    val resumen: ResumenAvance? = null,
    val mensajeError: String? = null,
    val sesionFinalizada: Boolean = false
) {
    val preguntaActual: Pregunta?
        get() = actividad?.preguntas?.getOrNull(indicePregunta)

    val totalPreguntas: Int
        get() = actividad?.preguntas?.size ?: 0

    val hayPreguntaSiguiente: Boolean
        get() = indicePregunta < totalPreguntas - 1

    val intentosRestantes: Int
        get() {
            val datos = asignacion ?: return 0
            return (datos.intentosPermitidos - datos.intentosUsados).coerceAtLeast(0)
        }

    val sinIntentos: Boolean
        get() = asignacion != null && intentosRestantes <= 0

    /** Avance para la barra de progreso de la pantalla. */
    val progreso: Float
        get() = if (totalPreguntas == 0) 0f else (indicePregunta + 1).toFloat() / totalPreguntas
}

/**
 * ViewModel de la sesion del estudiante.
 * Carga la actividad asignada desde el microservicio de actividades, registra
 * cada respuesta en el microservicio de resultados y pide una insignia a la
 * API externa cuando el estudiante responde bien.
 */
class EstudianteViewModel(
    private val asignacionRepositorio: AsignacionRepositorio = Contenedor.asignacionRepositorio,
    private val actividadRepositorio: ActividadRepositorio = Contenedor.actividadRepositorio,
    private val insigniaRepositorio: InsigniaRepositorio = Contenedor.insigniaRepositorio
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoEstudiante())
    val estado: StateFlow<EstadoEstudiante> = _estado.asStateFlow()

    /** Carga la asignacion por su codigo temporal y luego su actividad. */
    fun cargarSesion(codigo: String) {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }

            asignacionRepositorio.buscarPorCodigo(codigo)
                .onSuccess { asignacion ->
                    _estado.update { it.copy(asignacion = asignacion) }
                    cargarActividad(asignacion.actividadId)
                    refrescarResumen(asignacion.id)
                }
                .onFailure { fallo ->
                    _estado.update {
                        it.copy(cargando = false, mensajeError = mensajeDe(fallo))
                    }
                }
        }
    }

    private suspend fun cargarActividad(actividadId: Long) {
        actividadRepositorio.obtener(actividadId)
            .onSuccess { actividad ->
                _estado.update {
                    it.copy(cargando = false, actividad = actividad, indicePregunta = 0)
                }
            }
            .onFailure { fallo ->
                _estado.update { it.copy(cargando = false, mensajeError = mensajeDe(fallo)) }
            }
    }

    fun escribirRespuesta(valor: String) {
        _estado.update { it.copy(respuesta = valor, errorRespuesta = null) }
    }

    fun seleccionarAlternativa(alternativa: String) {
        _estado.update { it.copy(respuesta = alternativa, errorRespuesta = null) }
    }

    /**
     * Valida la respuesta, la envia al microservicio y actualiza el estado con
     * la retroalimentacion. Si la respuesta es correcta pide una insignia.
     */
    fun enviarRespuesta(esNumerica: Boolean) {
        val actual = _estado.value
        val asignacion = actual.asignacion ?: return
        val pregunta = actual.preguntaActual ?: return

        val error = if (esNumerica) {
            Validaciones.validarRespuestaNumerica(actual.respuesta)
        } else if (actual.respuesta.isBlank()) {
            "Selecciona una alternativa antes de enviar"
        } else {
            null
        }

        if (error != null) {
            _estado.update { it.copy(errorRespuesta = error) }
            return
        }

        if (actual.sinIntentos) {
            _estado.update {
                it.copy(errorRespuesta = "Ya usaste todos los intentos de esta actividad")
            }
            return
        }

        val correcta = Validaciones.esRespuestaCorrecta(actual.respuesta, pregunta.respuestaCorrecta)

        viewModelScope.launch {
            _estado.update { it.copy(enviando = true, errorRespuesta = null) }

            val peticion = PeticionRespuesta(
                asignacionId = asignacion.id,
                preguntaId = pregunta.id,
                enunciado = pregunta.enunciado,
                respuestaEntregada = actual.respuesta.trim(),
                correcta = correcta
            )

            asignacionRepositorio.registrarRespuesta(peticion)
                .onSuccess {
                    _estado.update { estadoPrevio ->
                        val anterior = estadoPrevio.asignacion
                        val actualizada = if (anterior == null) {
                            null
                        } else {
                            anterior.copy(intentosUsados = anterior.intentosUsados + 1)
                        }
                        estadoPrevio.copy(
                            enviando = false,
                            ultimaCorrecta = correcta,
                            mensajeFeedback = if (correcta) {
                                "Muy bien. " + pregunta.retroalimentacion
                            } else {
                                "Intentalo otra vez. " + pregunta.retroalimentacion
                            },
                            asignacion = actualizada
                        )
                    }
                    refrescarResumen(asignacion.id)
                    if (correcta) {
                        entregarInsignia()
                    }
                }
                .onFailure { fallo ->
                    _estado.update {
                        it.copy(enviando = false, mensajeError = mensajeDe(fallo))
                    }
                }
        }
    }

    /** La insignia se calcula con los aciertos acumulados del estudiante. */
    private suspend fun entregarInsignia() {
        val aciertos = _estado.value.resumen?.aciertos?.toInt() ?: 1
        insigniaRepositorio.ganarInsignia(aciertos)
            .onSuccess { insignia ->
                _estado.update { it.copy(insigniaGanada = insignia) }
            }
        // Si la API externa falla no se interrumpe la actividad: la insignia es
        // un extra de motivacion, no parte del registro pedagogico.
    }

    private suspend fun refrescarResumen(asignacionId: Long) {
        asignacionRepositorio.obtenerResumen(asignacionId)
            .onSuccess { resumen -> _estado.update { it.copy(resumen = resumen) } }
    }

    fun siguientePregunta() {
        val actual = _estado.value
        if (actual.hayPreguntaSiguiente) {
            _estado.update {
                it.copy(
                    indicePregunta = it.indicePregunta + 1,
                    respuesta = "",
                    mensajeFeedback = null,
                    insigniaGanada = null,
                    errorRespuesta = null
                )
            }
        }
    }

    /** Marca la asignacion como finalizada en el microservicio. */
    fun finalizarSesion() {
        val asignacion = _estado.value.asignacion ?: return
        viewModelScope.launch {
            asignacionRepositorio.cambiarEstado(asignacion.id, "FINALIZADA")
                .onSuccess { actualizada ->
                    _estado.update { it.copy(asignacion = actualizada, sesionFinalizada = true) }
                }
                .onFailure { fallo ->
                    _estado.update { it.copy(mensajeError = mensajeDe(fallo)) }
                }
        }
    }

    fun ocultarInsignia() {
        _estado.update { it.copy(insigniaGanada = null) }
    }

    fun limpiarMensajeError() {
        _estado.update { it.copy(mensajeError = null) }
    }

    private fun mensajeDe(fallo: Throwable): String {
        val detalle = fallo.message.orEmpty()
        return when {
            detalle.contains("409") -> "Se agotaron los intentos permitidos para esta actividad"
            detalle.contains("404") -> "La sesion ya no esta disponible"
            detalle.contains("Failed to connect") ->
                "No hay conexion con el servidor. Avisa a tu asistente de aula."
            else -> "Ocurrio un problema: $detalle"
        }
    }
}
