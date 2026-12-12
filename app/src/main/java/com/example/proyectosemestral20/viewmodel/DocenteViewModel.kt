package com.example.proyectosemestral20.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectosemestral20.datos.repositorio.ActividadRepositorio
import com.example.proyectosemestral20.dominio.Validaciones
import com.example.proyectosemestral20.modelo.Actividad
import com.example.proyectosemestral20.modelo.Dificultades
import com.example.proyectosemestral20.modelo.EstadosActividad
import com.example.proyectosemestral20.modelo.Modulos
import com.example.proyectosemestral20.modelo.Pregunta
import com.example.proyectosemestral20.nucleo.Contenedor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Formulario de creacion y edicion de una actividad. */
data class FormularioActividad(
    val editandoId: Long? = null,
    val nombre: String = "",
    val modulo: String = Modulos.LECTURA,
    val curso: String = "1",
    val dificultad: String = Dificultades.BASICA,
    val contenido: String = "",
    val objetivoPedagogico: String = "",
    val instrucciones: String = "",
    val intentos: String = "3",
    val estado: String = EstadosActividad.BORRADOR,
    val preguntas: List<Pregunta> = emptyList(),
    val errorNombre: String? = null,
    val errorCurso: String? = null,
    val errorIntentos: String? = null,
    // Campos del editor de preguntas
    val enunciado: String = "",
    val alternativaA: String = "",
    val alternativaB: String = "",
    val alternativaC: String = "",
    val indiceCorrecta: Int = 0,
    val retroalimentacion: String = "",
    val errorPregunta: String? = null
) {
    val esEdicion: Boolean
        get() = editandoId != null

    val valido: Boolean
        get() = Validaciones.formularioValido(
            Validaciones.validarNombreActividad(nombre),
            Validaciones.validarCurso(curso),
            Validaciones.validarIntentos(intentos)
        )
}

/** Estado del panel de administracion pedagogica. */
data class EstadoDocente(
    val cargando: Boolean = false,
    val actividades: List<Actividad> = emptyList(),
    val moduloFiltro: String? = null,
    val formulario: FormularioActividad? = null,
    val guardando: Boolean = false,
    val mensaje: String? = null,
    val mensajeError: String? = null
)

/**
 * ViewModel del panel del docente o UTP.
 * Cubre el CRUD completo del catalogo contra el microservicio ms-actividades:
 * listar, crear, editar, activar o desactivar y eliminar.
 */
class DocenteViewModel(
    private val repositorio: ActividadRepositorio = Contenedor.actividadRepositorio
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoDocente())
    val estado: StateFlow<EstadoDocente> = _estado.asStateFlow()

    /**
     * Trae el catalogo completo, o solo el modulo filtrado.
     * El filtro viaja como parametro de consulta al microservicio
     * (GET /api/actividades?modulo=LECTURA), no se filtra en la app.
     */
    fun cargarCatalogo() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }

            repositorio.filtrar(_estado.value.moduloFiltro, null, null)
                .onSuccess { lista ->
                    _estado.update { it.copy(cargando = false, actividades = lista) }
                }
                .onFailure { fallo ->
                    _estado.update { it.copy(cargando = false, mensajeError = mensajeDe(fallo)) }
                }
        }
    }

    fun cambiarFiltroModulo(modulo: String?) {
        _estado.update { it.copy(moduloFiltro = modulo) }
        cargarCatalogo()
    }

    fun abrirFormularioNuevo() {
        _estado.update { it.copy(formulario = FormularioActividad()) }
    }

    fun abrirFormularioEdicion(actividad: Actividad) {
        _estado.update {
            it.copy(
                formulario = FormularioActividad(
                    editandoId = actividad.id,
                    nombre = actividad.nombre,
                    modulo = actividad.modulo,
                    curso = actividad.cursoRecomendado.toString(),
                    dificultad = actividad.dificultad,
                    contenido = actividad.contenido,
                    objetivoPedagogico = actividad.objetivoPedagogico,
                    instrucciones = actividad.instrucciones,
                    intentos = actividad.intentosPermitidos.toString(),
                    estado = actividad.estado,
                    preguntas = actividad.preguntas
                )
            )
        }
    }

    fun cerrarFormulario() {
        _estado.update { it.copy(formulario = null) }
    }

    /** Actualiza un campo del formulario aplicando su validacion. */
    fun editarFormulario(cambio: (FormularioActividad) -> FormularioActividad) {
        _estado.update { actual ->
            val formulario = actual.formulario ?: return@update actual
            actual.copy(formulario = cambio(formulario))
        }
    }

    fun escribirNombre(valor: String) = editarFormulario {
        it.copy(nombre = valor, errorNombre = Validaciones.validarNombreActividad(valor))
    }

    fun escribirCurso(valor: String) = editarFormulario {
        val filtrado = valor.filter { caracter -> caracter.isDigit() }.take(1)
        it.copy(curso = filtrado, errorCurso = Validaciones.validarCurso(filtrado))
    }

    fun escribirIntentos(valor: String) = editarFormulario {
        val filtrado = valor.filter { caracter -> caracter.isDigit() }.take(2)
        it.copy(intentos = filtrado, errorIntentos = Validaciones.validarIntentos(filtrado))
    }

    fun escribirContenido(valor: String) = editarFormulario { it.copy(contenido = valor) }

    fun escribirObjetivo(valor: String) = editarFormulario { it.copy(objetivoPedagogico = valor) }

    fun escribirInstrucciones(valor: String) = editarFormulario { it.copy(instrucciones = valor) }

    fun cambiarModulo(valor: String) = editarFormulario { it.copy(modulo = valor) }

    fun cambiarDificultad(valor: String) = editarFormulario { it.copy(dificultad = valor) }

    fun cambiarEstadoFormulario(valor: String) = editarFormulario { it.copy(estado = valor) }

    fun escribirEnunciado(valor: String) = editarFormulario {
        it.copy(enunciado = valor, errorPregunta = null)
    }

    fun escribirAlternativaA(valor: String) = editarFormulario {
        it.copy(alternativaA = valor, errorPregunta = null)
    }

    fun escribirAlternativaB(valor: String) = editarFormulario {
        it.copy(alternativaB = valor, errorPregunta = null)
    }

    fun escribirAlternativaC(valor: String) = editarFormulario {
        it.copy(alternativaC = valor, errorPregunta = null)
    }

    fun cambiarIndiceCorrecta(indice: Int) = editarFormulario { it.copy(indiceCorrecta = indice) }

    fun escribirRetroalimentacion(valor: String) = editarFormulario {
        it.copy(retroalimentacion = valor)
    }

    /** Agrega al formulario la pregunta que se esta escribiendo. */
    fun agregarPregunta() {
        _estado.update { actual ->
            val formulario = actual.formulario ?: return@update actual
            val alternativas = listOf(
                formulario.alternativaA.trim(),
                formulario.alternativaB.trim(),
                formulario.alternativaC.trim()
            ).filter { texto -> texto.isNotEmpty() }

            val error = when {
                formulario.enunciado.trim().length < 5 ->
                    "El enunciado debe tener al menos 5 caracteres"
                alternativas.size < 2 -> "Escribe al menos dos alternativas"
                formulario.indiceCorrecta >= alternativas.size ->
                    "Marca cual de las alternativas escritas es la correcta"
                else -> null
            }

            if (error != null) {
                return@update actual.copy(formulario = formulario.copy(errorPregunta = error))
            }

            val nueva = Pregunta(
                id = null,
                enunciado = formulario.enunciado.trim(),
                tipo = if (formulario.modulo == Modulos.LECTURA) "explicita" else "problema",
                alternativas = alternativas,
                respuestaCorrecta = alternativas[formulario.indiceCorrecta],
                retroalimentacion = formulario.retroalimentacion.trim()
            )

            actual.copy(
                formulario = formulario.copy(
                    preguntas = formulario.preguntas + nueva,
                    enunciado = "",
                    alternativaA = "",
                    alternativaB = "",
                    alternativaC = "",
                    indiceCorrecta = 0,
                    retroalimentacion = "",
                    errorPregunta = null
                )
            )
        }
    }

    fun quitarPregunta(posicion: Int) {
        _estado.update { actual ->
            val formulario = actual.formulario ?: return@update actual
            val restantes = formulario.preguntas.toMutableList()
            if (posicion in restantes.indices) {
                restantes.removeAt(posicion)
            }
            actual.copy(formulario = formulario.copy(preguntas = restantes))
        }
    }

    /** Guarda el formulario: POST si es nueva, PUT si se esta editando. */
    fun guardar() {
        val formulario = _estado.value.formulario ?: return

        val errorNombre = Validaciones.validarNombreActividad(formulario.nombre)
        val errorCurso = Validaciones.validarCurso(formulario.curso)
        val errorIntentos = Validaciones.validarIntentos(formulario.intentos)

        if (errorNombre != null || errorCurso != null || errorIntentos != null) {
            _estado.update {
                it.copy(
                    formulario = formulario.copy(
                        errorNombre = errorNombre,
                        errorCurso = errorCurso,
                        errorIntentos = errorIntentos
                    )
                )
            }
            return
        }

        val actividad = Actividad(
            id = formulario.editandoId ?: 0,
            nombre = formulario.nombre.trim(),
            modulo = formulario.modulo,
            cursoRecomendado = formulario.curso.toInt(),
            contenido = formulario.contenido.trim(),
            objetivoPedagogico = formulario.objetivoPedagogico.trim(),
            dificultad = formulario.dificultad,
            instrucciones = formulario.instrucciones.trim(),
            intentosPermitidos = formulario.intentos.toInt(),
            estado = formulario.estado,
            preguntas = formulario.preguntas
        )

        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, mensajeError = null) }

            val operacion = if (formulario.editandoId != null) {
                repositorio.actualizar(formulario.editandoId, actividad)
            } else {
                repositorio.crear(actividad)
            }

            operacion
                .onSuccess {
                    _estado.update {
                        it.copy(
                            guardando = false,
                            formulario = null,
                            mensaje = if (formulario.esEdicion) {
                                "Actividad actualizada"
                            } else {
                                "Actividad creada"
                            }
                        )
                    }
                    cargarCatalogo()
                }
                .onFailure { fallo ->
                    _estado.update { it.copy(guardando = false, mensajeError = mensajeDe(fallo)) }
                }
        }
    }

    /** Activa o desactiva una actividad sin abrir el formulario completo. */
    fun cambiarEstado(actividad: Actividad) {
        val nuevoEstado = if (actividad.estado == EstadosActividad.DISPONIBLE) {
            EstadosActividad.DESACTIVADA
        } else {
            EstadosActividad.DISPONIBLE
        }

        viewModelScope.launch {
            repositorio.cambiarEstado(actividad.id, nuevoEstado)
                .onSuccess {
                    _estado.update { it.copy(mensaje = "Actividad marcada como $nuevoEstado") }
                    cargarCatalogo()
                }
                .onFailure { fallo -> _estado.update { it.copy(mensajeError = mensajeDe(fallo)) } }
        }
    }

    fun eliminar(id: Long) {
        viewModelScope.launch {
            repositorio.eliminar(id)
                .onSuccess {
                    _estado.update { it.copy(mensaje = "Actividad eliminada") }
                    cargarCatalogo()
                }
                .onFailure { fallo -> _estado.update { it.copy(mensajeError = mensajeDe(fallo)) } }
        }
    }

    fun limpiarMensajes() {
        _estado.update { it.copy(mensaje = null, mensajeError = null) }
    }

    private fun mensajeDe(fallo: Throwable): String {
        val detalle = fallo.message.orEmpty()
        return if (detalle.contains("Failed to connect")) {
            "No hay conexion con el microservicio de actividades (puerto 8081)."
        } else {
            "Ocurrio un problema: $detalle"
        }
    }
}
