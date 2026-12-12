package com.example.proyectosemestral20.ui.componentes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.proyectosemestral20.ui.theme.FondoAcierto
import com.example.proyectosemestral20.ui.theme.FondoError
import com.example.proyectosemestral20.ui.theme.TextoAcierto
import com.example.proyectosemestral20.ui.theme.TextoError

/**
 * Componentes visuales que se reutilizan en varias pantallas.
 * Tenerlos aqui evita repetir el mismo codigo de formularios y mensajes.
 */

/**
 * Campo de texto con validacion visual por campo: borde rojo, icono de error
 * y mensaje debajo. Es el componente que cumple el requisito de formularios
 * validados con iconos y retroalimentacion.
 */
@Composable
fun CampoValidado(
    valor: String,
    onValorCambia: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    iconoInicial: ImageVector? = null,
    soloNumeros: Boolean = false,
    lineaUnica: Boolean = true,
    maximoLineas: Int = 1,
    textoApoyo: String? = null
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = valor,
            onValueChange = onValorCambia,
            label = { Text(etiqueta) },
            isError = error != null,
            singleLine = lineaUnica,
            maxLines = maximoLineas,
            shape = RoundedCornerShape(12.dp),
            leadingIcon = if (iconoInicial != null) {
                { Icon(iconoInicial, contentDescription = null) }
            } else {
                null
            },
            trailingIcon = if (error != null) {
                {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Campo con error",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                null
            },
            keyboardOptions = if (soloNumeros) {
                KeyboardOptions(keyboardType = KeyboardType.Number)
            } else {
                KeyboardOptions.Default
            },
            modifier = Modifier.fillMaxWidth()
        )

        val mensaje = error ?: textoApoyo
        if (mensaje != null) {
            Text(
                text = mensaje,
                fontSize = 11.sp,
                color = if (error != null) MaterialTheme.colorScheme.error else Color.Gray,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
            )
        }
    }
}

/** Tarjeta de retroalimentacion verde o roja segun el resultado. */
@Composable
fun MensajeRetroalimentacion(
    mensaje: String?,
    esCorrecta: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(visible = mensaje != null) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (esCorrecta) FondoAcierto else FondoError
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (esCorrecta) Icons.Default.Check else Icons.Default.Refresh,
                    contentDescription = null,
                    tint = if (esCorrecta) TextoAcierto else TextoError
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = mensaje.orEmpty(),
                    fontWeight = FontWeight.Medium,
                    color = if (esCorrecta) TextoAcierto else TextoError
                )
            }
        }
    }
}

/** Aviso de error de conexion o de servidor, con opcion de reintentar. */
@Composable
fun AvisoError(
    mensaje: String,
    modifier: Modifier = Modifier,
    onReintentar: (() -> Unit)? = null
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = FondoError),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = TextoError)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = mensaje,
                    color = TextoError,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            if (onReintentar != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onReintentar, shape = RoundedCornerShape(10.dp)) {
                    Text("Reintentar")
                }
            }
        }
    }
}

/** Indicador de carga centrado. */
@Composable
fun CargandoCentrado(texto: String = "Cargando...", modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(texto, fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
        }
    }
}

/** Fila de chips para filtrar. El valor nulo representa la opcion Todos. */
@Composable
fun FilaFiltros(
    titulo: String,
    opciones: List<String>,
    seleccionada: String?,
    onSeleccionar: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(titulo, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = seleccionada == null,
                onClick = { onSeleccionar(null) },
                label = { Text("Todos", fontSize = 12.sp) }
            )
            opciones.forEach { opcion ->
                FilterChip(
                    selected = seleccionada == opcion,
                    onClick = { onSeleccionar(opcion) },
                    label = { Text(opcion.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 12.sp) }
                )
            }
        }
    }
}

/** Etiqueta pequena de estado, con color segun el valor. */
@Composable
fun EtiquetaEstado(estado: String, modifier: Modifier = Modifier) {
    val colorFondo = when (estado) {
        "DISPONIBLE", "FINALIZADA" -> FondoAcierto
        "DESACTIVADA" -> FondoError
        else -> Color(0xFFE2E8F0)
    }
    val colorTexto = when (estado) {
        "DISPONIBLE", "FINALIZADA" -> TextoAcierto
        "DESACTIVADA" -> TextoError
        else -> Color(0xFF475569)
    }

    Box(
        modifier = modifier
            .padding(end = 4.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = colorFondo),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = estado.lowercase().replaceFirstChar { it.uppercase() },
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = colorTexto,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}
