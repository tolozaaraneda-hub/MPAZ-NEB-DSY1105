package com.example.proyectosemestral20.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.proyectosemestral20.modelo.Insignia
import com.example.proyectosemestral20.ui.componentes.AvisoError
import com.example.proyectosemestral20.ui.componentes.CargandoCentrado
import com.example.proyectosemestral20.viewmodel.InsigniasViewModel

/**
 * Pantalla de insignias.
 * Es la parte de la app que consume la API externa PokeAPI. Las insignias
 * ganadas quedan guardadas en la base local, por eso se siguen viendo aunque
 * no haya conexion.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInsignias(
    onVolver: () -> Unit,
    modelo: InsigniasViewModel = viewModel()
) {
    val estado by modelo.estado.collectAsState()

    LaunchedEffect(Unit) {
        modelo.cargar()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mis insignias", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { relleno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(relleno)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Ganas una insignia cada vez que respondes bien una pregunta.",
                fontSize = 12.sp,
                color = Color.Gray
            )

            // Pide una insignia directamente a la API externa PokeAPI. Sirve
            // para mostrar el consumo de la API en vivo sin tener que resolver
            // una actividad completa.
            TextButton(onClick = { modelo.pedirInsignia(estado.insignias.size + 1) }) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pedir insignia a PokeAPI", fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (estado.mensajeError != null) {
                AvisoError(mensaje = estado.mensajeError.orEmpty())
                Spacer(modifier = Modifier.height(12.dp))
            }

            when {
                estado.cargando -> CargandoCentrado("Buscando tus insignias...")

                estado.insignias.isEmpty() -> Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Todavia no tienes insignias. Responde una actividad para ganar la primera.",
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            color = Color.Gray
                        )
                    }
                }

                else -> {
                    // Se muestran de dos en dos sin usar una grilla, para que la
                    // pantalla pueda seguir desplazandose como una sola columna.
                    estado.insignias.chunked(2).forEach { fila ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            fila.forEach { insignia ->
                                TarjetaInsignia(
                                    insignia = insignia,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (fila.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaInsignia(insignia: Insignia, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier, shape = RoundedCornerShape(16.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = insignia.imagenUrl,
                contentDescription = "Insignia ${insignia.nombre}",
                modifier = Modifier.size(90.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = insignia.nombre,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = "N ${insignia.numero} | ${insignia.tipo}",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

/**
 * Dialogo que aparece cuando el estudiante gana una insignia nueva.
 * Se usa desde los dos modulos de actividades.
 */
@Composable
fun DialogoInsignia(insignia: Insignia?, onCerrar: () -> Unit) {
    if (insignia == null) return

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ganaste una insignia", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(140.dp), contentAlignment = Alignment.Center) {
                    AsyncImage(
                        model = insignia.imagenUrl,
                        contentDescription = insignia.nombre,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(insignia.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    text = "Sigue asi y vas a conseguir mas.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(onClick = onCerrar) {
                Text("Seguir")
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) {
                Text("Cerrar")
            }
        }
    )
}
