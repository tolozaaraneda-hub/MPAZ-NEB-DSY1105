package com.example.proyectosemestral20.ui.pantallas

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectosemestral20.modelo.Actividad
import com.example.proyectosemestral20.modelo.Dificultades
import com.example.proyectosemestral20.modelo.EstadosActividad
import com.example.proyectosemestral20.modelo.Modulos
import com.example.proyectosemestral20.ui.componentes.AvisoError
import com.example.proyectosemestral20.ui.componentes.CampoValidado
import com.example.proyectosemestral20.ui.componentes.CargandoCentrado
import com.example.proyectosemestral20.ui.componentes.EtiquetaEstado
import com.example.proyectosemestral20.ui.componentes.FilaFiltros
import com.example.proyectosemestral20.viewmodel.DocenteViewModel
import com.example.proyectosemestral20.viewmodel.FormularioActividad

/**
 * Panel de administracion pedagogica (docente o UTP).
 * Es la pantalla que cubre el CRUD completo del catalogo contra el
 * microservicio ms-actividades: listar, crear, editar, activar o desactivar
 * y eliminar actividades con sus preguntas.
 */
@Composable
fun PantallaPanelDocente(
    onCerrarSesion: () -> Unit,
    modelo: DocenteViewModel = viewModel()
) {
    val estado by modelo.estado.collectAsState()
    var idPorEliminar by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) {
        modelo.cargarCatalogo()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Panel Administracion Pedagogica",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Catalogo de actividades de Lectura y Matematica (1.o a 4.o basico)",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (estado.mensajeError != null) {
            AvisoError(
                mensaje = estado.mensajeError.orEmpty(),
                onReintentar = { modelo.cargarCatalogo() }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (estado.mensaje != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = estado.mensaje.orEmpty(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { modelo.limpiarMensajes() }) {
                        Text("Ok", fontSize = 12.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        val formulario = estado.formulario

        if (formulario != null) {
            FormularioDeActividad(
                formulario = formulario,
                guardando = estado.guardando,
                modelo = modelo
            )
        } else {
            // Listado del catalogo con las acciones del CRUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Catalogo actual", fontWeight = FontWeight.Bold)
                TextButton(onClick = { modelo.cargarCatalogo() }) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Actualizar", fontSize = 12.sp)
                }
            }

            FilaFiltros(
                titulo = "Modulo",
                opciones = listOf(Modulos.LECTURA, Modulos.MATEMATICA),
                seleccionada = estado.moduloFiltro,
                onSeleccionar = modelo::cambiarFiltroModulo
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { modelo.abrirFormularioNuevo() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Crear actividad nueva")
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                estado.cargando -> CargandoCentrado("Cargando catalogo...")

                estado.actividades.isEmpty() -> Text(
                    text = "El catalogo esta vacio. Crea la primera actividad con el boton de arriba.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                else -> estado.actividades.forEach { actividad ->
                    TarjetaActividad(
                        actividad = actividad,
                        onEditar = { modelo.abrirFormularioEdicion(actividad) },
                        onCambiarEstado = { modelo.cambiarEstado(actividad) },
                        onEliminar = { idPorEliminar = actividad.id }
                    )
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
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    // Confirmacion antes de eliminar, para no borrar una actividad por error.
    val idEliminar = idPorEliminar
    if (idEliminar != null) {
        AlertDialog(
            onDismissRequest = { idPorEliminar = null },
            title = { Text("Eliminar actividad") },
            text = {
                Text(
                    text = "La actividad y sus preguntas se borran del microservicio. " +
                            "Esta accion no se puede deshacer.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(onClick = {
                    modelo.eliminar(idEliminar)
                    idPorEliminar = null
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { idPorEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

/** Tarjeta de una actividad del catalogo con sus acciones. */
@Composable
private fun TarjetaActividad(
    actividad: Actividad,
    onEditar: () -> Unit,
    onCambiarEstado: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = actividad.nombre,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                EtiquetaEstado(actividad.estado)
            }
            Text(
                text = "${actividad.modulo.lowercase().replaceFirstChar { it.uppercase() }} " +
                        "| ${actividad.cursoRecomendado}.o basico " +
                        "| ${actividad.dificultad.lowercase()}",
                fontSize = 11.sp,
                color = Color.DarkGray
            )
            Text(
                text = "${actividad.preguntas.size} preguntas " +
                        "| ${actividad.intentosPermitidos} intentos permitidos",
                fontSize = 11.sp,
                color = Color.Gray
            )

            if (actividad.objetivoPedagogico.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Objetivo: ${actividad.objetivoPedagogico}",
                    fontSize = 11.sp,
                    color = Color.DarkGray
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onEditar) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Editar", fontSize = 12.sp)
                }
                TextButton(onClick = onCambiarEstado) {
                    Text(
                        text = if (actividad.estado == EstadosActividad.DISPONIBLE) {
                            "Desactivar"
                        } else {
                            "Activar"
                        },
                        fontSize = 12.sp
                    )
                }
                TextButton(onClick = onEliminar) {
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

/**
 * Formulario de creacion y edicion.
 * Es el mismo formulario para las dos operaciones: si el formulario trae un id
 * en edicion se envia un PUT, y si no, un POST.
 */
@Composable
private fun FormularioDeActividad(
    formulario: FormularioActividad,
    guardando: Boolean,
    modelo: DocenteViewModel
) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (formulario.esEdicion) "Editar actividad" else "Nueva actividad",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            CampoValidado(
                valor = formulario.nombre,
                onValorCambia = modelo::escribirNombre,
                etiqueta = "Nombre de la actividad",
                error = formulario.errorNombre,
                textoApoyo = "Entre 5 y 120 caracteres",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            SelectorChips(
                titulo = "Modulo",
                opciones = listOf(Modulos.LECTURA, Modulos.MATEMATICA),
                seleccionada = formulario.modulo,
                onSeleccionar = modelo::cambiarModulo
            )

            Spacer(modifier = Modifier.height(10.dp))

            SelectorChips(
                titulo = "Dificultad",
                opciones = Dificultades.todas,
                seleccionada = formulario.dificultad,
                onSeleccionar = modelo::cambiarDificultad
            )

            Spacer(modifier = Modifier.height(10.dp))

            SelectorChips(
                titulo = "Estado",
                opciones = EstadosActividad.todos,
                seleccionada = formulario.estado,
                onSeleccionar = modelo::cambiarEstadoFormulario
            )

            Spacer(modifier = Modifier.height(10.dp))

            CampoValidado(
                valor = formulario.curso,
                onValorCambia = modelo::escribirCurso,
                etiqueta = "Curso recomendado",
                error = formulario.errorCurso,
                soloNumeros = true,
                textoApoyo = "El MVP cubre de 1 a 4 basico",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            CampoValidado(
                valor = formulario.intentos,
                onValorCambia = modelo::escribirIntentos,
                etiqueta = "Intentos permitidos",
                error = formulario.errorIntentos,
                soloNumeros = true,
                textoApoyo = "Entre 1 y 10 intentos",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            CampoValidado(
                valor = formulario.contenido,
                onValorCambia = modelo::escribirContenido,
                etiqueta = if (formulario.modulo == Modulos.LECTURA) {
                    "Texto de lectura"
                } else {
                    "Enunciado general del ejercicio"
                },
                lineaUnica = false,
                maximoLineas = 6,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            CampoValidado(
                valor = formulario.objetivoPedagogico,
                onValorCambia = modelo::escribirObjetivo,
                etiqueta = "Objetivo pedagogico",
                lineaUnica = false,
                maximoLineas = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            CampoValidado(
                valor = formulario.instrucciones,
                onValorCambia = modelo::escribirInstrucciones,
                etiqueta = "Instrucciones para el estudiante",
                lineaUnica = false,
                maximoLineas = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            EditorDePreguntas(formulario = formulario, modelo = modelo)

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { modelo.guardar() },
                    enabled = formulario.valido && !guardando,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (guardando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(if (formulario.esEdicion) "Guardar cambios" else "Crear actividad")
                    }
                }
                OutlinedButton(
                    onClick = { modelo.cerrarFormulario() },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancelar")
                }
            }
        }
    }
}

/**
 * Editor de las preguntas de la actividad.
 * Las preguntas se arman en la app y viajan junto a la actividad en el mismo
 * JSON, por eso el microservicio las guarda en cascada.
 */
@Composable
private fun EditorDePreguntas(
    formulario: FormularioActividad,
    modelo: DocenteViewModel
) {
    Text("Preguntas de la actividad", fontWeight = FontWeight.Bold, fontSize = 14.sp)
    Text(
        text = "En Lectura usa alternativas. En Matematica puedes dejar las " +
                "alternativas vacias y escribir solo el resultado correcto.",
        fontSize = 11.sp,
        color = Color.Gray
    )

    Spacer(modifier = Modifier.height(8.dp))

    formulario.preguntas.forEachIndexed { posicion, pregunta ->
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${posicion + 1}. ${pregunta.enunciado}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Correcta: ${pregunta.respuestaCorrecta}",
                        fontSize = 11.sp,
                        color = Color.DarkGray
                    )
                    if (pregunta.alternativas.isNotEmpty()) {
                        Text(
                            text = "Alternativas: ${pregunta.alternativas.joinToString(" / ")}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
                TextButton(onClick = { modelo.quitarPregunta(posicion) }) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Quitar pregunta",
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    CampoValidado(
        valor = formulario.enunciado,
        onValorCambia = modelo::escribirEnunciado,
        etiqueta = "Enunciado de la pregunta",
        error = formulario.errorPregunta,
        lineaUnica = false,
        maximoLineas = 3,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(8.dp))

    CampoValidado(
        valor = formulario.alternativaA,
        onValorCambia = modelo::escribirAlternativaA,
        etiqueta = "Alternativa A (o respuesta correcta en Matematica)",
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(6.dp))

    CampoValidado(
        valor = formulario.alternativaB,
        onValorCambia = modelo::escribirAlternativaB,
        etiqueta = "Alternativa B",
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(6.dp))

    CampoValidado(
        valor = formulario.alternativaC,
        onValorCambia = modelo::escribirAlternativaC,
        etiqueta = "Alternativa C",
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text("Alternativa correcta", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
    Spacer(modifier = Modifier.height(4.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("A", "B", "C").forEachIndexed { indice, letra ->
            FilterChip(
                selected = formulario.indiceCorrecta == indice,
                onClick = { modelo.cambiarIndiceCorrecta(indice) },
                label = { Text(letra, fontSize = 12.sp) }
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    CampoValidado(
        valor = formulario.retroalimentacion,
        onValorCambia = modelo::escribirRetroalimentacion,
        etiqueta = "Retroalimentacion",
        lineaUnica = false,
        maximoLineas = 3,
        textoApoyo = "Mensaje respetuoso que ve el estudiante al responder",
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedButton(
        onClick = { modelo.agregarPregunta() },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    ) {
        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Agregar pregunta a la actividad", fontSize = 13.sp)
    }
}

/**
 * Fila de chips de seleccion obligatoria.
 * Se diferencia de FilaFiltros porque aqui no existe la opcion Todos: el
 * formulario siempre tiene que quedar con un valor elegido.
 */
@Composable
private fun SelectorChips(
    titulo: String,
    opciones: List<String>,
    seleccionada: String,
    onSeleccionar: (String) -> Unit
) {
    Column {
        Text(titulo, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            opciones.forEach { opcion ->
                FilterChip(
                    selected = seleccionada == opcion,
                    onClick = { onSeleccionar(opcion) },
                    leadingIcon = {
                        if (seleccionada == opcion) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    },
                    label = {
                        Text(
                            text = opcion.lowercase().replaceFirstChar { it.uppercase() },
                            fontSize = 12.sp
                        )
                    }
                )
            }
        }
    }
}
