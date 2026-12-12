package com.example.proyectosemestral20.datos.remoto

import com.example.proyectosemestral20.modelo.PokemonDto
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Interfaz Retrofit de la API externa PokeAPI.
 * Es publica, no necesita llave y se usa solo para el modulo de insignias
 * de motivacion. No toca los datos de los microservicios propios.
 */
interface ApiPokemon {

    @GET("api/v2/pokemon/{numero}")
    suspend fun obtenerPorNumero(@Path("numero") numero: Int): PokemonDto
}
