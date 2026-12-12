package com.example.proyectosemestral20.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectosemestral20.datos.remoto.PeticionAsignacion
import com.example.proyectosemestral20.datos.repositorio.ActividadRepositorio
import com.example.proyectosemestral20.datos.repositorio.AsignacionRepositorio
import com.example.proyectosemestral20.dominio.Validaciones
import com.example.proyectosemestral20.modelo.Actividad
import com.example.proyectosemestral20.modelo.Asignacion
import com.example.proyectosemestral20.modelo.ResumenAvance
import com.example.proyectosemestral20.nucleo.Contenedor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado del panel de la asistente de aula. */
data class EstadoAsistente(
    val cargando: Boolean = false,
    val actividades: List<Actividad> = emptyList(),
    val moduloFiltro: String? = null,
    val cursoFiltro: Int? = null,
    val dificultadFiltro: String? = null,
    val actividadSeleccionada: Actividad? = null,
    val estudiante: String = "",
    val errorEstudiante: String? = null,
    val intentos: String = "3",
    val errorIntentos: String? = null,
    val creando: Boolean = false,
    val asignacionCreada: Asignacion? = null,
    val asignaciones: List<Asignacion> = emptyList(),
    val resumenes: Map<Long, ResumenAvance> = emptyMap(),
    val asignacionEnFoco: Asignacion? = null,
    val observacion: String = "",
    val errorObservacion: String? = null,
    val guardandoObservacion: Boolean = false,
    val mensaje: String? = null,
    val mensajeError: String? = null
) {
    /** Solo se puede asignar si hay actividad elegida y el formulario esta correcto. */
    val puedeAsignar: Boolean
        get() = actividadSeleccionada != null &&
                Validaciones.formularioValido(
                    Validaciones.validarNombreEstudiante(estudiante),
                    Validaciones.validarIntentos(intentos)
                ) && !creando
}

/**
 * ViewModel del panel de la asistente de aula.
 * Permite filtrar el catalogo autorizado, asignar una actividad a un estudiante
 * ficticio generando un codigo temporal, y revisar el avance registrado.
 */
class AsistenteViewModel(
    private val actividadRepositorio: ActividadRepositorio = Contenedor.actividadRepositorio,
    private val asignacionRepositorio: AsignacionRepositorio = Contenedor.asignacionRepositorio
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoAsistente())
    val estado: StateFlow<EstadoAsistente> = _estado.asStateFlow()

    init {
        val ultimoEstudiante = asignacionRepositorio.ultimoEstudianteGuardado()
        if (ultimoEstudiante.isNotBlank()) {
            _estado.update { it.copy(estudiante = ultimoEstudiante) }
        }
    }

    /** Carga solo las actividades que el docente dejo en estado DISPONIBLE. */
    fun cargarActividades() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }

            actividadRepositorio.listarDisponibles(_estado.value.moduloFiltro)
                .onSuccess { lista ->
                    val filtrada = aplicarFiltrosLocales(lista)
                    _estado.update { it.copy(cargando = false, actividades = filtrada) }
                }
                .onFailure { fallo ->
                    _estado.update { it.copy(cargando = false, mensajeError = mensajeDe(fallo)) }
                }
        }
    }

    /**
     * El curso y la dificultad se filtran en la app sobre la lista ya traida,
     * para no repetir una llamada al microservicio por cada chip que se toca.
     */
    private fun aplicarFiltrosLocales(lista: List<Actividad>): List<Actividad> {
        val actual = _estado.value
        return lista.filter { actividad ->
            (actual.cursoFiltro == null || actividad.cursoRecomendado == actual.cursoFiltro) &&
                    (actual.dificultadFiltro == null || actividad.dificultad == actual.dificultadFiltro)
        }
    }

    fun cambiarFiltroModulo(modulo: String?) {
        _estado.update { it.copy(moduloFiltro = modulo, actividadSeleccionada = null) }
        cargarActividades()
    }

    fun cambiarFiltroCurso(curso: Int?) {
        _estado.update { it.copy(cursoFiltro = curso, actividadSeleccionada = null) }
        cargarActividades()
    }

    fun cambiarFiltroDificultad(dificultad: String?) {
        _estado.update { it.copy(dificultadFiltro = dificultad, actividadSeleccionada = null) }
        cargarActividades()
    }

    fun seleccionarActividad(actividad: Actividad) {
        _estado.update {
            it.copy(
                actividadSeleccionada = actividad,
                intentos = actividad.intentosPermitidos.toString()
            )
        }
    }

    fun escribirEstudiante(valor: String) {
        _estado.update { it.copy(estudiante = valor, errorEstudiante = null) }
    }

    fun escribirIntentos(valor: String) {
        _estado.update { it.copy(intentos = valor.filter { caracter -> caracter.isDigit() }.take(2), errorIntentos = null) }
    }

    /** Crea la asignacion y deja a la vista el codigo temporal generado. */
    fun crearAsignacion() {
        val actual = _estado.value
        val actividad = actual.actividadSeleccionada

        val errorEstudiante = Validaciones.validarNombreEstudiante(actual.estudiante)
        val errorIntentos = Validaciones.validarIntentos(actual.intentos)

        if (actividad == null) {
            _estado.update { it.copy(mensajeError = "Primero elige una actividad del catalogo") }
            return
        }

        if (errorEstudiante != null || errorIntentos != null) {
            _estado.update {
                it.copy(errorEstudiante = errorEstudiante, errorIntentos = errorIntentos)
            }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(creando = true, mensajeError = null, asignacionCreada = null) }

            val peticion = PeticionAsignacion(
                estudianteFicticio = actual.estudiante.trim(),
                actividadId = actividad.id,
                nombreActividad = actividad.nombre,
                modulo = actividad.modulo,
                curso = actividad.cursoRecomendado,
                dificultad = actividad.dificultad,
                asistenteResponsable = ASISTENTE_PRUEBA,
                intentosPermitidos = actual.intentos.toInt()
            )

            asignacionRepositorio.crear(peticion)
                .onSuccess { asignacion ->
                    _estado.update {
                        it.copy(
                            creando = false,
                            asignacionCreada = asignacion,
                            mensaje = "Codigo generado: ${asignacion.codigoTemporal}"
                        )
                    }
                    cargarAsignaciones()
                }
                .onFailure { fallo ->
                    _estado.update { it.copy(creando = false, mensajeError = mensajeDe(fallo)) }
                }
        }
    }

    fun cargarAsignaciones() {
        viewModelScope.launch {
            asignacionRepositorio.listar()
                .onSuccess { lista ->
                    _estado.update { it.copy(asignaciones = lista.sortedByDescending { a -> a.id }) }
                    lista.forEach { asignacion -> cargarResumen(asignacion.id) }
                }
                .onFailure { fallo ->
                    _estado.update { it.copy(mensajeError = mensajeDe(fallo)) }
                }
        }
    }

    private suspend fun cargarResumen(asignacionId: Long) {
        asignacionRepositorio.obtenerResumen(asignacionId)
            .onSuccess { resumen ->
                _estado.update { it.copy(resumenes = it.resumenes + (asignacionId to resumen)) }
            }
    }

    fun seleccionarAsignacion(asignacion: Asignacion) {
        _estado.update {
            it.copy(
                asignacionEnFoco = asignacion,
                observacion = asignacion.observacionPedagogica.orEmpty(),
                errorObservacion = null
            )
        }
    }

    fun cerrarDetalle() {
        _estado.update { it.copy(asignacionEnFoco = null, observacion = "") }
    }

    fun escribirObservacion(valor: String) {
        _estado.update { it.copy(observacion = valor, errorObservacion = null) }
    }

    fun guardarObservacion() {
        val asignacion = _estado.value.asignacionEnFoco ?: return
        val error = Validaciones.validarObservacion(_estado.value.observacion)

        if (error != null) {
            _estado.update { it.copy(errorObservacion = error) }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(guardandoObservacion = true) }

            asignacionRepositorio.guardarObservacion(asignacion.id, _estado.value.observacion.trim())
                .onSuccess {
                    _estado.update {
                        it.copy(
                            guardandoObservacion = false,
                            mensaje = "Observacion guardada",
                            asignacionEnFoco = null
                        )
                    }
                    cargarAsignaciones()
                }
                .onFailure { fallo ->
                    _estado.update {
                        it.copy(guardandoObservacion = false, mensajeError = mensajeDe(fallo))
                    }
                }
        }
    }

    fun finalizarAsignacion(id: Long) {
        viewModelScope.launch {
            asignacionRepositorio.cambiarEstado(id, "FINALIZADA")
                .onSuccess {
                    _estado.update { it.copy(mensaje = "Asignacion finalizada") }
                    cargarAsignaciones()
                }
                .onFailure { fallo -> _estado.update { it.copy(mensajeError = mensajeDe(fallo)) } }
        }
    }

    fun eliminarAsignacion(id: Long) {
        viewModelScope.launch {
            asignacionRepositorio.eliminar(id)
                .onSuccess {
                    _estado.update { it.copy(mensaje = "Asignacion eliminada") }
                    cargarAsignaciones()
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
            "No hay conexion con los microservicios. Revisa que esten corriendo en los puertos 8081 y 8082."
        } else {
            "Ocurrio un problema: $detalle"
        }
    }

    companion object {
        const val ASISTENTE_PRUEBA = "Asistente de prueba"
    }
}
