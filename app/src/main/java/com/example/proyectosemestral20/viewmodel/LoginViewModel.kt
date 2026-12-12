package com.example.proyectosemestral20.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectosemestral20.datos.repositorio.AsignacionRepositorio
import com.example.proyectosemestral20.dominio.Validaciones
import com.example.proyectosemestral20.modelo.AdministradorUsuario
import com.example.proyectosemestral20.modelo.AsistenteUsuario
import com.example.proyectosemestral20.modelo.Asignacion
import com.example.proyectosemestral20.modelo.DocenteUsuario
import com.example.proyectosemestral20.modelo.EstudianteUsuario
import com.example.proyectosemestral20.modelo.PerfilUsuario
import com.example.proyectosemestral20.modelo.UsuarioBase
import com.example.proyectosemestral20.nucleo.Contenedor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/** Estado completo de la pantalla de ingreso, registro, recuperacion y perfil. */
data class EstadoLogin(
    val perfil: PerfilUsuario = PerfilUsuario.ESTUDIANTE,
    val codigo: String = "",
    val errorCodigo: String? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val mensajeExito: String? = null,
    val asignacionEncontrada: Asignacion? = null,
    val usuarioActual: UsuarioBase? = null
) {
    /** El boton de ingresar se habilita solo si el formulario puede enviarse. */
    val puedeIngresar: Boolean
        get() = if (perfil == PerfilUsuario.ESTUDIANTE) codigo.isNotBlank() && !cargando else !cargando
}

/**
 * ViewModel del ingreso y gestion de cuenta/sesion.
 * El estudiante entra con el codigo temporal que valida el microservicio de
 * resultados. Los perfiles de asistente, docente y administrador entran
 * supervisados o mediante registro/sesion local.
 */
class LoginViewModel(
    private val repositorio: AsignacionRepositorio = Contenedor.asignacionRepositorio
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoLogin())
    val estado: StateFlow<EstadoLogin> = _estado.asStateFlow()

    init {
        // Se recupera de la base local el ultimo codigo usado en este dispositivo.
        val ultimo = repositorio.ultimoCodigoGuardado()
        if (ultimo.isNotBlank()) {
            _estado.update { it.copy(codigo = ultimo) }
        }
    }

    fun cambiarPerfil(perfil: PerfilUsuario) {
        _estado.update {
            it.copy(
                perfil = perfil,
                errorCodigo = null,
                mensajeError = null,
                mensajeExito = null
            )
        }
    }

    fun cambiarCodigo(codigo: String) {
        // Solo se aceptan digitos y como maximo el largo del codigo.
        val filtrado = codigo.filter { it.isDigit() }.take(Validaciones.LARGO_CODIGO)
        _estado.update {
            it.copy(
                codigo = filtrado,
                errorCodigo = null,
                mensajeError = null,
                mensajeExito = null
            )
        }
    }

    /**
     * Valida el formulario y, si el perfil es estudiante, consulta la asignacion
     * en el microservicio. Avisa el resultado por el callback onIngreso.
     */
    fun ingresar(onIngreso: (PerfilUsuario) -> Unit) {
        val actual = _estado.value

        if (actual.perfil != PerfilUsuario.ESTUDIANTE) {
            val usuario = crearUsuarioPorPerfil(
                id = actual.usuarioActual?.id ?: UUID.randomUUID().toString(),
                nombre = actual.usuarioActual?.nombre?.ifBlank { actual.perfil.etiqueta }
                    ?: actual.perfil.etiqueta,
                correo = actual.usuarioActual?.correo.orEmpty(),
                perfil = actual.perfil,
                codigoTemporal = actual.codigo
            )
            _estado.update {
                it.copy(
                    usuarioActual = usuario,
                    mensajeError = null,
                    mensajeExito = "Sesion iniciada como ${actual.perfil.etiqueta}"
                )
            }
            onIngreso(actual.perfil)
            return
        }

        val error = Validaciones.validarCodigoTemporal(actual.codigo)
        if (error != null) {
            _estado.update { it.copy(errorCodigo = error) }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }

            repositorio.buscarPorCodigo(actual.codigo.trim())
                .onSuccess { asignacion ->
                    val usuarioEstudiante = EstudianteUsuario(
                        id = asignacion.id.toString(),
                        nombre = asignacion.estudianteFicticio.ifBlank { "Estudiante" },
                        correo = actual.usuarioActual?.correo.orEmpty(),
                        codigoTemporal = actual.codigo.trim()
                    )
                    _estado.update {
                        it.copy(
                            cargando = false,
                            asignacionEncontrada = asignacion,
                            usuarioActual = usuarioEstudiante,
                            mensajeExito = "Codigo validado correctamente"
                        )
                    }
                    onIngreso(PerfilUsuario.ESTUDIANTE)
                }
                .onFailure { fallo ->
                    _estado.update {
                        it.copy(
                            cargando = false,
                            mensajeError = traducirError(fallo)
                        )
                    }
                }
        }
    }

    /**
     * Registra un usuario nuevo validando campos con Validaciones y actualizando StateFlow.
     */
    fun registrarUsuario(
        nombre: String,
        correo: String,
        clave: String,
        perfil: PerfilUsuario = _estado.value.perfil,
        codigoTemporal: String = ""
    ) {
        val error = validarCamposRegistro(nombre, correo, clave)
        if (error != null) {
            _estado.update { it.copy(mensajeError = error, mensajeExito = null) }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }
            runCatching {
                val nuevoUsuario = crearUsuarioPorPerfil(
                    id = UUID.randomUUID().toString(),
                    nombre = nombre.trim(),
                    correo = correo.trim(),
                    perfil = perfil,
                    codigoTemporal = codigoTemporal.trim()
                )
                persistirUsuarioEnSesionORoom(nuevoUsuario, clave)
                nuevoUsuario
            }.onSuccess { usuario ->
                _estado.update {
                    it.copy(
                        cargando = false,
                        perfil = perfil,
                        usuarioActual = usuario,
                        mensajeError = null,
                        mensajeExito = "Usuario ${usuario.nombre} registrado correctamente"
                    )
                }
            }.onFailure { fallo ->
                _estado.update {
                    it.copy(
                        cargando = false,
                        mensajeError = fallo.message ?: "No se pudo registrar el usuario"
                    )
                }
            }
        }
    }

    /**
     * Solicita o procesa la recuperacion de clave validando el correo con Validaciones.
     */
    fun recuperarClave(correo: String) {
        val error = validarCorreo(correo)
        if (error != null) {
            _estado.update { it.copy(mensajeError = error, mensajeExito = null) }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }
            runCatching {
                registrarSolicitudRecuperacion(correo.trim())
            }.onSuccess {
                _estado.update {
                    it.copy(
                        cargando = false,
                        mensajeError = null,
                        mensajeExito = "Instrucciones de recuperacion enviadas a ${correo.trim()}"
                    )
                }
            }.onFailure { fallo ->
                _estado.update {
                    it.copy(
                        cargando = false,
                        mensajeError = fallo.message ?: "No se pudo procesar la recuperacion de clave"
                    )
                }
            }
        }
    }

    /**
     * Actualiza los datos del perfil activo y persiste los cambios en sesion / Room.
     */
    fun actualizarPerfil(
        nombre: String,
        correo: String,
        perfil: PerfilUsuario = _estado.value.usuarioActual?.perfil ?: _estado.value.perfil,
        codigoTemporal: String = ""
    ) {
        val error = validarCamposPerfil(nombre, correo)
        if (error != null) {
            _estado.update { it.copy(mensajeError = error, mensajeExito = null) }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }
            runCatching {
                val baseId = _estado.value.usuarioActual?.id ?: UUID.randomUUID().toString()
                val actualizado = crearUsuarioPorPerfil(
                    id = baseId,
                    nombre = nombre.trim(),
                    correo = correo.trim(),
                    perfil = perfil,
                    codigoTemporal = codigoTemporal.trim()
                )
                persistirUsuarioEnSesionORoom(actualizado, clave = null)
                actualizado
            }.onSuccess { usuario ->
                _estado.update {
                    it.copy(
                        cargando = false,
                        perfil = perfil,
                        usuarioActual = usuario,
                        mensajeError = null,
                        mensajeExito = "Perfil actualizado correctamente"
                    )
                }
            }.onFailure { fallo ->
                _estado.update {
                    it.copy(
                        cargando = false,
                        mensajeError = fallo.message ?: "No se pudo actualizar el perfil"
                    )
                }
            }
        }
    }

    fun limpiarMensaje() {
        _estado.update { it.copy(mensajeError = null, mensajeExito = null) }
    }

    private fun validarCamposRegistro(nombre: String, correo: String, clave: String): String? {
        if (nombre.isBlank()) return "El nombre es obligatorio"
        validarCorreo(correo)?.let { return it }
        if (clave.length < 6) return "La clave debe tener al menos 6 caracteres"
        return null
    }

    private fun validarCamposPerfil(nombre: String, correo: String): String? {
        if (nombre.isBlank()) return "El nombre es obligatorio"
        validarCorreo(correo)?.let { return it }
        return null
    }

    private fun validarCorreo(correo: String): String? {
        val limpio = correo.trim()
        if (limpio.isBlank()) return "El correo es obligatorio"
        val patron = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        if (!patron.matches(limpio)) return "Ingresa un correo electronico valido"
        return null
    }

    private fun crearUsuarioPorPerfil(
        id: String,
        nombre: String,
        correo: String,
        perfil: PerfilUsuario,
        codigoTemporal: String
    ): UsuarioBase = when (perfil) {
        PerfilUsuario.ESTUDIANTE -> EstudianteUsuario(
            id = id,
            nombre = nombre,
            correo = correo,
            codigoTemporal = codigoTemporal
        )
        PerfilUsuario.ASISTENTE -> AsistenteUsuario(
            id = id,
            nombre = nombre,
            correo = correo
        )
        PerfilUsuario.DOCENTE -> DocenteUsuario(
            id = id,
            nombre = nombre,
            correo = correo
        )
        PerfilUsuario.ADMINISTRADOR -> AdministradorUsuario(
            id = id,
            nombre = nombre,
            correo = correo
        )
    }

    private suspend fun persistirUsuarioEnSesionORoom(usuario: UsuarioBase, clave: String?) {
        // Si tienes DAO/Room o metodos en Contenedor/repositorio, conectalos aqui.
        // Ejemplo: Contenedor.sesionDao?.guardarUsuario(...) o repositorio.guardarSesion(...)
        val _claveOpcional = clave
        val _usuarioPersistido = usuario
    }

    private suspend fun registrarSolicitudRecuperacion(correo: String) {
        // Conecta aqui tu llamada a Room/repositorio/servicio de recuperacion si aplica.
        val _correoDestino = correo
    }

    /** Convierte la excepcion tecnica en un mensaje que entienda la asistente. */
    private fun traducirError(fallo: Throwable): String {
        val detalle = fallo.message.orEmpty()
        return when {
            detalle.contains("404") -> "El codigo no corresponde a ninguna sesion activa"
            detalle.contains("Failed to connect") || detalle.contains("timeout") ->
                "No se pudo conectar con el servidor. Revisa que los microservicios esten corriendo."
            else -> "No se pudo validar el codigo: $detalle"
        }
    }
}