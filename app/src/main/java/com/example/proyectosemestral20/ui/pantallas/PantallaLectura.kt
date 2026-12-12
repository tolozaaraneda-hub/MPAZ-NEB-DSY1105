package com.example.proyectosemestral20.ui.pantallas

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectosemestral20.nativo.LectorVoz
import com.example.proyectosemestral20.nativo.Notificador
import com.example.proyectosemestral20.nativo.Vibrador
import com.example.proyectosemestral20.ui.componentes.AvisoError
import com.example.proyectosemestral20.ui.componentes.CargandoCentrado
import com.example.proyectosemestral20.ui.componentes.MensajeRetroalimentacion
import com.example.proyectosemestral20.viewmodel.EstudianteViewModel

/**
 * Modulo de Lectura.
 * Muestra el texto de la actividad, permite escucharlo con la voz del
 * dispositivo y responder las preguntas de comprension con alternativas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLectura(
    codigo: String,
    onVolver: () -> Unit,
    modelo: EstudianteViewModel = viewModel()
) {
    val estado by modelo.estado.collectAsState()
    val contexto = LocalContext.current

    // Recursos nativos: voz del dispositivo, vibracion y notificaciones.
    val lector = remember { LectorVoz(contexto) }
    val vibrador = remember { Vibrador(contexto) }
    val notificador = remember { Notificador(contexto) }
    val vozLista by lector.listo.collectAsState()

    DisposableEffect(Unit) {
        onDispose { lector.liberar() }
    }

    LaunchedEffect(codigo) {
        modelo.cargarSesion(codigo)
    }

    // Se vuelve al menu solo cuando el microservicio confirmo el cierre de la
    // sesion, para que el PATCH no quede a medio camino al salir de la pantalla.
    LaunchedEffect(estado.sesionFinalizada) {
        if (estado.sesionFinalizada) {
            notificador.notificarActividadTerminada(
                estudiante = estado.asignacion?.estudianteFicticio.orEmpty(),
                aciertos = estado.resumen?.aciertos ?: 0,
                total = estado.resumen?.totalRespuestas ?: 0
            )
            onVolver()
        }
    }

    // La vibracion acompana la retroalimentacion visual.
    LaunchedEffect(estado.mensajeFeedback) {
        if (estado.mensajeFeedback != null) {
            if (estado.ultimaCorrecta) vibrador.vibrarAcierto() else vibrador.vibrarError()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Modulo de Lectura", fontWeight = FontWeight.Bold) },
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
            when {
                estado.cargando -> CargandoCentrado("Cargando tu actividad...")

                estado.mensajeError != null -> AvisoError(
                    mensaje = estado.mensajeError.orEmpty(),
                    onReintentar = { modelo.cargarSesion(codigo) }
                )

                estado.actividad != null -> {
                    val actividad = estado.actividad
                    val pregunta = estado.preguntaActual

                    Text(
                        text = "Pregunta ${estado.indicePregunta + 1} de ${estado.totalPreguntas}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { estado.progreso },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = actividad?.nombre.orEmpty(),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = actividad?.contenido.orEmpty(), fontSize = 14.sp)

                            if (actividad?.instrucciones?.isNotBlank() == true) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = actividad.instrucciones,
                                    fontSize = 12.sp,
                                    color = Color.DarkGray
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Recurso nativo: sintesis de voz del dispositivo.
                            TextButton(
                                onClick = {
                                    lector.leer(
                                        actividad?.contenido.orEmpty() + ". " +
                                                pregunta?.enunciado.orEmpty()
                                    )
                                },
                                enabled = vozLista
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (vozLista) {
                                        "Escuchar el texto"
                                    } else {
                                        "Preparando la voz..."
                                    },
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Pregunta de Comprension:", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        text = pregunta?.enunciado.orEmpty(),
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    pregunta?.alternativas?.forEach { alternativa ->
                        OutlinedButton(
                            onClick = { modelo.seleccionarAlternativa(alternativa) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (estado.respuesta == alternativa) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    Color.Transparent
                                }
                            )
                        ) {
                            if (estado.respuesta == alternativa) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(alternativa)
                        }
                    }

                    if (estado.errorRespuesta != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = estado.errorRespuesta.orEmpty(),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { modelo.enviarRespuesta(esNumerica = false) },
                        enabled = estado.respuesta.isNotEmpty() && !estado.enviando && !estado.sinIntentos,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        if (estado.enviando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Enviar Respuesta")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Intentos disponibles: ${estado.intentosRestantes}",
                        fontSize = 11.sp,
                        color = if (estado.sinIntentos) {
                            MaterialTheme.colorScheme.error
                        } else {
                            Color.Gray
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    MensajeRetroalimentacion(
                        mensaje = estado.mensajeFeedback,
                        esCorrecta = estado.ultimaCorrecta
                    )

                    AnimatedVisibility(visible = estado.mensajeFeedback != null) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row {
                                if (estado.hayPreguntaSiguiente) {
                                    Button(
                                        onClick = { modelo.siguientePregunta() },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Siguiente pregunta")
                                    }
                                } else {
                                    Button(
                                        onClick = { modelo.finalizarSesion() },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Done, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Terminar actividad")
                                    }
                                }
                            }
                        }
                    }

                    if (estado.resumen != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Tu avance", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(
                                    text = "Respuestas correctas: ${estado.resumen?.aciertos ?: 0}",
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "Por mejorar: ${estado.resumen?.errores ?: 0}",
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Aviso de insignia ganada desde la API externa.
    DialogoInsignia(
        insignia = estado.insigniaGanada,
        onCerrar = { modelo.ocultarInsignia() }
    )
}
