package com.example.proyectosemestral20.datos.remoto

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Configuracion de Retrofit.
 * Se crean tres clientes porque son tres servicios distintos: los dos
 * microservicios propios y la API externa.
 *
 * 10.0.2.2 es la direccion con la que el emulador de Android llega al
 * localhost del computador. Si se usa un celular fisico hay que reemplazarla
 * por la IP del computador en la red wifi (por ejemplo 192.168.1.20).
 */
object ClienteRetrofit {

    const val URL_ACTIVIDADES = "http://172.20.10.14:8081/"
    const val URL_RESULTADOS = "http://172.20.10.14:8082/"
    const val URL_POKEAPI = "https://pokeapi.co/"

    private val registro = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val clienteHttp = OkHttpClient.Builder()
        .addInterceptor(registro)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun construir(urlBase: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(urlBase)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiActividades: ApiActividades by lazy {
        construir(URL_ACTIVIDADES).create(ApiActividades::class.java)
    }

    val apiResultados: ApiResultados by lazy {
        construir(URL_RESULTADOS).create(ApiResultados::class.java)
    }

    val apiPokemon: ApiPokemon by lazy {
        construir(URL_POKEAPI).create(ApiPokemon::class.java)
    }
}
