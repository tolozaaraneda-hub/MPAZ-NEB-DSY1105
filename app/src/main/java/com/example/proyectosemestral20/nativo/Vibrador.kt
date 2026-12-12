package com.example.proyectosemestral20.nativo

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Recurso nativo 2: vibracion del dispositivo.
 *
 * Entrega retroalimentacion fisica al responder: un toque corto cuando la
 * respuesta es correcta y dos toques cuando hay que reintentar. Ayuda a los
 * estudiantes que todavia no leen bien los mensajes de la pantalla.
 */
class Vibrador(contexto: Context) {

    private val vibrador: Vibrator? = obtenerVibrador(contexto)

    val disponible: Boolean
        get() = vibrador?.hasVibrator() == true

    fun vibrarAcierto() {
        vibrar(DURACION_ACIERTO)
    }

    fun vibrarError() {
        vibrarPatron(longArrayOf(0, DURACION_ERROR, PAUSA_ERROR, DURACION_ERROR))
    }

    private fun vibrar(milisegundos: Long) {
        val motor = vibrador ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            motor.vibrate(
                VibrationEffect.createOneShot(milisegundos, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            motor.vibrate(milisegundos)
        }
    }

    private fun vibrarPatron(patron: LongArray) {
        val motor = vibrador ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            motor.vibrate(VibrationEffect.createWaveform(patron, -1))
        } else {
            @Suppress("DEPRECATION")
            motor.vibrate(patron, -1)
        }
    }

    private fun obtenerVibrador(contexto: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val administrador = contexto.getSystemService(Context.VIBRATOR_MANAGER_SERVICE)
                    as? VibratorManager
            administrador?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            contexto.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    companion object {
        private const val DURACION_ACIERTO = 120L
        private const val DURACION_ERROR = 90L
        private const val PAUSA_ERROR = 90L
    }
}
