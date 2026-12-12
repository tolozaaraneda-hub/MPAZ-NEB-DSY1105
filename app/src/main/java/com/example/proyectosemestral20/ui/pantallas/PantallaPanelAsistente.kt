package com.example.proyectosemestral20.ui.pantallas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.proyectosemestral20.modelo.Dificultades
import com.example.proyectosemestral20.modelo.Modulos
import com.example.proyectosemestral20.nativo.Notificador
import com.example.proyectosemestral20.ui.componentes.AvisoError
import com.example.proyectosemestral20.ui.componentes.CampoValidado
import com.example.proyectosemestral20.ui.componentes.CargandoCentrado
import com.example.proyectosemestral20.ui.componentes.EtiquetaEstado
import com.example.proyectosemestral20.ui.componentes.FilaFiltros
import com.example.proyectosemestral20.viewmodel.AsistenteViewModel

/**
 * Panel de la asistente de aula.
 * Filtra el catalogo autorizado, asigna una actividad a un estudiante ficticio
 * generando un codigo temporal, y revisa el avance registrado por el
 * microservicio de resultados.
 */
@Composable
fun PantallaPanelAsistente(
    onCerrarSesion: () -> Unit,
    modelo: AsistenteViewModel = viewModel()
) {
    val estado by modelo.estado.collectAsState()
    val contexto = LocalContext.current
    val notificador = remember { Notificador(contexto) }

    LaunchedEffect(Unit) {
        modelo.cargarActividades()
        modelo.cargarAsignaciones()
    }

    // Recurso nativo: notificacion local cuando se genera un codigo nuevo.
    LaunchedEffect(estado.asignacionCreada) {
        val creada = estado.asignacionCreada
        if (creada != null) {
            notificador.notificarCodigoGenerado(creada.estudianteFicticio, creada.codigoTemporal)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Panel Asistente de Aula",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Asignacion de actividades y seguimiento pedagogico",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (estado.mensajeError != null) {
            AvisoError(
                mensaje = estado.mensajeError.orEmpty(),
                onReintentar = { modelo.cargarActividades() }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Paso 1: filtrar el catalogo autorizado
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("1. Elige la actividad", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))

                FilaFiltros(
                    titulo = "Modulo",
                    opciones = listOf(Modulos.LECTURA, Modulos.MATEMATICA),
                    seleccionada = estado.moduloFiltro,
                    onSeleccionar = modelo::cambiarFiltroModulo
                )

                Spacer(modifier = Modifier.height(10.dp))

                FilaFiltros(
                    titulo = "Curso",
                    opciones = listOf("1", "2", "3", "4"),
                    seleccionada = estado.cursoFiltro?.toString(),
                    onSeleccionar = { valor -> modelo.cambiarFiltroCurso(valor?.toIntOrNull()) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                FilaFiltros(
                    titulo = "Dificultad",
                    opciones = Dificultades.todas,
                    seleccionada = estado.dificultadFiltro,
                    onSeleccionar = modelo::cambiarFiltroDificultad
                )

                Spacer(modifier = Modifier.height(14.dp))

                when {
                    estado.cargando -> CargandoCentrado("Cargando catalogo...")

                    estado.actividades.isEmpty() -> Text(
                        text = "No hay actividades disponibles con esos filtros. " +
                                "El docente debe marcarlas como DISPONIBLE.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    else -> estado.actividades.forEach { actividad ->
                        val seleccionada = estado.actividadSeleccionada?.id == actividad.id

                        OutlinedButton(
                            onClick = { modelo.seleccionarActividad(actividad) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                width = if (seleccionada) 2.dp else 1.dp,
                                color = if (seleccionada) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    Color.LightGray
                                }
                            )
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = actividad.nombre,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${actividad.cursoRecomendado}.o basico " +
                                            "| ${actividad.dificultad.lowercase()} " +
                                            "| ${actividad.preguntas.size} preguntas",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                            if (seleccionada) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Paso 2: datos del estudiante ficticio
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("2. Datos de la sesion", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))

                CampoValidado(
                    valor = estado.estudiante,
                    onValorCambia = modelo::escribirEstudiante,
                    etiqueta = "Estudiante ficticio",
                    error = estado.errorEstudiante,
                    iconoInicial = Icons.Default.Person,
                    textoApoyo = "Solo datos ficticios, sin nombres ni RUT reales",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                CampoValidado(
                    valor = estado.intentos,
                    onValorCambia = modelo::escribirIntentos,
                    etiqueta = "Intentos permitidos",
                    error = estado.errorIntentos,
                    iconoInicial = Icons.Default.Refresh,
                    soloNumeros = true,
                    textoApoyo = "Entre 1 y 10 intentos",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = { modelo.crearAsignacion() },
                    enabled = estado.puedeAsignar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (estado.creando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Generar codigo y asignar")
                    }
                }
            }
        }

        // Codigo generado
        val creada = estado.asignacionCreada
        if (creada != null) {
            Spacer(modifier = Modifier.height(16.dp))
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Codigo para ${creada.estudianteFicticio}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = creada.codigoTemporal,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = creada.nombreActividad,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Paso 3: seguimiento
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("3. Seguimiento del avance", fontWeight = FontWeight.Bold)
            TextButton(onClick = { modelo.cargarAsignaciones() }) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Actualizar", fontSize = 12.sp)
            }
        }

        if (estado.asignaciones.isEmpty()) {
            Text(
                text = "Todavia no hay asignaciones registradas.",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        estado.asignaciones.forEach { asignacion ->
            val resumen = estado.resumenes[asignacion.id]

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = asignacion.estudianteFicticio,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        EtiquetaEstado(asignacion.estado)
                    }
                    Text(text = asignacion.nombreActividad, fontSize = 12.sp)
                    Text(
                        text = "Codigo ${asignacion.codigoTemporal} " +
                                "| Intentos ${asignacion.intentosUsados} de ${asignacion.intentosPermitidos}",
                        fontSize = 11.sp,
                        color = Color.DarkGray
                    )

                    if (resumen != null) {
                        Text(
                            text = "Correctas: ${resumen.aciertos} | Por mejorar: ${resumen.errores}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (!asignacion.observacionPedagogica.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Observacion: ${asignacion.observacionPedagogica}",
                            fontSize = 11.sp,
                            color = Color.DarkGray
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { modelo.seleccionarAsignacion(asignacion) }) {
                            Text("Observacion", fontSize = 12.sp)
                        }
                        TextButton(onClick = { modelo.finalizarAsignacion(asignacion.id) }) {
                            Icon(
                                Icons.Default.Done,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Finalizar", fontSize = 12.sp)
                        }
                        TextButton(onClick = { modelo.eliminarAsignacion(asignacion.id) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Eliminar",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Close, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cerrar Sesion")
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    // Dialogo de observacion pedagogica
    val enFoco = estado.asignacionEnFoco
    if (enFoco != null) {
        AlertDialog(
            onDismissRequest = { modelo.cerrarDetalle() },
            title = { Text("Observacion pedagogica") },
            text = {
                Column {
                    Text(
                        text = "${enFoco.estudianteFicticio} - ${enFoco.nombreActividad}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CampoValidado(
                        valor = estado.observacion,
                        onValorCambia = modelo::escribirObservacion,
                        etiqueta = "Observacion ficticia",
                        error = estado.errorObservacion,
                        lineaUnica = false,
                        maximoLineas = 4,
                        textoApoyo = "Maximo 400 caracteres, sin diagnosticos ni notas oficiales"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { modelo.guardarObservacion() },
                    enabled = !estado.guardandoObservacion
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { modelo.cerrarDetalle() }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
