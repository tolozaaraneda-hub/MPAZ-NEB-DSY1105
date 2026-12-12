package com.example.proyectosemestral20.datos.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Base de datos local en SQLite.
 * Guarda dos cosas: las insignias que el estudiante ya gano (para que se vean
 * aunque no haya internet) y los datos de la ultima sesion abierta.
 *
 * Se usa SQLiteOpenHelper directamente para dejar a la vista como se crea la
 * tabla y como se abre la conexion.
 */
class BaseDatosLocal(contexto: Context) :
    SQLiteOpenHelper(contexto, NOMBRE_BASE, null, VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLA_INSIGNIAS (
                $COL_NUMERO INTEGER PRIMARY KEY,
                $COL_NOMBRE TEXT NOT NULL,
                $COL_IMAGEN TEXT,
                $COL_TIPO TEXT,
                $COL_FECHA TEXT
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $TABLA_SESION (
                $COL_CLAVE TEXT PRIMARY KEY,
                $COL_VALOR TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, versionAnterior: Int, versionNueva: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLA_INSIGNIAS")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_SESION")
        onCreate(db)
    }

    companion object {
        const val NOMBRE_BASE = "mpaz_neb.db"
        const val VERSION = 1

        const val TABLA_INSIGNIAS = "insignias"
        const val COL_NUMERO = "numero"
        const val COL_NOMBRE = "nombre"
        const val COL_IMAGEN = "imagen_url"
        const val COL_TIPO = "tipo"
        const val COL_FECHA = "fecha"

        const val TABLA_SESION = "sesion"
        const val COL_CLAVE = "clave"
        const val COL_VALOR = "valor"
    }
}
