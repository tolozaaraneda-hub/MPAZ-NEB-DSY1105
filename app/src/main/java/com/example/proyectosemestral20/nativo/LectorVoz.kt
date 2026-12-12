package com.example.proyectosemestral20.nativo

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Recurso nativo 1: sintesis de voz del dispositivo (TextToSpeech).
 *
 * Se eligio este recurso porque el caso pide accesibilidad para estudiantes de
 * 1 a 4 basico que todavia estan aprendiendo a leer, y porque las restricciones
 * del caso prohiben usar camara, microfono y GPS. Aqui el dispositivo habla,
 * no escucha, asi que no se graba nada.
 *
 * El motor de voz tarda un momento en inicializarse, por eso el estado se
 * publica en un StateFlow: la pantalla lo observa y habilita el boton de
 * escuchar en cuanto la voz queda lista.
 */
class LectorVoz(contexto: Context) : TextToSpeech.OnInitListener {

    private var motor: TextToSpeech? = TextToSpeech(contexto.applicationContext, this)

    private val _listo = MutableStateFlow(false)

    /** Queda en true cuando el motor de voz del dispositivo ya esta disponible. */
    val listo: StateFlow<Boolean> = _listo.asStateFlow()

    override fun onInit(estado: Int) {
        if (estado == TextToSpeech.SUCCESS) {
            motor?.language = Locale("es", "CL")
            motor?.setSpeechRate(VELOCIDAD_LECTURA)
            _listo.value = true
        }
    }

    /** Lee el texto en voz alta. Si ya estaba leyendo algo, lo reemplaza. */
    fun leer(texto: String) {
        if (texto.isBlank()) return
        motor?.speak(texto, TextToSpeech.QUEUE_FLUSH, null, ID_LECTURA)
    }

    fun detener() {
        motor?.stop()
    }

    /** Se llama al cerrar la pantalla para liberar el motor de voz. */
    fun liberar() {
        motor?.stop()
        motor?.shutdown()
        motor = null
        _listo.value = false
    }

    companion object {
        private const val ID_LECTURA = "mpaz_lectura"
        private const val VELOCIDAD_LECTURA = 0.85f
    }
}
