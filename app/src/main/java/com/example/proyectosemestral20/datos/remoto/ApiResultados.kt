package com.example.proyectosemestral20.datos.remoto

import com.example.proyectosemestral20.modelo.Asignacion
import com.example.proyectosemestral20.modelo.Resultado
import com.example.proyectosemestral20.modelo.ResumenAvance
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Interfaz Retrofit del microservicio propio ms-resultados (puerto 8082).
 * Maneja las asignaciones con codigo temporal y el registro de respuestas.
 */
interface ApiResultados {

    @GET("api/asignaciones")
    suspend fun listarAsignaciones(): List<Asignacion>

    @GET("api/asignaciones/{id}")
    suspend fun obtenerAsignacion(@Path("id") id: Long): Asignacion

    @GET("api/asignaciones/codigo/{codigo}")
    suspend fun obtenerPorCodigo(@Path("codigo") codigo: String): Asignacion

    @POST("api/asignaciones")
    suspend fun crearAsignacion(@Body peticion: PeticionAsignacion): Asignacion

    @PUT("api/asignaciones/{id}/observacion")
    suspend fun guardarObservacion(
        @Path("id") id: Long,
        @Body peticion: PeticionObservacion
    ): Asignacion

    @PATCH("api/asignaciones/{id}/estado")
    suspend fun cambiarEstadoAsignacion(@Path("id") id: Long, @Query("valor") valor: String): Asignacion

    @DELETE("api/asignaciones/{id}")
    suspend fun eliminarAsignacion(@Path("id") id: Long): Response<Unit>

    @POST("api/resultados")
    suspend fun registrarRespuesta(@Body peticion: PeticionRespuesta): Resultado

    @GET("api/resultados/asignacion/{asignacionId}")
    suspend fun listarResultados(@Path("asignacionId") asignacionId: Long): List<Resultado>

    @GET("api/resultados/resumen/{asignacionId}")
    suspend fun obtenerResumen(@Path("asignacionId") asignacionId: Long): ResumenAvance
}

/** Cuerpo que se envia al crear una asignacion. */
data class PeticionAsignacion(
    val estudianteFicticio: String,
    val actividadId: Long,
    val nombreActividad: String,
    val modulo: String,
    val curso: Int,
    val dificultad: String,
    val asistenteResponsable: String,
    val intentosPermitidos: Int
)

/** Cuerpo que se envia al guardar la observacion pedagogica. */
data class PeticionObservacion(
    val observacionPedagogica: String
)

/** Cuerpo que se envia al registrar una respuesta del estudiante. */
data class PeticionRespuesta(
    val asignacionId: Long,
    val preguntaId: Long?,
    val enunciado: String,
    val respuestaEntregada: String,
    val correcta: Boolean
)
