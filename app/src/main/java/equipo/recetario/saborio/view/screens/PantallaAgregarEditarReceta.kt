package equipo.recetario.saborio.view.screens

import android.content.Intent
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import equipo.recetario.saborio.model.data.usuarioMuestra
import equipo.recetario.saborio.model.domain.Usuario
import equipo.recetario.saborio.ui.theme.*
import equipo.recetario.saborio.view.components.AccionesGuardado
import equipo.recetario.saborio.view.components.BarraSuperiorAnadirReceta
import equipo.recetario.saborio.view.components.ConfiguracionPrivacidad
import equipo.recetario.saborio.view.components.EnlaceFuente
import equipo.recetario.saborio.view.components.EtiquetasReceta
import equipo.recetario.saborio.view.components.FotoPlatillo
import equipo.recetario.saborio.view.components.InformacionBasicaReceta
import equipo.recetario.saborio.view.components.ListaIngredientes
import equipo.recetario.saborio.view.components.PasosPreparacion
import equipo.recetario.saborio.viewModel.AgregarEditarRecetaViewModel
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PantallaAgregarEditarReceta(
    usuario: Usuario = usuarioMuestra,
    recetaId: String? = null,
    esEdicion: Boolean = false,
    onVolverClick: () -> Unit = {},
    onGuardarExitoso: () -> Unit = {},
    onNavigateToPerfil: () -> Unit = {},
    viewModel: AgregarEditarRecetaViewModel = viewModel()
) {
    LaunchedEffect(key1 = recetaId, key2 = esEdicion) {
        viewModel.cargarRecetaParaEditar(recetaId, esEdicion)
    }

    val nombreReceta = viewModel.nombreReceta
    val descripcionReceta = viewModel.descripcionReceta
    val listaIngredientesState = viewModel.listaIngredientes
    val listaPasosState = viewModel.listaPasos
    val etiquetasSeleccionadasState = viewModel.etiquetasSeleccionadas
    val compartirReceta = viewModel.compartirReceta
    val recetaSecreta = viewModel.recetaSecreta
    val enlaceFuenteUrl = viewModel.enlaceFuenteUrl
    val fotoDrawableRes = viewModel.fotoDrawableRes
    val fotoUri = viewModel.fotoUri
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val selectorFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val uriFoto = withContext(Dispatchers.IO) {
                        obtenerUriPersistente(context, uri)
                    }
                    viewModel.actualizarFotoSeleccionada(uriFoto)
                } catch (_: IOException) {
                    viewModel.mostrarErrorFoto("No se pudo guardar la foto seleccionada")
                } catch (_: SecurityException) {
                    viewModel.mostrarErrorFoto("No se pudo acceder a la foto seleccionada")
                }
            }
        }
    }
    val seleccionarFoto = { selectorFoto.launch(arrayOf("image/*")) }

    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        topBar = {
            // 1. BARRA SUPERIOR
            BarraSuperiorAnadirReceta(
                titulo = if (esEdicion) "Editar Receta" else "Crear Receta",
                usuario = usuario,
                onVolverClick = onVolverClick,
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

                viewModel.errorGeneral?.let { errorMsg ->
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
                                onNombreChange = { viewModel.actualizarNombre(it) },
                                descripcion = descripcionReceta,
                                onDescripcionChange = { viewModel.actualizarDescripcion(it) }
                            )
                            viewModel.errorNombre?.let { MensajeErrorCampo(it) }
                            viewModel.errorDescripcion?.let { MensajeErrorCampo(it) }

                            ListaIngredientes(
                                ingredientes = listaIngredientesState,
                                onAddIngrediente = { viewModel.agregarIngrediente(it) },
                                onDeleteIngrediente = { viewModel.eliminarIngrediente(it) }
                            )
                            viewModel.errorIngredientes?.let { MensajeErrorCampo(it) }

                            PasosPreparacion(
                                pasos = listaPasosState,
                                onAddPaso = { viewModel.agregarPaso(it) },
                                onDeletePaso = { viewModel.eliminarPaso(it) }
                            )
                            viewModel.errorPasos?.let { MensajeErrorCampo(it) }
                        }

                        // Columna Derecha: Foto, Etiquetas, Enlace y Privacidad
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(spacingBetween)
                        ) {
                            FotoPlatillo(
                                fotoDrawableRes = fotoDrawableRes,
                                fotoUri = fotoUri,
                                onFotoLoadError = { viewModel.actualizarFotoSeleccionada(null) },
                                onSubirFotoClick = seleccionarFoto
                            )
                            viewModel.errorFoto?.let { MensajeErrorCampo(it) }

                            EtiquetasReceta(
                                etiquetasSeleccionadas = etiquetasSeleccionadasState,
                                onToggleEtiqueta = { viewModel.alternarEtiqueta(it) },
                                onAddCustomEtiqueta = { viewModel.agregarEtiquetaPersonalizada(it) }
                            )
                            viewModel.errorEtiquetas?.let { MensajeErrorCampo(it) }

                            EnlaceFuente(
                                url = enlaceFuenteUrl,
                                onUrlChange = { viewModel.actualizarEnlaceFuente(it) }
                            )
                            viewModel.errorEnlaceFuente?.let { MensajeErrorCampo(it) }

                            ConfiguracionPrivacidad(
                                compartirReceta = compartirReceta,
                                onCompartirChange = { viewModel.actualizarCompartirReceta(it) },
                                recetaSecreta = recetaSecreta,
                                onSecretaChange = { viewModel.actualizarRecetaSecreta(it) }
                            )
                        }
                    }
                } else {
                    // --- ORDEN STRICTO DEL STORYBOARD ---

                    // 2. NOMBRE DE LA RECETA Y DESCRIPCIÓN BREVE
                    InformacionBasicaReceta(
                        nombre = nombreReceta,
                        onNombreChange = { viewModel.actualizarNombre(it) },
                        descripcion = descripcionReceta,
                        onDescripcionChange = { viewModel.actualizarDescripcion(it) }
                    )
                    viewModel.errorNombre?.let { MensajeErrorCampo(it) }
                    viewModel.errorDescripcion?.let { MensajeErrorCampo(it) }

                    // 3. INGREDIENTES
                    ListaIngredientes(
                        ingredientes = listaIngredientesState,
                        onAddIngrediente = { viewModel.agregarIngrediente(it) },
                        onDeleteIngrediente = { viewModel.eliminarIngrediente(it) }
                    )
                    viewModel.errorIngredientes?.let { MensajeErrorCampo(it) }

                    // 4. PASOS DE PREPARACIÓN
                    PasosPreparacion(
                        pasos = listaPasosState,
                        onAddPaso = { viewModel.agregarPaso(it) },
                        onDeletePaso = { viewModel.eliminarPaso(it) }
                    )
                    viewModel.errorPasos?.let { MensajeErrorCampo(it) }

                    // 5. FOTO DEL PLATILLO
                    FotoPlatillo(
                        fotoDrawableRes = fotoDrawableRes,
                        fotoUri = fotoUri,
                        onFotoLoadError = { viewModel.actualizarFotoSeleccionada(null) },
                        onSubirFotoClick = seleccionarFoto
                    )
                    viewModel.errorFoto?.let { MensajeErrorCampo(it) }

                    // 6. ETIQUETAS DE LA RECETA
                    EtiquetasReceta(
                        etiquetasSeleccionadas = etiquetasSeleccionadasState,
                        onToggleEtiqueta = { viewModel.alternarEtiqueta(it) },
                        onAddCustomEtiqueta = { viewModel.agregarEtiquetaPersonalizada(it) }
                    )
                    viewModel.errorEtiquetas?.let { MensajeErrorCampo(it) }

                    // 7. ENLACE A LA FUENTE ORIGINAL
                    EnlaceFuente(
                        url = enlaceFuenteUrl,
                        onUrlChange = { viewModel.actualizarEnlaceFuente(it) }
                    )
                    viewModel.errorEnlaceFuente?.let { MensajeErrorCampo(it) }

                    // 8. CONFIGURACIÓN DE PRIVACIDAD (COMPARTIR Y SECTETA)
                    ConfiguracionPrivacidad(
                        compartirReceta = compartirReceta,
                        onCompartirChange = { viewModel.actualizarCompartirReceta(it) },
                        recetaSecreta = recetaSecreta,
                        onSecretaChange = { viewModel.actualizarRecetaSecreta(it) }
                    )
                }

                // 9. BOTÓN DE GUARDAR Y DESCARTAR CAMBIOS
                AccionesGuardado(
                    onGuardarClick = {
                        viewModel.guardarReceta(usuario.id.toIntOrNull() ?: 0) { exito ->
                            if (exito) onGuardarExitoso()
                        }
                    },
                    onDescartarClick = {
                        onVolverClick()
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

private fun obtenerUriPersistente(context: Context, uri: Uri): String {
    try {
        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
        return uri.toString()
    } catch (_: SecurityException) {
        return copiarFotoAlAlmacenamientoPrivado(context, uri)
    } catch (_: IllegalArgumentException) {
        return copiarFotoAlAlmacenamientoPrivado(context, uri)
    }
}

private fun copiarFotoAlAlmacenamientoPrivado(context: Context, uri: Uri): String {
    val directorio = File(context.filesDir, "fotos_recetas")
    if (!directorio.exists() && !directorio.mkdirs()) {
        throw IOException("No se pudo crear el directorio de fotos")
    }

    val archivo = File(directorio, "${UUID.randomUUID()}.img")
    try {
        val entrada = context.contentResolver.openInputStream(uri)
            ?: throw IOException("No se pudo abrir la imagen seleccionada")
        entrada.use { input ->
            archivo.outputStream().use { output -> input.copyTo(output) }
        }
        return Uri.fromFile(archivo).toString()
    } catch (error: IOException) {
        archivo.delete()
        throw error
    } catch (error: SecurityException) {
        archivo.delete()
        throw error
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
        PantallaAgregarEditarReceta()
    }
}
