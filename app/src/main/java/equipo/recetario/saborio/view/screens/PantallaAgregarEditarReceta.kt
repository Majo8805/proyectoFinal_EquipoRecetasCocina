package equipo.recetario.saborio.view.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import equipo.recetario.saborio.R
import equipo.recetario.saborio.model.domain.Usuario
import equipo.recetario.saborio.ui.theme.*
import equipo.recetario.saborio.view.components.AccionesGuardado
import equipo.recetario.saborio.view.components.BarraSuperiorAnadirReceta
import equipo.recetario.saborio.view.components.ConfiguracionPrivacidad
import equipo.recetario.saborio.view.components.EnlaceFuente
import equipo.recetario.saborio.view.components.EtiquetasReceta
import equipo.recetario.saborio.view.components.FotoPlatillo
import equipo.recetario.saborio.view.components.InformacionBasicaReceta
import equipo.recetario.saborio.view.components.IngredienteItem
import equipo.recetario.saborio.view.components.ListaIngredientes
import equipo.recetario.saborio.view.components.PasosPreparacion
import equipo.recetario.saborio.utilities.contextViewModel
import equipo.recetario.saborio.viewModel.AgregarEditarRecetaViewModel
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import androidx.core.content.FileProvider

private val usuarioDefault = Usuario(
    id = "1",
    nombre = "Mi Usuario",
    correo = "usuario@saborio.com",
    fechaNacimiento = "01/01/2000",
    genero = "Otro",
    fotoPerfil = R.drawable.avatar_default
)

@Composable
fun PantallaAgregarEditarReceta(
    usuario: Usuario = usuarioDefault,
    recetaId: String? = null,
    esEdicion: Boolean = false,
    onVolverClick: () -> Unit = {},
    onGuardarExitoso: () -> Unit = {},
    onNavigateToPerfil: () -> Unit = {},
    viewModel: AgregarEditarRecetaViewModel = contextViewModel {
        AgregarEditarRecetaViewModel(it)
    }
) {
    LaunchedEffect(key1 = recetaId, key2 = esEdicion) {
        viewModel.cargarRecetaParaEditar(recetaId, esEdicion)
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var mostrarOpcionesFoto by remember { mutableStateOf(false) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        if (exito && tempCameraUri != null) {
            viewModel.actualizarFotoSeleccionada(tempCameraUri.toString())
        }
    }

    val launcherGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val uriPersistente = withContext(Dispatchers.IO) {
                        obtenerUriPersistenteFotoReceta(context, uri)
                    }
                    viewModel.actualizarFotoSeleccionada(uriPersistente)
                } catch (_: Exception) {
                    viewModel.actualizarFotoSeleccionada(uri.toString())
                }
            }
        }
    }

    val abrirCamara = {
        try {
            val archivo = File(context.cacheDir, "camara_${UUID.randomUUID()}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                archivo
            )
            tempCameraUri = uri
            launcherCamara.launch(uri)
        } catch (_: Exception) {
        }
    }

    val seleccionarFoto = {
        mostrarOpcionesFoto = true
    }

    if (mostrarOpcionesFoto) {
        AlertDialog(
            onDismissRequest = { mostrarOpcionesFoto = false },
            title = { Text("Foto de la receta", fontWeight = FontWeight.Bold) },
            text = { Text("¿De dónde deseas seleccionar la foto para la receta?") },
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
                    launcherGaleria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Text("🖼️ De la galería")
                }
            }
        )
    }

    PantallaAgregarEditarRecetaContent(
        usuario = usuario,
        esEdicion = esEdicion,
        nombreReceta = viewModel.nombreReceta,
        onNombreChange = { viewModel.actualizarNombre(it) },
        descripcionReceta = viewModel.descripcionReceta,
        onDescripcionChange = { viewModel.actualizarDescripcion(it) },
        listaIngredientesState = viewModel.listaIngredientes,
        onAddIngrediente = { viewModel.agregarIngrediente(it) },
        onDeleteIngrediente = { viewModel.eliminarIngrediente(it) },
        listaPasosState = viewModel.listaPasos,
        onAddPaso = { viewModel.agregarPaso(it) },
        onUpdatePaso = { index, text -> viewModel.actualizarPaso(index, text) },
        onDeletePaso = { viewModel.eliminarPaso(it) },
        etiquetasSeleccionadasState = viewModel.etiquetasSeleccionadas,
        onToggleEtiqueta = { viewModel.alternarEtiqueta(it) },
        onAddCustomEtiqueta = { viewModel.agregarEtiquetaPersonalizada(it) },
        compartirReceta = viewModel.compartirReceta,
        onCompartirChange = { viewModel.actualizarCompartirReceta(it) },
        recetaSecreta = viewModel.recetaSecreta,
        onSecretaChange = { viewModel.actualizarRecetaSecreta(it) },
        enlaceFuenteUrl = viewModel.enlaceFuenteUrl,
        onUrlChange = { viewModel.actualizarEnlaceFuente(it) },
        fotoDrawableRes = viewModel.fotoDrawableRes,
        fotoUri = viewModel.fotoUri,
        onFotoLoadError = { viewModel.actualizarFotoSeleccionada(null) },
        onSubirFotoClick = seleccionarFoto,
        errorGeneral = viewModel.errorGeneral,
        errorNombre = viewModel.errorNombre,
        errorDescripcion = viewModel.errorDescripcion,
        errorIngredientes = viewModel.errorIngredientes,
        errorPasos = viewModel.errorPasos,
        errorEtiquetas = viewModel.errorEtiquetas,
        errorEnlaceFuente = viewModel.errorEnlaceFuente,
        errorFoto = viewModel.errorFoto,
        onVolverClick = onVolverClick,
        onNavigateToPerfil = onNavigateToPerfil,
        onGuardarClick = {
            val idUsuarioInt = usuario.id.toIntOrNull() ?: 1
            viewModel.guardarReceta(idUsuario = idUsuarioInt) { exito ->
                if (exito) {
                    onGuardarExitoso()
                }
            }
        }
    )
}

@Composable
fun PantallaAgregarEditarRecetaContent(
    usuario: Usuario = usuarioDefault,
    esEdicion: Boolean = false,
    nombreReceta: String = "",
    onNombreChange: (String) -> Unit = {},
    descripcionReceta: String = "",
    onDescripcionChange: (String) -> Unit = {},
    listaIngredientesState: List<IngredienteItem> = emptyList(),
    onAddIngrediente: (IngredienteItem) -> Boolean = { true },
    onDeleteIngrediente: (IngredienteItem) -> Unit = {},
    listaPasosState: List<String> = emptyList(),
    onAddPaso: (String) -> Boolean = { true },
    onUpdatePaso: (Int, String) -> Unit = { _, _ -> },
    onDeletePaso: (Int) -> Unit = {},
    etiquetasSeleccionadasState: List<String> = emptyList(),
    onToggleEtiqueta: (String) -> Unit = {},
    onAddCustomEtiqueta: (String) -> Boolean = { true },
    compartirReceta: Boolean = true,
    onCompartirChange: (Boolean) -> Unit = {},
    recetaSecreta: Boolean = false,
    onSecretaChange: (Boolean) -> Unit = {},
    enlaceFuenteUrl: String = "",
    onUrlChange: (String) -> Unit = {},
    fotoDrawableRes: Int? = null,
    fotoUri: String? = null,
    onFotoLoadError: () -> Unit = {},
    onSubirFotoClick: () -> Unit = {},
    errorGeneral: String? = null,
    errorNombre: String? = null,
    errorDescripcion: String? = null,
    errorIngredientes: String? = null,
    errorPasos: String? = null,
    errorEtiquetas: String? = null,
    errorEnlaceFuente: String? = null,
    errorFoto: String? = null,
    onVolverClick: () -> Unit = {},
    onNavigateToPerfil: () -> Unit = {},
    onGuardarClick: () -> Unit = {}
) {
    val hayCambiosSinGuardar = nombreReceta.isNotBlank() ||
            descripcionReceta.isNotBlank() ||
            listaIngredientesState.isNotEmpty() ||
            listaPasosState.isNotEmpty() ||
            etiquetasSeleccionadasState.isNotEmpty() ||
            fotoUri != null ||
            enlaceFuenteUrl.isNotBlank()

    var mostrarDialogoConfirmacion by remember { mutableStateOf(false) }

    val intentarRegresar = {
        if (hayCambiosSinGuardar) {
            mostrarDialogoConfirmacion = true
        } else {
            onVolverClick()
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
                    text = "¿Salir sin guardar?",
                    fontWeight = FontWeight.Bold,
                    fontFamily = PlusJakartaSans
                )
            },
            text = {
                Text(
                    text = "¿Estás seguro de querer irte para atrás? Se perderán los cambios que estabas haciendo.",
                    fontFamily = PlusJakartaSans
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoConfirmacion = false
                        onVolverClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Salir sin guardar")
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

    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        topBar = {
            // 1. BARRA SUPERIOR
            BarraSuperiorAnadirReceta(
                titulo = if (esEdicion) "Editar Receta" else "Crear Receta",
                usuario = usuario,
                onVolverClick = intentarRegresar,
                onNavigateToPerfil = onNavigateToPerfil
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            val isTabletOrWide = maxWidth >= 600.dp
            val paddingHorizontal = if (isTabletOrWide) 24.dp else 16.dp
            val spacingBetween = if (isTabletOrWide) 20.dp else 16.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = paddingHorizontal, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(spacingBetween),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                errorGeneral?.let { errorMsg ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMsg,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (isTabletOrWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Columna Izquierda: Información Básica, Ingredientes y Pasos
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(spacingBetween)
                        ) {
                            InformacionBasicaReceta(
                                nombre = nombreReceta,
                                onNombreChange = onNombreChange,
                                descripcion = descripcionReceta,
                                onDescripcionChange = onDescripcionChange
                            )
                            errorNombre?.let { MensajeErrorCampo(it) }
                            errorDescripcion?.let { MensajeErrorCampo(it) }

                            ListaIngredientes(
                                ingredientes = listaIngredientesState,
                                onAddIngrediente = { onAddIngrediente(it) },
                                onDeleteIngrediente = onDeleteIngrediente
                            )
                            errorIngredientes?.let { MensajeErrorCampo(it) }

                            PasosPreparacion(
                                pasos = listaPasosState,
                                onAddPaso = { onAddPaso(it) },
                                onUpdatePaso = onUpdatePaso,
                                onDeletePaso = onDeletePaso
                            )
                            errorPasos?.let { MensajeErrorCampo(it) }
                        }

                        // Columna Derecha: Foto, Etiquetas, Enlace y Privacidad
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(spacingBetween)
                        ) {
                            FotoPlatillo(
                                fotoDrawableRes = fotoDrawableRes,
                                fotoUri = fotoUri,
                                onFotoLoadError = onFotoLoadError,
                                onSubirFotoClick = onSubirFotoClick
                            )
                            errorFoto?.let { MensajeErrorCampo(it) }

                            EtiquetasReceta(
                                etiquetasSeleccionadas = etiquetasSeleccionadasState,
                                onToggleEtiqueta = onToggleEtiqueta,
                                onAddCustomEtiqueta = { onAddCustomEtiqueta(it) }
                            )
                            errorEtiquetas?.let { MensajeErrorCampo(it) }

                            EnlaceFuente(
                                url = enlaceFuenteUrl,
                                onUrlChange = onUrlChange
                            )
                            errorEnlaceFuente?.let { MensajeErrorCampo(it) }

                            ConfiguracionPrivacidad(
                                compartirReceta = compartirReceta,
                                onCompartirChange = onCompartirChange,
                                recetaSecreta = recetaSecreta,
                                onSecretaChange = onSecretaChange
                            )
                        }
                    }
                } else {
                    // --- ORDEN STRICTO DEL STORYBOARD ---

                    // 2. NOMBRE DE LA RECETA Y DESCRIPCIÓN BREVE
                    InformacionBasicaReceta(
                        nombre = nombreReceta,
                        onNombreChange = onNombreChange,
                        descripcion = descripcionReceta,
                        onDescripcionChange = onDescripcionChange
                    )
                    errorNombre?.let { MensajeErrorCampo(it) }
                    errorDescripcion?.let { MensajeErrorCampo(it) }

                    // 3. INGREDIENTES
                    ListaIngredientes(
                        ingredientes = listaIngredientesState,
                        onAddIngrediente = { onAddIngrediente(it) },
                        onDeleteIngrediente = onDeleteIngrediente
                    )
                    errorIngredientes?.let { MensajeErrorCampo(it) }

                    // 4. PASOS DE PREPARACIÓN
                    PasosPreparacion(
                        pasos = listaPasosState,
                        onAddPaso = { onAddPaso(it) },
                        onUpdatePaso = onUpdatePaso,
                        onDeletePaso = onDeletePaso
                    )
                    errorPasos?.let { MensajeErrorCampo(it) }

                    // 5. FOTO DEL PLATILLO
                    FotoPlatillo(
                        fotoDrawableRes = fotoDrawableRes,
                        fotoUri = fotoUri,
                        onFotoLoadError = onFotoLoadError,
                        onSubirFotoClick = onSubirFotoClick
                    )
                    errorFoto?.let { MensajeErrorCampo(it) }

                    // 6. ETIQUETAS DE LA RECETA
                    EtiquetasReceta(
                        etiquetasSeleccionadas = etiquetasSeleccionadasState,
                        onToggleEtiqueta = onToggleEtiqueta,
                        onAddCustomEtiqueta = { onAddCustomEtiqueta(it) }
                    )
                    errorEtiquetas?.let { MensajeErrorCampo(it) }

                    // 7. ENLACE A LA FUENTE ORIGINAL
                    EnlaceFuente(
                        url = enlaceFuenteUrl,
                        onUrlChange = onUrlChange
                    )
                    errorEnlaceFuente?.let { MensajeErrorCampo(it) }

                    // 8. CONFIGURACIÓN DE PRIVACIDAD (COMPARTIR Y SECTETA)
                    ConfiguracionPrivacidad(
                        compartirReceta = compartirReceta,
                        onCompartirChange = onCompartirChange,
                        recetaSecreta = recetaSecreta,
                        onSecretaChange = onSecretaChange
                    )
                }

                // 9. BOTÓN DE GUARDAR
                AccionesGuardado(
                    onGuardarClick = onGuardarClick
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun MensajeErrorCampo(mensaje: String) {
    Text(
        text = mensaje,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun PantallaAgregarEditarRecetaPreview() {
    SaborioTheme {
        PantallaAgregarEditarRecetaContent()
    }
}

private fun obtenerUriPersistenteFotoReceta(context: Context, uri: Uri): String {
    val directorio = File(context.filesDir, "fotos_recetas")
    if (!directorio.exists() && !directorio.mkdirs()) {
        throw IOException("No se pudo crear el directorio de fotos de recetas")
    }
    val mimeType = context.contentResolver.getType(uri)
        ?: throw IOException("No se pudo determinar el formato de la foto")
    val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
        ?: throw IOException("El formato de la foto no es compatible")
    val archivo = File(directorio, "${UUID.randomUUID()}.$extension")
    context.contentResolver.openInputStream(uri)?.use { input ->
        archivo.outputStream().use { output -> input.copyTo(output) }
    } ?: throw IOException("No se pudo leer la foto seleccionada")
    return Uri.fromFile(archivo).toString()
}
