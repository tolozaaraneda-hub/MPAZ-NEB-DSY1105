package com.example.proyectosemestral20.modelo

import com.google.gson.annotations.SerializedName

/**
 * Modelos de datos de la aplicacion.
 * Representan el JSON que devuelven los microservicios, por eso
 * los modulos, dificultades y estados viajan como texto.
 */

data class Pregunta(
    val id: Long? = null,
    val enunciado: String = "",
    val tipo: String = "",
    val alternativas: List<String> = emptyList(),
    @SerializedName("respuesta_correcta") val respuestaCorrecta: String = "",
    val retroalimentacion: String = ""
)

data class Actividad(
    val id: Long = 0,
    val nombre: String = "",
    val modulo: String = Modulos.LECTURA,
    @SerializedName("curso_recomendado") val cursoRecomendado: Int = 1,
    val contenido: String = "",
    @SerializedName("objetivo_pedagogico") val objetivoPedagogico: String = "",
    val dificultad: String = Dificultades.BASICA,
    val instrucciones: String = "",
    @SerializedName("intentos_permitidos") val intentosPermitidos: Int = 3,
    val estado: String = EstadosActividad.BORRADOR,
    val preguntas: List<Pregunta> = emptyList()
)

data class Asignacion(
    val id: Long = 0,
    @SerializedName("estudiante_ficticio") val estudianteFicticio: String = "",
    @SerializedName("actividad_id") val actividadId: Long = 0,
    @SerializedName("nombre_actividad") val nombreActividad: String = "",
    val modulo: String = "",
    val curso: Int = 1,
    val dificultad: String = "",
    @SerializedName("asistente_responsable") val asistenteResponsable: String = "",
    @SerializedName("codigo_temporal") val codigoTemporal: String = "",
    val estado: String = EstadosAsignacion.PENDIENTE,
    @SerializedName("intentos_permitidos") val intentosPermitidos: Int = 3,
    @SerializedName("intentos_usados") val intentosUsados: Int = 0,
    @SerializedName("observacion_pedagogica") val observacionPedagogica: String? = null,
    @SerializedName("fecha_creacion") val fechaCreacion: String? = null
)

data class Resultado(
    val id: Long = 0,
    @SerializedName("asignacion_id") val asignacionId: Long = 0,
    @SerializedName("pregunta_id") val preguntaId: Long? = null,
    val enunciado: String? = null,
    @SerializedName("respuesta_entregada") val respuestaEntregada: String? = null,
    val correcta: Boolean = false,
    @SerializedName("numero_intento") val numeroIntento: Int = 1,
    @SerializedName("fecha_registro") val fechaRegistro: String? = null
)

data class ResumenAvance(
    @SerializedName("asignacion_id") val asignacionId: Long = 0,
    @SerializedName("estudiante_ficticio") val estudianteFicticio: String = "",
    @SerializedName("nombre_actividad") val nombreActividad: String = "",
    val estado: String = EstadosAsignacion.PENDIENTE,
    @SerializedName("total_respuestas") val totalRespuestas: Long = 0,
    val aciertos: Long = 0,
    val errores: Long = 0,
    @SerializedName("intentos_usados") val intentosUsados: Int = 0,
    @SerializedName("intentos_permitidos") val intentosPermitidos: Int = 3,
    @SerializedName("observacion_pedagogica") val observacionPedagogica: String? = null
)

/**
 * Insignia de motivacion que gana el estudiante al responder bien.
 * Los datos vienen de la API externa PokeAPI y se guardan en la base local.
 */
data class Insignia(
    val numero: Int = 0,
    val nombre: String = "",
    @SerializedName("imagen_url") val imagenUrl: String = "",
    val tipo: String = ""
)

/** Jerarquia POO de usuarios para cumplir herencia y polimorfismo con 4 roles. */
abstract class UsuarioBase(
    open val id: String = "",
    open val nombre: String = "",
    open val correo: String = "",
    open val perfil: PerfilUsuario = PerfilUsuario.ESTUDIANTE
) {
    abstract fun permisos(): String
}

class EstudianteUsuario(
    override val id: String = "",
    override val nombre: String = "",
    override val correo: String = "",
    val codigoTemporal: String = ""
) : UsuarioBase(id, nombre, correo, PerfilUsuario.ESTUDIANTE) {
    override fun permisos(): String =
        "Resolver actividades asignadas, revisar retroalimentacion y ver insignias"
}

class AsistenteUsuario(
    override val id: String = "",
    override val nombre: String = "",
    override val correo: String = ""
) : UsuarioBase(id, nombre, correo, PerfilUsuario.ASISTENTE) {
    override fun permisos(): String =
        "Apoyar en aula, asignar actividades y registrar observaciones pedagogicas"
}

class DocenteUsuario(
    override val id: String = "",
    override val nombre: String = "",
    override val correo: String = ""
) : UsuarioBase(id, nombre, correo, PerfilUsuario.DOCENTE) {
    override fun permisos(): String =
        "Gestionar catalogo de actividades, preguntas y revisar avance de estudiantes"
}

class AdministradorUsuario(
    override val id: String = "",
    override val nombre: String = "",
    override val correo: String = ""
) : UsuarioBase(id, nombre, correo, PerfilUsuario.ADMINISTRADOR) {
    override fun permisos(): String =
        "Administracion general del sistema, usuarios, roles, configuracion y auditoria"
}

/** Perfiles de acceso (4 roles: Estudiante, Asistente, Docente y Administrador). */
enum class PerfilUsuario(val etiqueta: String) {
    ESTUDIANTE("Estudiante (con Codigo)"),
    ASISTENTE("Asistente de Aula"),
    DOCENTE("Administracion / Docente"),
    ADMINISTRADOR("Administrador")
}

/** Modulos del MVP. */
object Modulos {
    const val LECTURA = "LECTURA"
    const val MATEMATICA = "MATEMATICA"

    val todos = listOf(LECTURA, MATEMATICA)
}

/** Estados de una actividad del catalogo. */
object EstadosActividad {
    const val BORRADOR = "BORRADOR"
    const val DISPONIBLE = "DISPONIBLE"
    const val DESACTIVADA = "DESACTIVADA"

    val todos = listOf(BORRADOR, DISPONIBLE, DESACTIVADA)
}

/** Estados de una asignacion del estudiante. */
object EstadosAsignacion {
    const val PENDIENTE = "PENDIENTE"
    const val EN_PROGRESO = "EN_PROGRESO"
    const val COMPLETADA = "COMPLETADA"

    val todos = listOf(PENDIENTE, EN_PROGRESO, COMPLETADA)
}

/** Dificultades disponibles. */
object Dificultades {
    const val BASICA = "BASICA"
    const val INTERMEDIA = "INTERMEDIA"
    const val AVANZADA = "AVANZADA"

    val todas = listOf(BASICA, INTERMEDIA, AVANZADA)
}

/** Respuesta de PokeAPI. Solo se mapea lo que la app necesita mostrar. */
data class PokemonDto(
    val id: Int = 0,
    val name: String = "",
    val sprites: SpritesDto = SpritesDto(),
    val types: List<TipoWrapperDto> = emptyList()
) {
    fun mejorImagenUrl(): String =
        sprites.other?.officialArtwork?.frontDefault
            ?: sprites.frontDefault
            ?: ""
}

data class SpritesDto(
    @SerializedName("front_default") val frontDefault: String? = null,
    val other: OtrosSpritesDto? = null
)

data class OtrosSpritesDto(
    @SerializedName("official-artwork") val officialArtwork: ArtworkDto? = null
)

data class ArtworkDto(
    @SerializedName("front_default") val frontDefault: String? = null
)

data class TipoWrapperDto(
    val type: TipoDto = TipoDto()
)

data class TipoDto(
    val name: String = ""
)