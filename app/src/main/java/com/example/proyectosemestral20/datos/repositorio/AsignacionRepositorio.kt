package com.example.proyectosemestral20.datos.repositorio

import com.example.proyectosemestral20.datos.local.DaoLocal
import com.example.proyectosemestral20.datos.remoto.ApiResultados
import com.example.proyectosemestral20.datos.remoto.PeticionAsignacion
import com.example.proyectosemestral20.datos.remoto.PeticionObservacion
import com.example.proyectosemestral20.datos.remoto.PeticionRespuesta
import com.example.proyectosemestral20.modelo.Asignacion
import com.example.proyectosemestral20.modelo.Resultado
import com.example.proyectosemestral20.modelo.ResumenAvance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repositorio de asignaciones y resultados.
 * Combina la persistencia remota (microservicio ms-resultados) con la local,
 * porque el ultimo codigo y el ultimo estudiante se guardan en SQLite para
 * no tener que escribirlos de nuevo cada vez que se abre la app.
 */
class AsignacionRepositorio(
    private val api: ApiResultados,
    private val dao: DaoLocal
) {

    suspend fun listar(): Result<List<Asignacion>> = withContext(Dispatchers.IO) {
        runCatching { api.listarAsignaciones() }
    }

    suspend fun buscarPorCodigo(codigo: String): Result<Asignacion> = withContext(Dispatchers.IO) {
        runCatching {
            val asignacion = api.obtenerPorCodigo(codigo)
            dao.guardarDatoSesion(DaoLocal.CLAVE_ULTIMO_CODIGO, codigo)
            dao.guardarDatoSesion(DaoLocal.CLAVE_ULTIMO_ESTUDIANTE, asignacion.estudianteFicticio)
            asignacion
        }
    }

    suspend fun crear(peticion: PeticionAsignacion): Result<Asignacion> = withContext(Dispatchers.IO) {
        runCatching { api.crearAsignacion(peticion) }
    }

    suspend fun guardarObservacion(id: Long, observacion: String): Result<Asignacion> =
        withContext(Dispatchers.IO) {
            runCatching { api.guardarObservacion(id, PeticionObservacion(observacion)) }
        }

    suspend fun cambiarEstado(id: Long, estado: String): Result<Asignacion> =
        withContext(Dispatchers.IO) {
            runCatching { api.cambiarEstadoAsignacion(id, estado) }
        }

    suspend fun eliminar(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val respuesta = api.eliminarAsignacion(id)
            if (!respuesta.isSuccessful) {
                throw IllegalStateException("El servidor respondio ${respuesta.code()}")
            }
        }
    }

    suspend fun registrarRespuesta(peticion: PeticionRespuesta): Result<Resultado> =
        withContext(Dispatchers.IO) {
            runCatching { api.registrarRespuesta(peticion) }
        }

    suspend fun listarResultados(asignacionId: Long): Result<List<Resultado>> =
        withContext(Dispatchers.IO) {
            runCatching { api.listarResultados(asignacionId) }
        }

    suspend fun obtenerResumen(asignacionId: Long): Result<ResumenAvance> =
        withContext(Dispatchers.IO) {
            runCatching { api.obtenerResumen(asignacionId) }
        }

    /** Lee de la base local el ultimo codigo usado en el dispositivo. */
    fun ultimoCodigoGuardado(): String {
        return dao.leerDatoSesion(DaoLocal.CLAVE_ULTIMO_CODIGO).orEmpty()
    }

    fun ultimoEstudianteGuardado(): String {
        return dao.leerDatoSesion(DaoLocal.CLAVE_ULTIMO_ESTUDIANTE).orEmpty()
    }
}
