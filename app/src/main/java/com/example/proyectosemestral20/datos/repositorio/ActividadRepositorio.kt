package com.example.proyectosemestral20.datos.repositorio

import com.example.proyectosemestral20.datos.remoto.ApiActividades
import com.example.proyectosemestral20.modelo.Actividad
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repositorio del catalogo de actividades.
 * Es la capa que separa a los ViewModel de Retrofit: si manana cambiara la
 * forma de obtener los datos, solo habria que modificar esta clase.
 *
 * Devuelve Result para que la pantalla pueda distinguir exito de error sin
 * capturar excepciones en la interfaz.
 */
class ActividadRepositorio(private val api: ApiActividades) {

    suspend fun listarTodas(): Result<List<Actividad>> = withContext(Dispatchers.IO) {
        runCatching { api.listar(null, null, null) }
    }

    suspend fun filtrar(modulo: String?, curso: Int?, dificultad: String?): Result<List<Actividad>> =
        withContext(Dispatchers.IO) {
            runCatching { api.listar(modulo, curso, dificultad) }
        }

    suspend fun listarDisponibles(modulo: String?): Result<List<Actividad>> =
        withContext(Dispatchers.IO) {
            runCatching { api.listarDisponibles(modulo) }
        }

    suspend fun obtener(id: Long): Result<Actividad> = withContext(Dispatchers.IO) {
        runCatching { api.obtener(id) }
    }

    suspend fun crear(actividad: Actividad): Result<Actividad> = withContext(Dispatchers.IO) {
        runCatching { api.crear(actividad) }
    }

    suspend fun actualizar(id: Long, actividad: Actividad): Result<Actividad> =
        withContext(Dispatchers.IO) {
            runCatching { api.actualizar(id, actividad) }
        }

    suspend fun cambiarEstado(id: Long, estado: String): Result<Actividad> =
        withContext(Dispatchers.IO) {
            runCatching { api.cambiarEstado(id, estado) }
        }

    suspend fun eliminar(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val respuesta = api.eliminar(id)
            if (!respuesta.isSuccessful) {
                throw IllegalStateException("El servidor respondio ${respuesta.code()}")
            }
        }
    }
}
