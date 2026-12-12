package com.example.proyectosemestral20.datos.remoto

import com.example.proyectosemestral20.modelo.Actividad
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
 * Interfaz Retrofit del microservicio propio ms-actividades (puerto 8081).
 * Cada metodo corresponde a un endpoint REST del catalogo.
 */
interface ApiActividades {

    @GET("api/actividades")
    suspend fun listar(
        @Query("modulo") modulo: String?,
        @Query("curso") curso: Int?,
        @Query("dificultad") dificultad: String?
    ): List<Actividad>

    @GET("api/actividades/disponibles")
    suspend fun listarDisponibles(
        @Query("modulo") modulo: String?
    ): List<Actividad>

    @GET("api/actividades/{id}")
    suspend fun obtener(@Path("id") id: Long): Actividad

    @POST("api/actividades")
    suspend fun crear(@Body actividad: Actividad): Actividad

    @PUT("api/actividades/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body actividad: Actividad): Actividad

    @PATCH("api/actividades/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Long, @Query("valor") valor: String): Actividad

    @DELETE("api/actividades/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}
