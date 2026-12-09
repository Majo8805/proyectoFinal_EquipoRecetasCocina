package equipo.recetario.saborio.view.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import java.io.File
import java.io.IOException
import java.util.UUID
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import equipo.recetario.saborio.R
import equipo.recetario.saborio.model.domain.Usuario
import equipo.recetario.saborio.ui.theme.Orange
import equipo.recetario.saborio.ui.theme.PlusJakartaSans
import equipo.recetario.saborio.ui.theme.WhiteText
import equipo.recetario.saborio.utilities.codificarImagenBase64
import equipo.recetario.saborio.view.components.FotoPerfilAvatar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log
import kotlinx.coroutines.CancellationException

@Composable
fun EditarPerfilScreen(
    usuario: Usuario,
    onGuardarClick: (Usuario, (Boolean, String?) -> Unit) -> Unit,
    onCancelarClick: () -> Unit
) {
    var nombre by remember { mutableStateOf(usuario.nombre) }
    var descripcion by remember { mutableStateOf(usuario.descripcionUsuario) }
    var fechaNacimiento by remember { mutableStateOf(usuario.fechaNacimiento) }
    var genero by remember { mutableStateOf(usuario.genero) }
    var fotoUri by remember { mutableStateOf(usuario.fotoUri) }
    var guardando by remember { mutableStateOf(false) }
    var procesandoFoto by remember { mutableStateOf(false) }
    var errorGuardado by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var mostrarOpcionesFoto by remember { mutableStateOf(false) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        if (exito && tempCameraUri != null) {
            procesandoFoto = true
            errorGuardado = null
            scope.launch {
                try {
                    fotoUri = withContext(Dispatchers.IO) {
                        codificarImagenBase64(context, tempCameraUri.toString())
                    }
                } catch (_: Exception) {
                    errorGuardado = "No se pudo procesar la foto tomada."
                } finally {
                    procesandoFoto = false
                }
            }
        }
    }

    val selectorFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            procesandoFoto = true
            errorGuardado = null
            scope.launch {
                try {
                    fotoUri = withContext(Dispatchers.IO) {
                        codificarImagenBase64(context, uri.toString())
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: IOException) {
                    errorGuardado = e.message ?: "No se pudo procesar la imagen seleccionada."
                } catch (e: SecurityException) {
                    Log.w("EditarPerfil", "Sin permiso de lectura", e)
                    errorGuardado = "No se tienen permisos para leer la imagen seleccionada."
                } catch (e: IllegalArgumentException) {
                    errorGuardado = "El archivo seleccionado no es una imagen válida."
                } catch (e: Exception) {
                    Log.e("EditarPerfil", "Error inesperado al procesar la foto", e)
                    errorGuardado = "No se pudo procesar la imagen seleccionada."
                } finally {
                    procesandoFoto = false
                }
            }
        }
    }

    val abrirCamara = {
        try {
            val archivo = File(context.cacheDir, "camara_${UUID.randomUUID()}.jpg")
            val uri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                archivo
            )
            tempCameraUri = uri
            launcherCamara.launch(uri)
        } catch (_: Exception) {
        }
    }

    val seleccionarFoto = { mostrarOpcionesFoto = true }

    if (mostrarOpcionesFoto) {
        AlertDialog(
            onDismissRequest = { mostrarOpcionesFoto = false },
            title = { Text("Foto de perfil", fontWeight = FontWeight.Bold) },
            text = { Text("¿De dónde deseas seleccionar tu foto de perfil?") },
            confirmButton = {
                Button(onClick = {
                    mostrarOpcionesFoto = false
                    abrirCamara()
                }) {
                    Text("📷 Tomar foto")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    mostrarOpcionesFoto = false
                    selectorFoto.launch("image/*")
                }) {
                    Text("🖼️ De la galería")
                }
            }
        )
    }

    val hayCambiosSinGuardar = nombre != usuario.nombre ||
            descripcion != usuario.descripcionUsuario ||
            fechaNacimiento != usuario.fechaNacimiento ||
            genero != usuario.genero ||
            fotoUri != usuario.fotoUri

    var mostrarDialogoConfirmacion by remember { mutableStateOf(false) }

    val intentarCancelar = {
        if (hayCambiosSinGuardar) {
            mostrarDialogoConfirmacion = true
        } else {
            onCancelarClick()
        }
    }

    BackHandler(enabled = hayCambiosSinGuardar) {
        mostrarDialogoConfirmacion = true
    }

    if (mostrarDialogoConfirmacion) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoConfirmacion = false },
            title = {
                Text(
                    text = "¿Descartar cambios?",
                    fontWeight = FontWeight.Bold,
                    fontFamily = PlusJakartaSans
                )
            },
            text = {
                Text(
                    text = "¿Estás seguro de que deseas salir? Se perderán los cambios realizados en tu perfil.",
                    fontFamily = PlusJakartaSans
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoConfirmacion = false
                        onCancelarClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Descartar cambios")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { mostrarDialogoConfirmacion = false }
                ) {
                    Text("Continuar editando")
                }
            }
        )
    }

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Editar datos personales", fontSize = 24.sp, fontWeight = FontWeight.Bold)

            // Selector y Foto de Perfil
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                FotoPerfilAvatar(
                    fotoPerfilRes = usuario.fotoPerfil,
                    fotoUri = fotoUri,
                    modifier = Modifier
                        .size(110.dp)
                        .clickable { seleccionarFoto() }
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Orange)
                        .clickable { seleccionarFoto() }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.photo_camera_24px),
                        contentDescription = "Cambiar foto de perfil",
                        tint = WhiteText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            errorGuardado?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
            if (procesandoFoto) {
                Text(
                    text = "Procesando imagen…",
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = fechaNacimiento,
                onValueChange = { fechaNacimiento = it },
                label = { Text("Fecha de nacimiento") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = genero,
                onValueChange = { genero = it },
                label = { Text("Género") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = usuario.correo,
                onValueChange = {},
                label = { Text("Correo electrónico") },
                enabled = false,
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                supportingText = { Text("El correo electrónico no se puede modificar.") }
            )

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    enabled = nombre.isNotBlank() && !guardando && !procesandoFoto,
                    onClick = {
                        guardando = true
                        errorGuardado = null
                        onGuardarClick(
                            usuario.copy(
                                nombre = nombre.trim(),
                                descripcionUsuario = descripcion.trim(),
                                fechaNacimiento = fechaNacimiento.trim(),
                                genero = genero.trim(),
                                fotoUri = fotoUri
                            )
                        ) { exito, error ->
                            guardando = false
                            if (exito) {
                                errorGuardado = null
                            } else {
                                errorGuardado = error ?: "No se pudieron guardar los cambios."
                            }
                        }

                    }
                ) {
                    if (guardando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Guardar")
                    }
                }
                OutlinedButton(
                    enabled = !guardando,
                    onClick = intentarCancelar
                ) { Text("Cancelar") }
            }
        }
    }
}
