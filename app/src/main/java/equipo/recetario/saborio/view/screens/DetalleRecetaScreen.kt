package equipo.recetario.saborio.view.screens

import android.content.Intent
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import equipo.recetario.saborio.R
import equipo.recetario.saborio.model.domain.Ingrediente
import equipo.recetario.saborio.model.domain.Receta
import equipo.recetario.saborio.model.domain.Usuario
import equipo.recetario.saborio.ui.theme.Epilogue
import equipo.recetario.saborio.ui.theme.Orange
import equipo.recetario.saborio.ui.theme.PlusJakartaSans
import equipo.recetario.saborio.view.components.BarraSuperiorDetalle
import equipo.recetario.saborio.view.components.EtiquetaEstrellas
import equipo.recetario.saborio.view.components.EtiquetaTag
import equipo.recetario.saborio.view.components.ImagenReceta
import equipo.recetario.saborio.utilities.contextViewModel
import equipo.recetario.saborio.viewModel.RecetasViewModel
import java.util.Locale

@Composable
fun DetalleRecetaRoute(
    usuario: Usuario,
    recetaId: String,
    onEditarClick: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: RecetasViewModel = contextViewModel { RecetasViewModel(it) }
) {
    val idUsuario = usuario.id.toIntOrNull() ?: 0
    val receta by remember(recetaId, idUsuario) {
        viewModel.observarReceta(recetaId, idUsuario)
    }.collectAsState(initial = null)

    val recetaActual = receta
    if (recetaActual == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No se encontró la receta",
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    } else {
        detalleRecetaScreen(
            usuario = usuario,
            receta = recetaActual,
            esPropia = recetaActual.idAutor == idUsuario,
            viewModel = viewModel,
            onEditarClick = onEditarClick,
            onNavigateBack = onNavigateBack
        )
    }
}

@Composable
fun detalleRecetaScreen(
    usuario: Usuario,
    receta: Receta,
    esPropia: Boolean,
    viewModel: RecetasViewModel = contextViewModel { RecetasViewModel(it) },
    onEditarClick: (String) -> Unit = {},
    onNavigateBack: () -> Unit = {}
) {
    val idUsuario = usuario.id.toIntOrNull() ?: 0
    val recetaActual = receta
    val guardada = recetaActual.esGuardada
    val miCalificacion by remember(receta.id, idUsuario) {
        viewModel.observarMiCalificacion(idUsuario, receta.id)
    }.collectAsState(initial = null)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        item {
            BarraSuperiorDetalle(
                usuario = usuario,
                onNavigateToPerfil = {},
                onNavigateBack = onNavigateBack
            )
        }

        item {
            heroReceta(recetaActual)
        }

        item {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                encabezadoAutor(
                    usuario = usuario,
                    receta = recetaActual,
                    esPropia = esPropia,
                    guardada = guardada,
                    onAccionClick = {
                        if (esPropia) {
                            onEditarClick(receta.id)
                        } else {
                            viewModel.cambiarEstadoGuardado(idUsuario, recetaActual)
                        }
                    }
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                tituloReceta(
                    recetaActual
                )

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                seccionIngredientes(
                    recetaActual
                )

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                seccionPreparacion(
                    recetaActual
                )

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                enlaceReceta(
                    recetaActual
                )

                if (!recetaActual.enlaceWeb.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(24.dp))
                }

                if (esPropia) {
                    seccionCalificacionPropia(recetaActual)
                } else {
                    seccionCalificacion(
                        receta = recetaActual,
                        miCalificacion = miCalificacion ?: 0,
                        onCalificar = { puntos -> viewModel.calificar(idUsuario, recetaActual, puntos) }
                    )
                }

                Spacer(
                    modifier = Modifier.height(32.dp)
                )
            }
        }
    }
}

@Composable
fun seccionCalificacion(
    receta: Receta,
    miCalificacion: Int,
    onCalificar: (Int) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = String.format(Locale.getDefault(), "%.1f", receta.calificacion),
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(
                modifier = Modifier.width(6.dp)
            )

            RatingStars(
                calificacion = receta.calificacion,
                starSize = 20.dp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Toca las estrellas para calificar esta receta",
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(5) { index ->
                        Text(
                            text = if (index < miCalificacion) "★" else "☆",
                            modifier = Modifier.clickable { onCalificar(index + 1) },
                            fontSize = 30.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun normalizarUrl(url: String): String {
    val urlLimpia = url.trim()
    return if (!urlLimpia.startsWith("http://") && !urlLimpia.startsWith("https://")) {
        "https://$urlLimpia"
    } else {
        urlLimpia
    }
}

private fun obtenerDominioLimpio(url: String): String {
    return try {
        val urlLimpia = url.trim()
            .removePrefix("http://")
            .removePrefix("https://")
            .removePrefix("www.")
        val dominio = urlLimpia.substringBefore("/").substringBefore("?")
        if (dominio.isNotBlank()) dominio else url
    } catch (_: Exception) {
        url
    }
}

@Composable
fun enlaceReceta(
    receta: Receta
) {
    receta.enlaceWeb?.takeIf { it.isNotBlank() }?.let { enlaceRaw ->
        val uriHandler = LocalUriHandler.current
        val urlCompleta = normalizarUrl(enlaceRaw)
        val dominioMostrado = obtenerDominioLimpio(enlaceRaw)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable {
                    try {
                        uriHandler.openUri(urlCompleta)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                },
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.link_24),
                        contentDescription = "Enlace",
                        modifier = Modifier.size(20.dp),
                        colorFilter = ColorFilter.tint(Orange)
                    )

                    Text(
                        text = "Ver receta original en",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = dominioMostrado,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Orange,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Image(
                    painter = painterResource(R.drawable.open_in_new_24),
                    contentDescription = "Abrir enlace",
                    modifier = Modifier.size(20.dp),
                    colorFilter = ColorFilter.tint(Orange)
                )
            }
        }
    }
}

@Composable
fun numeroPaso(
    numeroPaso: Int
) {

    Box(
        modifier = Modifier
            .size(34.dp)
            .background(
                Orange, CircleShape
            ), contentAlignment = Alignment.Center
    ) {

        Text(
            text = numeroPaso.toString(),
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun pasoPreparacionItem(
    numeroPaso: Int, descripcion: String
) {

    Row {

        numeroPaso(
            numeroPaso = numeroPaso
        )

        Spacer(
            modifier = Modifier.width(12.dp)
        )

        Column {

            Text(
                text = "Paso $numeroPaso",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = descripcion,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun seccionPreparacion(
    receta: Receta
) {

    Text(
        text = "Preparación",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
    )

    Spacer(
        modifier = Modifier.height(12.dp)
    )

    receta.pasosPreparacion.forEachIndexed { index, paso ->

        pasoPreparacionItem(
            numeroPaso = index + 1, descripcion = paso
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )
    }
}

@Composable
fun puntoIngrediente() {

    Box(
        modifier = Modifier
            .size(26.dp)
            .background(Color(0xFFE5E3DF), CircleShape)
    )
}

@Composable
fun ingredienteItem(
    ingrediente: Ingrediente
) {

    val cantidad = if (ingrediente.cantidad % 1.0 == 0.0) {
        ingrediente.cantidad.toInt().toString()
    } else {
        ingrediente.cantidad.toString()
    }
    val unidad = if (ingrediente.unidadMedida == "g" || ingrediente.unidadMedida == "ml") {
        "$cantidad${ingrediente.unidadMedida}"
    } else {
        "$cantidad ${ingrediente.unidadMedida}"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        puntoIngrediente()

        Spacer(
            modifier = Modifier.width(12.dp)
        )

        Text(
            text = "$unidad ${ingrediente.nombre.replaceFirstChar { it.lowercase() }}",
            fontSize = 18.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun seccionIngredientes(
    receta: Receta
) {

    Text(
        text = "Ingredientes",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
    )

    Spacer(
        modifier = Modifier.height(12.dp)
    )

    receta.ingredientes.forEach { ingrediente ->

        ingredienteItem(
            ingrediente
        )
    }
}

@Composable
fun tituloReceta(
    receta: Receta
) {

    Text(
        text = receta.nombre,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 35.sp,
        color = MaterialTheme.colorScheme.onBackground,
        fontFamily = Epilogue
    )

    Spacer(
        modifier = Modifier.height(8.dp)
    )

    Text(
        text = receta.descripcionBreve,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 14.sp,
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal
    )
}

@Composable
fun fotoAutor(
    receta: Receta
) {
    equipo.recetario.saborio.view.components.FotoPerfilAvatar(
        fotoPerfilRes = receta.fotoPerfilAutor,
        fotoUri = receta.fotoUriAutor,
        modifier = Modifier.size(42.dp)
    )
}

@Composable
fun encabezadoAutor(
    usuario: Usuario,
    receta: Receta,
    esPropia: Boolean,
    guardada: Boolean,
    onAccionClick: () -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Row(
            modifier = Modifier
                .background(
                    MaterialTheme.colorScheme.surfaceVariant,
                    RoundedCornerShape(12.dp)
                )
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            fotoAutor(receta)

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = receta.nombreAutor ?: "Autor",
                fontSize = 16.sp,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(
            modifier = Modifier.weight(1f)
        )

        val context = LocalContext.current
        IconButton(
            onClick = {
                val textoCompartir = """
                    ¡Mira esta deliciosa receta en Saborío!
                    
                    *${receta.nombre}*
                    ${receta.descripcionBreve}
                    
                    Ingredientes:
                    ${receta.ingredientes.take(4).joinToString("\n") { "• ${it.nombre}" }}
                    
                """.trimIndent()

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, receta.nombre)
                    putExtra(Intent.EXTRA_TEXT, textoCompartir)
                }
                context.startActivity(Intent.createChooser(intent, "Compartir receta vía..."))
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.open_in_new_24),
                contentDescription = "Compartir receta por redes o apps",
                tint = Orange,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        botonAccionReceta(
            esPropia = esPropia,
            guardada = guardada,
            onClick = onAccionClick
        )
    }
}

@Composable
fun botonAccionReceta(
    guardada: Boolean,
    esPropia: Boolean,
    onClick: () -> Unit
) {

    val resaltado = esPropia || guardada
    val colorFondo = if (resaltado) Orange else MaterialTheme.colorScheme.surfaceVariant
    val colorTexto = if (resaltado) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        Orange
    }

    val texto = when {
        esPropia -> "Editar"
        guardada -> "Guardado"
        else -> "Guardar"
    }

    Row(
        modifier = Modifier
            .clickable { onClick() }
            .background(
                colorFondo,
                RoundedCornerShape(50.dp)
            )
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!esPropia) {
            Image(
                painter = painterResource(R.drawable.guardar_icon),
                contentDescription = if (guardada) "Quitar de guardadas" else "Guardar receta",
                modifier = Modifier.size(20.dp),
                colorFilter = ColorFilter.tint(colorTexto)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }

        Text(
            text = texto,
            color = colorTexto,
            fontSize = 14.sp,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun heroReceta(
    receta: Receta
) {

    Box {

        ImagenReceta(
            receta = receta,
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
        )

        FlowRow(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 12.dp, end = 88.dp, bottom = 12.dp)
                .graphicsLayer { scaleY = -1f },
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            receta.etiquetas.forEach {
                EtiquetaTag(
                    texto = it,
                    grande = true,
                    modifier = Modifier.graphicsLayer { scaleY = -1f }
                )
            }
        }

        EtiquetaEstrellas(
            calificacion = receta.calificacion,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
        )
    }
}

@Composable
fun seccionCalificacionPropia(
    receta: Receta
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = String.format(Locale.getDefault(), "%.1f", receta.calificacion),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            RatingStars(calificacion = receta.calificacion, starSize = 20.dp)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = "Tu receta ha sido calificada por ${receta.cantidadCalificaciones} personas",
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun RatingStars(
    calificacion: Double,
    starSize: androidx.compose.ui.unit.Dp
) {
    val rating = calificacion.takeIf { it.isFinite() }?.coerceIn(0.0, 5.0) ?: 0.0
    val ratingEnMediasEstrellas = kotlin.math.round(rating * 2.0) / 2.0
    Row(verticalAlignment = Alignment.CenterVertically) {
        repeat(5) { index ->
            val relleno = (ratingEnMediasEstrellas - index).coerceIn(0.0, 1.0).toFloat()
            Box(Modifier.size(starSize)) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                )
                if (relleno > 0f) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        modifier = Modifier
                            .matchParentSize()
                            .drawWithContent {
                                clipRect(right = size.width * relleno) {
                                    this@drawWithContent.drawContent()
                                }
                            },
                        tint = Orange
                    )
                }
            }
        }
    }
}

