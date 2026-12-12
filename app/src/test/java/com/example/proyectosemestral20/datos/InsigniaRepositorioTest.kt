package com.example.proyectosemestral20.datos

import com.example.proyectosemestral20.datos.local.DaoLocal
import com.example.proyectosemestral20.datos.remoto.ApiPokemon
import com.example.proyectosemestral20.datos.repositorio.InsigniaRepositorio
import com.example.proyectosemestral20.modelo.ArtworkDto
import com.example.proyectosemestral20.modelo.Insignia
import com.example.proyectosemestral20.modelo.OtrosSpritesDto
import com.example.proyectosemestral20.modelo.PokemonDto
import com.example.proyectosemestral20.modelo.SpritesDto
import com.example.proyectosemestral20.modelo.TipoDto
import com.example.proyectosemestral20.modelo.TipoWrapperDto
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas del repositorio de insignias, que es el unico que consume la API
 * externa (PokeAPI).
 *
 * Se prueba la traduccion del JSON de PokeAPI al modelo Insignia de la app y
 * que la insignia quede guardada en la base local.
 */
class InsigniaRepositorioTest {

    private val api: ApiPokemon = mockk()
    private val dao: DaoLocal = mockk()
    private val repositorio = InsigniaRepositorio(api, dao)

    private fun pokemon(
        id: Int = 25,
        nombre: String = "pikachu",
        artwork: String? = "https://pokeapi.co/artwork/25.png",
        sprite: String? = "https://pokeapi.co/sprite/25.png"
    ) = PokemonDto(
        id = id,
        name = nombre,
        sprites = SpritesDto(
            frontDefault = sprite,
            other = OtrosSpritesDto(officialArtwork = ArtworkDto(frontDefault = artwork))
        ),
        types = listOf(TipoWrapperDto(type = TipoDto(name = "electric")))
    )

    @Test
    fun `ganarInsignia traduce la respuesta de PokeAPI al modelo de la app`() = runTest {
        coEvery { api.obtenerPorNumero(25) } returns pokemon()
        every { dao.guardarInsignia(any()) } returns 1L

        val resultado = repositorio.ganarInsignia(25)

        val insignia = resultado.getOrNull()
        assertEquals(25, insignia?.numero)
        assertEquals("Pikachu", insignia?.nombre)
        assertEquals("https://pokeapi.co/artwork/25.png", insignia?.imagenUrl)
        assertEquals("electric", insignia?.tipo)
    }

    @Test
    fun `ganarInsignia guarda la insignia en la base local`() = runTest {
        val capturada = slot<Insignia>()
        coEvery { api.obtenerPorNumero(1) } returns pokemon(id = 1, nombre = "bulbasaur")
        every { dao.guardarInsignia(capture(capturada)) } returns 1L

        repositorio.ganarInsignia(1)

        verify(exactly = 1) { dao.guardarInsignia(any()) }
        assertEquals("Bulbasaur", capturada.captured.nombre)
    }

    @Test
    fun `si no hay artwork oficial se usa la imagen por defecto`() = runTest {
        coEvery { api.obtenerPorNumero(4) } returns pokemon(
            id = 4,
            nombre = "charmander",
            artwork = null,
            sprite = "https://pokeapi.co/sprite/4.png"
        )
        every { dao.guardarInsignia(any()) } returns 1L

        val insignia = repositorio.ganarInsignia(4).getOrNull()

        assertEquals("https://pokeapi.co/sprite/4.png", insignia?.imagenUrl)
    }

    @Test
    fun `si PokeAPI no trae imagenes la url queda vacia`() = runTest {
        coEvery { api.obtenerPorNumero(7) } returns PokemonDto(id = 7, name = "squirtle")
        every { dao.guardarInsignia(any()) } returns 1L

        val insignia = repositorio.ganarInsignia(7).getOrNull()

        assertEquals("", insignia?.imagenUrl)
        assertEquals("", insignia?.tipo)
    }

    @Test
    fun `si falla la API externa devuelve failure y no guarda nada`() = runTest {
        coEvery { api.obtenerPorNumero(any()) } throws IOException("timeout")

        val resultado = repositorio.ganarInsignia(3)

        assertTrue(resultado.isFailure)
        verify(exactly = 0) { dao.guardarInsignia(any()) }
    }

    @Test
    fun `ajustarNumero deja los numeros validos tal cual`() {
        assertEquals(1, repositorio.ajustarNumero(1))
        assertEquals(151, repositorio.ajustarNumero(151))
    }

    @Test
    fun `ajustarNumero vuelve al inicio cuando se pasa del maximo`() {
        assertEquals(1, repositorio.ajustarNumero(152))
        assertEquals(2, repositorio.ajustarNumero(153))
    }

    @Test
    fun `ajustarNumero convierte el cero y los negativos en el numero uno`() {
        assertEquals(1, repositorio.ajustarNumero(0))
        assertEquals(1, repositorio.ajustarNumero(-5))
    }

    @Test
    fun `listarGanadas devuelve las insignias guardadas en el dispositivo`() = runTest {
        every { dao.listarInsignias() } returns listOf(
            Insignia(numero = 25, nombre = "Pikachu"),
            Insignia(numero = 1, nombre = "Bulbasaur")
        )

        assertEquals(2, repositorio.listarGanadas().size)
    }

    @Test
    fun `contarGanadas devuelve el total de la base local`() = runTest {
        every { dao.contarInsignias() } returns 4

        assertEquals(4, repositorio.contarGanadas())
    }

    @Test
    fun `eliminar borra la insignia de la base local`() = runTest {
        every { dao.eliminarInsignia(25) } returns 1

        assertEquals(1, repositorio.eliminar(25))
    }
}
