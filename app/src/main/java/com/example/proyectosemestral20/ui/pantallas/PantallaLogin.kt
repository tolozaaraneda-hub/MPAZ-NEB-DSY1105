package com.example.proyectosemestral20.ui.pantallas

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectosemestral20.modelo.PerfilUsuario
import com.example.proyectosemestral20.ui.componentes.AvisoError
import com.example.proyectosemestral20.ui.componentes.CampoValidado
import com.example.proyectosemestral20.ui.theme.DegradadoSuperior
import com.example.proyectosemestral20.ui.theme.FondoClaro
import com.example.proyectosemestral20.viewmodel.LoginViewModel

/**
 * Pantalla de ingreso, registro, recuperacion de clave y edicion de perfil.
 * El estudiante entra con el codigo temporal que valida el microservicio.
 * Los demas roles pueden entrar supervisados o gestionar su cuenta desde los dialogos.
 */
@Composable
fun PantallaLogin(
    onIngreso: (PerfilUsuario, String) -> Unit,
    modelo: LoginViewModel = viewModel()
) {
    val estado by modelo.estado.collectAsState()

    var mostrarRegistro by remember { mutableStateOf(false) }
    var mostrarRecuperarClave by remember { mutableStateOf(false) }
    var mostrarEditarPerfil by remember { mutableStateOf(false) }

    LaunchedEffect(estado.mensajeExito) {
        if (estado.mensajeExito != null) {
            mostrarRegistro = false
            mostrarRecuperarClave = false
            mostrarEditarPerfil = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(colors = listOf(DegradadoSuperior, FondoClaro))
            ),
        contentAlignment = Alignment.Center
    ) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Face,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "MPAZ NEB",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Refuerzo Lectura y Matematica (1.o a 4.o Basico)",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                estado.usuarioActual?.let { usuario ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Sesion activa: ${usuario.nombre} (${usuario.perfil.etiqueta})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Selecciona perfil de acceso:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PerfilUsuario.entries.forEach { perfil ->
                        FilterChip(
                            selected = estado.perfil == perfil,
                            onClick = { modelo.cambiarPerfil(perfil) },
                            label = { Text(perfil.etiqueta) },
                            leadingIcon = {
                                if (estado.perfil == perfil) {
                                    Icon(Icons.Default.Check, contentDescription = null)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (estado.perfil == PerfilUsuario.ESTUDIANTE) {
                    CampoValidado(
                        valor = estado.codigo,
                        onValorCambia = modelo::cambiarCodigo,
                        etiqueta = "Codigo temporal de sesion",
                        error = estado.errorCodigo,
                        iconoInicial = Icons.Default.Lock,
                        soloNumeros = true,
                        textoApoyo = "Son los 4 digitos que te entrego tu asistente de aula",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (estado.mensajeError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    AvisoError(mensaje = estado.mensajeError.orEmpty())
                }

                if (estado.mensajeExito != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = estado.mensajeExito.orEmpty(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { modelo.ingresar { perfil -> onIngreso(perfil, estado.codigo) } },
                    enabled = estado.puedeIngresar,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    if (estado.cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            text = "Ingresar a la Sesion",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            modelo.limpiarMensaje()
                            mostrarRegistro = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Registrarse", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            modelo.limpiarMensaje()
                            mostrarEditarPerfil = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Editar perfil", fontSize = 12.sp)
                    }
                }

                TextButton(
                    onClick = {
                        modelo.limpiarMensaje()
                        mostrarRecuperarClave = true
                    },
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = "Recuperar contrasena",
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    if (mostrarRegistro) {
        DialogoRegistroUsuario(
            perfilInicial = estado.perfil,
            cargando = estado.cargando,
            errorActual = estado.mensajeError,
            onDismiss = {
                modelo.limpiarMensaje()
                mostrarRegistro = false
            },
            onConfirmar = { nombre, correo, clave, perfilSeleccionado ->
                modelo.registrarUsuario(
                    nombre = nombre,
                    correo = correo,
                    clave = clave,
                    perfil = perfilSeleccionado,
                    codigoTemporal = estado.codigo
                )
            }
        )
    }

    if (mostrarRecuperarClave) {
        DialogoRecuperarClave(
            correoInicial = estado.usuarioActual?.correo.orEmpty(),
            cargando = estado.cargando,
            errorActual = estado.mensajeError,
            onDismiss = {
                modelo.limpiarMensaje()
                mostrarRecuperarClave = false
            },
            onConfirmar = { correo ->
                modelo.recuperarClave(correo = correo)
            }
        )
    }

    if (mostrarEditarPerfil) {
        DialogoEditarPerfil(
            nombreInicial = estado.usuarioActual?.nombre.orEmpty(),
            correoInicial = estado.usuarioActual?.correo.orEmpty(),
            perfilInicial = estado.usuarioActual?.perfil ?: estado.perfil,
            cargando = estado.cargando,
            errorActual = estado.mensajeError,
            onDismiss = {
                modelo.limpiarMensaje()
                mostrarEditarPerfil = false
            },
            onConfirmar = { nombre, correo, perfilSeleccionado ->
                modelo.actualizarPerfil(
                    nombre = nombre,
                    correo = correo,
                    perfil = perfilSeleccionado,
                    codigoTemporal = estado.codigo
                )
            }
        )
    }
}

@Composable
private fun DialogoRegistroUsuario(
    perfilInicial: PerfilUsuario,
    cargando: Boolean,
    errorActual: String?,
    onDismiss: () -> Unit,
    onConfirmar: (nombre: String, correo: String, clave: String, perfil: PerfilUsuario) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var perfilSeleccionado by remember { mutableStateOf(perfilInicial) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar usuario") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CampoValidado(
                    valor = nombre,
                    onValorCambia = { nombre = it },
                    etiqueta = "Nombre completo",
                    error = null,
                    iconoInicial = Icons.Default.Person,
                    modifier = Modifier.fillMaxWidth()
                )
                CampoValidado(
                    valor = correo,
                    onValorCambia = { correo = it },
                    etiqueta = "Correo electronico",
                    error = null,
                    iconoInicial = Icons.Default.Email,
                    modifier = Modifier.fillMaxWidth()
                )
                CampoValidado(
                    valor = clave,
                    onValorCambia = { clave = it },
                    etiqueta = "Contrasena (min. 6 caracteres)",
                    error = null,
                    iconoInicial = Icons.Default.Lock,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Perfil:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                PerfilUsuario.entries.forEach { perfil ->
                    FilterChip(
                        selected = perfilSeleccionado == perfil,
                        onClick = { perfilSeleccionado = perfil },
                        label = { Text(perfil.etiqueta, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (errorActual != null) {
                    AvisoError(mensaje = errorActual)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmar(nombre, correo, clave, perfilSeleccionado) },
                enabled = !cargando
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !cargando) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun DialogoRecuperarClave(
    correoInicial: String,
    cargando: Boolean,
    errorActual: String?,
    onDismiss: () -> Unit,
    onConfirmar: (correo: String) -> Unit
) {
    var correo by remember { mutableStateOf(correoInicial) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Recuperar contrasena") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Ingresa el correo asociado a tu cuenta para enviar las instrucciones.",
                    fontSize = 13.sp
                )
                CampoValidado(
                    valor = correo,
                    onValorCambia = { correo = it },
                    etiqueta = "Correo electronico",
                    error = null,
                    iconoInicial = Icons.Default.Email,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorActual != null) {
                    AvisoError(mensaje = errorActual)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmar(correo) },
                enabled = !cargando
            ) {
                Text("Enviar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !cargando) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun DialogoEditarPerfil(
    nombreInicial: String,
    correoInicial: String,
    perfilInicial: PerfilUsuario,
    cargando: Boolean,
    errorActual: String?,
    onDismiss: () -> Unit,
    onConfirmar: (nombre: String, correo: String, perfil: PerfilUsuario) -> Unit
) {
    var nombre by remember { mutableStateOf(nombreInicial) }
    var correo by remember { mutableStateOf(correoInicial) }
    var perfilSeleccionado by remember { mutableStateOf(perfilInicial) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar perfil") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CampoValidado(
                    valor = nombre,
                    onValorCambia = { nombre = it },
                    etiqueta = "Nombre",
                    error = null,
                    iconoInicial = Icons.Default.Person,
                    modifier = Modifier.fillMaxWidth()
                )
                CampoValidado(
                    valor = correo,
                    onValorCambia = { correo = it },
                    etiqueta = "Correo electronico",
                    error = null,
                    iconoInicial = Icons.Default.Email,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Perfil activo:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                PerfilUsuario.entries.forEach { perfil ->
                    FilterChip(
                        selected = perfilSeleccionado == perfil,
                        onClick = { perfilSeleccionado = perfil },
                        label = { Text(perfil.etiqueta, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (errorActual != null) {
                    AvisoError(mensaje = errorActual)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmar(nombre, correo, perfilSeleccionado) },
                enabled = !cargando
            ) {
                Text("Actualizar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !cargando) {
                Text("Cancelar")
            }
        }
    )
}