package com.example.proyectosemestral20.datos.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.proyectosemestral20.modelo.Insignia
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Clase que guarda y recupera datos de la base local.
 * Es la unica que conoce el SQL, asi los repositorios y los ViewModel trabajan
 * siempre con objetos del modelo.
 */
class DaoLocal(private val baseDatos: BaseDatosLocal) {

    /** Guarda una insignia. Si el estudiante ya la tenia, la reemplaza. */
    fun guardarInsignia(insignia: Insignia): Long {
        val valores = ContentValues().apply {
            put(BaseDatosLocal.COL_NUMERO, insignia.numero)
            put(BaseDatosLocal.COL_NOMBRE, insignia.nombre)
            put(BaseDatosLocal.COL_IMAGEN, insignia.imagenUrl)
            put(BaseDatosLocal.COL_TIPO, insignia.tipo)
            put(BaseDatosLocal.COL_FECHA, fechaActual())
        }
        return baseDatos.writableDatabase.insertWithOnConflict(
            BaseDatosLocal.TABLA_INSIGNIAS,
            null,
            valores,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun listarInsignias(): List<Insignia> {
        val insignias = mutableListOf<Insignia>()
        val consulta = "SELECT ${BaseDatosLocal.COL_NUMERO}, ${BaseDatosLocal.COL_NOMBRE}, " +
                "${BaseDatosLocal.COL_IMAGEN}, ${BaseDatosLocal.COL_TIPO} " +
                "FROM ${BaseDatosLocal.TABLA_INSIGNIAS} ORDER BY ${BaseDatosLocal.COL_FECHA} DESC"

        baseDatos.readableDatabase.rawQuery(consulta, null).use { cursor ->
            while (cursor.moveToNext()) {
                insignias.add(
                    Insignia(
                        numero = cursor.getInt(0),
                        nombre = cursor.getString(1) ?: "",
                        imagenUrl = cursor.getString(2) ?: "",
                        tipo = cursor.getString(3) ?: ""
                    )
                )
            }
        }
        return insignias
    }

    fun contarInsignias(): Int {
        baseDatos.readableDatabase
            .rawQuery("SELECT COUNT(*) FROM ${BaseDatosLocal.TABLA_INSIGNIAS}", null)
            .use { cursor ->
                return if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }
    }

    fun eliminarInsignia(numero: Int): Int {
        return baseDatos.writableDatabase.delete(
            BaseDatosLocal.TABLA_INSIGNIAS,
            "${BaseDatosLocal.COL_NUMERO} = ?",
            arrayOf(numero.toString())
        )
    }

    /** Guarda un dato simple de la sesion, por ejemplo el ultimo codigo usado. */
    fun guardarDatoSesion(clave: String, valor: String) {
        val valores = ContentValues().apply {
            put(BaseDatosLocal.COL_CLAVE, clave)
            put(BaseDatosLocal.COL_VALOR, valor)
        }
        baseDatos.writableDatabase.insertWithOnConflict(
            BaseDatosLocal.TABLA_SESION,
            null,
            valores,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun leerDatoSesion(clave: String): String? {
        baseDatos.readableDatabase.rawQuery(
            "SELECT ${BaseDatosLocal.COL_VALOR} FROM ${BaseDatosLocal.TABLA_SESION} " +
                    "WHERE ${BaseDatosLocal.COL_CLAVE} = ?",
            arrayOf(clave)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }

    private fun fechaActual(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    }

    companion object {
        const val CLAVE_ULTIMO_CODIGO = "ultimo_codigo"
        const val CLAVE_ULTIMO_ESTUDIANTE = "ultimo_estudiante"
    }
}
