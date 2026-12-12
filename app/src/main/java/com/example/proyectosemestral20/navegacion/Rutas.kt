package com.example.proyectosemestral20.navegacion

/**
 * Rutas de navegacion de la aplicacion.
 * Se centralizan aqui para no escribir los textos a mano en cada pantalla.
 */
object Rutas {

    const val LOGIN = "login"
    const val MENU_ESTUDIANTE = "menu/{codigo}"
    const val MODULO_LECTURA = "lectura/{codigo}"
    const val MODULO_MATEMATICA = "matematica/{codigo}"
    const val INSIGNIAS = "insignias"
    const val PANEL_ASISTENTE = "asistente"
    const val PANEL_DOCENTE = "docente"
    const val PANEL_ADMIN = "admin"

    const val ARG_CODIGO = "codigo"

    fun menuEstudiante(codigo: String) = "menu/$codigo"

    fun moduloLectura(codigo: String) = "lectura/$codigo"

    fun moduloMatematica(codigo: String) = "matematica/$codigo"
}