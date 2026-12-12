package com.example.proyectosemestral20.nativo

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.proyectosemestral20.R

/**
 * Recurso nativo 3: notificaciones locales del sistema.
 *
 * Avisa a la asistente de aula cuando se genero un codigo de sesion y cuando
 * el estudiante termino su actividad. Son notificaciones locales, no requieren
 * servidor de mensajeria.
 */
class Notificador(private val contexto: Context) {

    init {
        crearCanal()
    }

    /**
     * Desde Android 13 la app debe pedir el permiso POST_NOTIFICATIONS.
     * Si el usuario no lo acepto, simplemente no se muestra la notificacion.
     */
    fun tienePermiso(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun notificarCodigoGenerado(estudiante: String, codigo: String) {
        mostrar(
            ID_CODIGO,
            "Sesion lista para $estudiante",
            "Codigo temporal: $codigo"
        )
    }

    fun notificarActividadTerminada(estudiante: String, aciertos: Long, total: Long) {
        mostrar(
            ID_TERMINO,
            "$estudiante termino su actividad",
            "Respuestas correctas: $aciertos de $total"
        )
    }

    private fun mostrar(id: Int, titulo: String, texto: String) {
        if (!tienePermiso()) return

        val notificacion = NotificationCompat.Builder(contexto, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(contexto).notify(id, notificacion)
        } catch (error: SecurityException) {
            // El permiso se revoco mientras la app estaba abierta: no se notifica.
        }
    }

    private fun crearCanal() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val canal = NotificationChannel(
            CANAL_ID,
            contexto.getString(R.string.canal_notificaciones_nombre),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        canal.description = "Avisos de las sesiones de refuerzo"

        val administrador = contexto.getSystemService(NotificationManager::class.java)
        administrador?.createNotificationChannel(canal)
    }

    companion object {
        const val CANAL_ID = "mpaz_sesiones"
        private const val ID_CODIGO = 101
        private const val ID_TERMINO = 102
    }
}
