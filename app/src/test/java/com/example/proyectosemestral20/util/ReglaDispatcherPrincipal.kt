package com.example.proyectosemestral20.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Regla de JUnit que reemplaza el dispatcher principal de Android por uno de
 * prueba.
 *
 * Es necesaria porque los ViewModel lanzan sus corrutinas en viewModelScope,
 * que por defecto usa Dispatchers.Main, y ese dispatcher no existe cuando las
 * pruebas corren en la JVM del computador. Se usa UnconfinedTestDispatcher para
 * que las corrutinas se ejecuten de inmediato y la prueba pueda revisar el
 * estado justo despues de llamar al metodo.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ReglaDispatcherPrincipal(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
