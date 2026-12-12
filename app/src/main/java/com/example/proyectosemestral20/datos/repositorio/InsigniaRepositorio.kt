package com.example.proyectosemestral20.datos.repositorio

import com.example.proyectosemestral20.datos.local.DaoLocal
import com.example.proyectosemestral20.datos.remoto.ApiPokemon
import com.example.proyectosemestral20.modelo.Insignia
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repositorio de las insignias de motivacion.
 * Consume la API externa PokeAPI y guarda el resultado en la base local.
 * Es el unico punto de la app que habla con la API externa, por lo que no se
 * mezcla con los datos pedagogicos de los microservicios propios.
 */
class InsigniaRepositorio(
    private val api: ApiPokemon,
    private val dao: DaoLocal
) {

    /**
     * Pide una insignia a la API externa y la guarda como ganada.
     * El numero se calcula a partir de los aciertos del estudiante, asi cada
     * avance entrega una insignia distinta.
     */
    suspend fun ganarInsignia(numero: Int): Result<Insignia> = withContext(Dispatchers.IO) {
        runCatching {
            val numeroValido = ajustarNumero(numero)
            val respuesta = api.obtenerPorNumero(numeroValido)

            val imagen = respuesta.sprites.other?.officialArtwork?.frontDefault
                ?: respuesta.sprites.frontDefault
                ?: ""

            val insignia = Insignia(
                numero = respuesta.id,
                nombre = respuesta.name.replaceFirstChar { it.uppercase() },
                imagenUrl = imagen,
                tipo = respuesta.types.firstOrNull()?.type?.name.orEmpty()
            )
            dao.guardarInsignia(insignia)
            insignia
        }
    }

    /** Insignias que ya estan guardadas en el dispositivo. */
    suspend fun listarGanadas(): List<Insignia> = withContext(Dispatchers.IO) {
        dao.listarInsignias()
    }

    suspend fun contarGanadas(): Int = withContext(Dispatchers.IO) {
        dao.contarInsignias()
    }

    suspend fun eliminar(numero: Int): Int = withContext(Dispatchers.IO) {
        dao.eliminarInsignia(numero)
    }

    /**
     * PokeAPI tiene numeros validos desde el 1. Se acota el rango para que la
     * insignia siempre exista aunque el estudiante acumule muchos aciertos.
     */
    fun ajustarNumero(numero: Int): Int {
        val maximo = 151
        if (numero <= 0) return 1
        return ((numero - 1) % maximo) + 1
    }
}
