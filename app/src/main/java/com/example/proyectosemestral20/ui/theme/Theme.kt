package com.example.proyectosemestral20.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Tema de la aplicacion con Material Design 3.
 * Se usa solo el esquema claro porque la app la ocupan estudiantes de 1 a 4
 * basico en salas con buena luz, y el contraste alto ayuda a la lectura.
 */
private val EsquemaClaro = lightColorScheme(
    primary = IndigoPrincipal,
    secondary = CelesteSecundario,
    tertiary = VerdeTerciario,
    background = FondoClaro,
    surface = SuperficieBlanca
)

@Composable
fun ProyectoSemestral20Theme(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaClaro,
        typography = Tipografia,
        content = contenido
    )
}
