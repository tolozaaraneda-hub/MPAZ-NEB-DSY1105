package com.example.proyectosemestral20.viewmodel

import com.example.proyectosemestral20.datos.repositorio.InsigniaRepositorio
import com.example.proyectosemestral20.modelo.Insignia
import com.example.proyectosemestral20.util.ReglaDispatcherPrincipal
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas del ViewModel de insignias, que es el que trabaja con la API externa
 * PokeAPI a traves de su repositorio.
 */
class InsigniasViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val repositorio: InsigniaRepositorio = mockk()
    private val modelo = InsigniasViewModel(repositorio)

    private val pikachu = Insignia(numero = 25, nombre = "Pikachu", tipo = "electric")

    @Test
    fun `cargar muestra las insignias guardadas en el dispositivo`() = runTest {
        coEvery { repositorio.listarGanadas() } returns listOf(pikachu)

        modelo.cargar()

        assertFalse(modelo.estado.value.cargando)
        assertEquals(1, modelo.estado.value.insignias.size)
        assertEquals("Pikachu", modelo.estado.value.insignias.first().nombre)
    }

    @Test
    fun `cargar sin insignias deja la lista vacia`() = runTest {
        coEvery { repositorio.listarGanadas() } returns emptyList()

        modelo.cargar()

        assertTrue(modelo.estado.value.insignias.isEmpty())
    }

    @Test
    fun `pedir una insignia la trae de PokeAPI y actualiza la lista`() = runTest {
        coEvery { repositorio.ganarInsignia(1) } returns Result.success(pikachu)
        coEvery { repositorio.listarGanadas() } returns listOf(pikachu)

        modelo.pedirInsignia(1)

        assertEquals(1, modelo.estado.value.insignias.size)
        assertFalse(modelo.estado.value.cargando)
        coVerify(exactly = 1) { repositorio.ganarInsignia(1) }
    }

    @Test
    fun `si PokeAPI falla se muestra el mensaje de error`() = runTest {
        coEvery { repositorio.ganarInsignia(2) } returns Result.failure(IOException("timeout"))

        modelo.pedirInsignia(2)

        assertTrue(modelo.estado.value.mensajeError.orEmpty().contains("PokeAPI"))
        assertFalse(modelo.estado.value.cargando)
    }

    @Test
    fun `eliminar una insignia actualiza la lista guardada`() = runTest {
        coEvery { repositorio.eliminar(25) } returns 1
        coEvery { repositorio.listarGanadas() } returns emptyList()

        modelo.eliminar(25)

        assertTrue(modelo.estado.value.insignias.isEmpty())
        coVerify { repositorio.eliminar(25) }
    }
}
