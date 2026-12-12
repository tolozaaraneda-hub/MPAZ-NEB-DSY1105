package com.example.proyectosemestral20.nucleo

import android.content.Context
import com.example.proyectosemestral20.datos.local.BaseDatosLocal
import com.example.proyectosemestral20.datos.local.DaoLocal
import com.example.proyectosemestral20.datos.remoto.ClienteRetrofit
import com.example.proyectosemestral20.datos.repositorio.ActividadRepositorio
import com.example.proyectosemestral20.datos.repositorio.AsignacionRepositorio
import com.example.proyectosemestral20.datos.repositorio.InsigniaRepositorio
import com.example.proyectosemestral20.nativo.Notificador
import com.example.proyectosemestral20.nativo.Vibrador

/**
 * Contenedor de dependencias de la aplicacion.
 * Se arma una sola vez en MpazApplication y entrega siempre la misma instancia
 * de cada repositorio. Es inyeccion de dependencias manual: sirve para que los
 * ViewModel no creen Retrofit ni la base de datos por su cuenta.
 */
object Contenedor {

    private lateinit var contextoApp: Context

    fun inicializar(contexto: Context) {
        contextoApp = contexto.applicationContext
    }

    private val baseDatos: BaseDatosLocal by lazy { BaseDatosLocal(contextoApp) }

    val daoLocal: DaoLocal by lazy { DaoLocal(baseDatos) }

    val actividadRepositorio: ActividadRepositorio by lazy {
        ActividadRepositorio(ClienteRetrofit.apiActividades)
    }

    val asignacionRepositorio: AsignacionRepositorio by lazy {
        AsignacionRepositorio(ClienteRetrofit.apiResultados, daoLocal)
    }

    val insigniaRepositorio: InsigniaRepositorio by lazy {
        InsigniaRepositorio(ClienteRetrofit.apiPokemon, daoLocal)
    }

    val vibrador: Vibrador by lazy { Vibrador(contextoApp) }

    val notificador: Notificador by lazy { Notificador(contextoApp) }
}
