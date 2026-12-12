package com.example.proyectosemestral20

import android.app.Application
import com.example.proyectosemestral20.nucleo.Contenedor

/**
 * Clase Application del proyecto.
 * Se declara en el AndroidManifest y su unica tarea es inicializar el
 * contenedor de dependencias antes de que se abra la primera pantalla.
 */
class MpazApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        Contenedor.inicializar(this)
    }
}
