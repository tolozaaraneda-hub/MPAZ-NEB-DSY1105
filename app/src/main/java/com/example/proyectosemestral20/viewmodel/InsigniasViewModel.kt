package com.example.proyectosemestral20.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectosemestral20.datos.repositorio.InsigniaRepositorio
import com.example.proyectosemestral20.modelo.Insignia
import com.example.proyectosemestral20.nucleo.Contenedor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la pantalla de insignias. */
data class EstadoInsignias(
    val cargando: Boolean = false,
    val insignias: List<Insignia> = emptyList(),
    val mensajeError: String? = null
)

/**
 * ViewModel de las insignias.
 * Lee las insignias guardadas en la base local y puede pedir una nueva a la
 * API externa. Es el unico lugar donde la app usa PokeAPI.
 */
class InsigniasViewModel(
    private val repositorio: InsigniaRepositorio = Contenedor.insigniaRepositorio
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoInsignias())
    val estado: StateFlow<EstadoInsignias> = _estado.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            val guardadas = repositorio.listarGanadas()
            _estado.update { it.copy(cargando = false, insignias = guardadas) }
        }
    }

    /** Pide una insignia nueva a la API externa y la guarda en la base local. */
    fun pedirInsignia(numero: Int) {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }

            repositorio.ganarInsignia(numero)
                .onSuccess {
                    val guardadas = repositorio.listarGanadas()
                    _estado.update { it.copy(cargando = false, insignias = guardadas) }
                }
                .onFailure { fallo ->
                    _estado.update {
                        it.copy(
                            cargando = false,
                            mensajeError = "No se pudo obtener la insignia desde PokeAPI: " +
                                    fallo.message.orEmpty()
                        )
                    }
                }
        }
    }

    fun eliminar(numero: Int) {
        viewModelScope.launch {
            repositorio.eliminar(numero)
            val guardadas = repositorio.listarGanadas()
            _estado.update { it.copy(insignias = guardadas) }
        }
    }
}
