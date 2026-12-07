package equipo.recetario.saborio.view.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.util.concurrent.Executor
import equipo.recetario.saborio.R
import equipo.recetario.saborio.model.domain.Receta
import equipo.recetario.saborio.model.domain.Usuario
import equipo.recetario.saborio.ui.theme.DarkBackground
import equipo.recetario.saborio.ui.theme.Epilogue
import equipo.recetario.saborio.ui.theme.Orange
import equipo.recetario.saborio.ui.theme.Peach
import equipo.recetario.saborio.ui.theme.PlusJakartaSans
import equipo.recetario.saborio.ui.theme.SaborioTheme
import equipo.recetario.saborio.ui.theme.WhiteText
import equipo.recetario.saborio.view.components.BarraInferior
import equipo.recetario.saborio.view.components.BarraSuperior
import equipo.recetario.saborio.view.components.ListaRecetas
import androidx.compose.runtime.collectAsState
import equipo.recetario.saborio.viewModel.RecetasViewModel
import equipo.recetario.saborio.viewModel.UsuarioViewModel
import equipo.recetario.saborio.utilities.contextViewModel
import kotlinx.coroutines.flow.flowOf

@Composable
fun PerfilScreen(
    usuario: Usuario,
    onNavigateToInicio: () -> Unit,
    onNavigateToExplorar: () -> Unit,
    onNavigateToGuardadas: () -> Unit,
    onNavigateToPerfil: () -> Unit,
    onEditarClick: () -> Unit,
    onDesbloquearClick: () -> Unit,
    onCerrarSesionClick: () -> Unit,
    onNavigateToAgregarReceta: () -> Unit = {},
    modoOscuro: Boolean = false,
    onModoOscuroChange: (Boolean) -> Unit = {},
    recetasViewModel: RecetasViewModel? = if (LocalInspectionMode.current) {
        null
    } else {
        contextViewModel { RecetasViewModel(it) }
    },
    usuarioViewModel: UsuarioViewModel? = if (LocalInspectionMode.current) {
        null
    } else {
        contextViewModel { UsuarioViewModel(it) }
    }
) {
    val isPreview = LocalInspectionMode.current
    val idUsuario = usuario.id.toIntOrNull() ?: 0
    val misRecetas by remember(idUsuario, isPreview) {
        if (isPreview || recetasViewModel == null) flowOf(emptyList())
        else recetasViewModel.observarMisRecetas(idUsuario)
    }.collectAsState(initial = emptyList())
    val misRecetasSecretas by remember(idUsuario, isPreview) {
        if (isPreview || recetasViewModel == null) flowOf(emptyList())
        else recetasViewModel.observarRecetasSecretas(idUsuario)
    }.collectAsState(initial = emptyList())
    val actividadMensual by remember(idUsuario, isPreview) {
        if (isPreview || usuarioViewModel == null) flowOf(emptyList())
        else usuarioViewModel.actividadMensual
    }.collectAsState(initial = emptyList())

    val context = LocalContext.current
    var isBiometricAvailable by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!isPreview) {
            val biometricManager = BiometricManager.from(context)
            when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK)) {
                BiometricManager.BIOMETRIC_SUCCESS -> {
                    isBiometricAvailable = true
                }
                else -> {
                    isBiometricAvailable = false
                }
            }
        }
    }

    val activity = context as? FragmentActivity
    val executor: Executor = ContextCompat.getMainExecutor(context)

    val biometricPrompt = remember(activity) {
        activity?.let {
            BiometricPrompt(
                it, executor, object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {}

                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        onDesbloquearClick()
                    }

                    override fun onAuthenticationFailed() {}
                }
            )
        }
    }

    val promptInfo = remember {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("Acceso a Recetas Secretas")
            .setSubtitle("Usa tu huella para ver tus recetas secretas")
            .setDescription("Coloca tu dedo en el sensor biométrico")
            .setNegativeButtonText("Cancelar")
            .build()
    }

    val handleDesbloquear = {
        if (isBiometricAvailable && biometricPrompt != null) {
            biometricPrompt.authenticate(promptInfo)
        } else {
            onDesbloquearClick()
        }
    }

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
      Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
      ) {
        BarraSuperior(usuario, onNavigateToPerfil)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            TarjetaEncabezadoPerfil(
                usuario = usuario,
                recetas = misRecetas.size,
                secretas = misRecetasSecretas.size,
                onEditarClick = onEditarClick
            )
            TarjetaFolderSecretas(
                cantidad = misRecetasSecretas.size,
                onDesbloquearClick = handleDesbloquear
            )
            TituloSeccion("Gráfica de actividad")
            TarjetaGraficaActividad(
                datosMesesInput = if (actividadMensual.isNotEmpty()) actividadMensual else null
            )
            TarjetaGraficaDistribucion(
                recetasPublicas = misRecetas.size,
                recetasSecretas = misRecetasSecretas.size
            )
            TituloSeccion("Preferencias de la aplicación")
            TarjetaPreferencias(
                modoOscuro = modoOscuro,
                onModoOscuroChange = onModoOscuroChange
            )
            BotonCerrarSesion {
                usuarioViewModel?.logout()
                onCerrarSesionClick()
            }
          }
        BarraInferior(
            "Perfil",
            onNavigateToInicio,
            onNavigateToExplorar,
            onNavigateToGuardadas,
            onNavigateToPerfil,
            onNavigateToAgregarReceta
        )
    }
}
}

@Composable
fun RecetasSecretasRoute(
    usuario: Usuario,
    onRecetaClick: (Receta) -> Unit,
    onVolverClick: () -> Unit,
    recetasViewModel: RecetasViewModel = contextViewModel { RecetasViewModel(it) }
) {
    val idUsuario = usuario.id.toIntOrNull() ?: 0
    val recetas by remember(idUsuario) {
        recetasViewModel.observarRecetasSecretas(idUsuario)
    }.collectAsState(initial = emptyList())

    RecetasSecretasScreen(
        recetas = recetas,
        onRecetaClick = onRecetaClick,
        onVolverClick = onVolverClick
    )
}

@Composable
fun RecetasSecretasScreen(
    recetas: List<Receta>,
    onRecetaClick: (Receta) -> Unit = {},
    onVolverClick: () -> Unit
) {
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
      Column(modifier = Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .statusBarsPadding()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(8.dp)
        ) {
            IconButton(onClick = onVolverClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text(
                text = "Mis recetas secretas",
                fontSize = 24.sp,
                fontFamily = Epilogue,
                fontWeight = FontWeight.SemiBold
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            if (recetas.isEmpty()) {
                Text(
                    text = "Aún no hay recetas secretas",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                ListaRecetas(
                    recetas = recetas,
                    mostrarBotonGuardar = false,
                    onGuardarClick = {},
                    onRecetaClick = onRecetaClick
                )
            }
        }
    }
}
}


@Composable
fun TarjetaEncabezadoPerfil(
    usuario: Usuario,
    recetas: Int,
    secretas: Int,
    onEditarClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EncabezadoPerfil(usuario = usuario, onCambiarFotoClick = onEditarClick)
            Spacer(modifier = Modifier.height(16.dp))
            EstadisticasPerfil(recetas = recetas, secretas = secretas)
            Spacer(modifier = Modifier.height(12.dp))
            BotonEditarPerfil(onEditarClick)
        }
    }
}

@Composable
fun EncabezadoPerfil(usuario: Usuario, onCambiarFotoClick: () -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            equipo.recetario.saborio.view.components.FotoPerfilAvatar(
                fotoPerfilRes = usuario.fotoPerfil,
                fotoUri = usuario.fotoUri,
                modifier = Modifier
                    .size(120.dp)
                    .clickable { onCambiarFotoClick() }
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Orange)
                    .clickable { onCambiarFotoClick() }
            ) {
                Icon(
                    painter = painterResource(R.drawable.photo_camera_24px),
                    contentDescription = "Cambiar foto",
                    tint = WhiteText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = usuario.nombre,
            fontSize = 22.sp,
            fontFamily = Epilogue,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = usuario.descripcionUsuario,
            fontSize = 14.sp,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EstadisticaPerfil(valor: Int, etiqueta: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valor.toString(),
                color = Orange,
                fontSize = 24.sp,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = etiqueta,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 13.sp,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EstadisticasPerfil(recetas: Int, secretas: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EstadisticaPerfil(valor = recetas, etiqueta = "Recetas", modifier = Modifier.weight(1f))
        EstadisticaPerfil(valor = secretas, etiqueta = "Secretas", modifier = Modifier.weight(1f))
    }
}

@Composable
fun BotonEditarPerfil(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.height(40.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = null
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_editar_datos),
            contentDescription = "Editar datos personales",
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Editar datos personales",
            fontSize = 14.sp,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun BotonCerrarSesion(onClick: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val esModoOscuro = colorScheme.background == DarkBackground

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(48.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (esModoOscuro) colorScheme.surfaceVariant else Peach,
            contentColor = if (esModoOscuro) colorScheme.onSurface else Orange
        ),
        elevation = null
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_cerrar_sesion),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = if (esModoOscuro) colorScheme.onSurface else Orange
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Cerrar sesión",
            fontSize = 15.sp,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            color = if (esModoOscuro) colorScheme.onSurface else Orange
        )
    }
}

@Composable
fun TarjetaFolderSecretas(cantidad: Int, onDesbloquearClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Orange)
                ) {
                    Image(
                        painter = painterResource(R.drawable.candado_resenas_secretas),
                        contentDescription = "Folder de recetas secretas",
                        modifier = Modifier.size(24.dp),
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(WhiteText)
                    )
                }
                Column {
                    Text(
                        text = "Folder de Recetas",
                        fontSize = 18.sp,
                        fontFamily = Epilogue,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$cantidad recetas secretas",
                        fontSize = 13.sp,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Button(
                onClick = onDesbloquearClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Orange,
                    contentColor = WhiteText
                ),
                elevation = null
            ) {
                Text(
                    text = "Desbloquear",
                    fontSize = 14.sp,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

fun obtenerUltimos6Meses(): List<String> {
    val hoy = YearMonth.now()
    return (5 downTo 0).map { offset ->
        val m = hoy.minusMonths(offset.toLong())
        m.month.getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("es-ES"))
            .replaceFirstChar { it.uppercase() }
            .take(3)
    }
}

@Composable
fun TarjetaGraficaActividad(
    datosMesesInput: List<Pair<String, Int>>? = null
) {
    val mesesDinamicos = remember { obtenerUltimos6Meses() }
    val valoresMuestra = listOf(14, 22, 18, 31, 45, 27)

    val datosMeses = remember(datosMesesInput, mesesDinamicos) {
        datosMesesInput ?: mesesDinamicos.mapIndexed { index, mes ->
            mes to (valoresMuestra.getOrNull(index) ?: (index + 1) * 5)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Recetas guardadas por mes",
                fontSize = 18.sp,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))
            GraficaBarrasAnimadas(datos = datosMeses)
        }
    }
}

@Composable
fun GraficaBarrasAnimadas(datos: List<Pair<String, Int>>) {
    val colorCuadricula = MaterialTheme.colorScheme.outlineVariant
    var animar by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animar = true }

    val progresoAnimacion by animateFloatAsState(
        targetValue = if (animar) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "animacionBarras"
    )

    val maximo = (datos.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val numLineas = 3
                val paso = size.height / (numLineas + 1)
                for (i in 1..numLineas) {
                    val y = paso * i
                    drawLine(
                        color = colorCuadricula,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                datos.forEach { (_, valor) ->
                    val alturaObjetivo = (valor.toFloat() / maximo)
                    val alturaAnimada = alturaObjetivo * progresoAnimacion

                    val colorBarra = when {
                        valor == maximo -> Color(0xFF9E2A00)
                        valor >= maximo * 0.6f -> Color(0xFFFF6F43)
                        else -> Color(0xFFFFBDAB)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (valor > 0) {
                            Text(
                                text = valor.toString(),
                                fontSize = 12.sp,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .fillMaxHeight(alturaAnimada.coerceAtLeast(0.04f))
                                .clip(RoundedCornerShape(12.dp))
                                .background(colorBarra)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            datos.forEach { (mes, valor) ->
                val esMaximo = valor == maximo
                Text(
                    text = mes,
                    fontSize = 12.sp,
                    fontFamily = PlusJakartaSans,
                    fontWeight = if (esMaximo) FontWeight.Bold else FontWeight.Medium,
                    color = if (esMaximo) Orange else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

private data class ElementoDistribucion(
    val etiqueta: String,
    val cantidad: Int,
    val color: Color
)

@Composable
fun TarjetaGraficaDistribucion(
    recetasPublicas: Int = 0,
    recetasSecretas: Int = 0
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Distribución de recetas",
                fontSize = 18.sp,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(14.dp))
            GraficaDeDonaAnimada(
                publicas = recetasPublicas,
                privadas = recetasSecretas
            )
        }
    }
}

@Composable
fun GraficaDeDonaAnimada(
    publicas: Int,
    privadas: Int
) {
    var animar by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animar = true }

    val progreso by animateFloatAsState(
        targetValue = if (animar) 1f else 0f,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "animacionDona"
    )

    val items = listOf(
        ElementoDistribucion("Públicas", publicas, Color(0xFF9E2A00)),
        ElementoDistribucion("Privadas", privadas, Color(0xFFFF6F43))
    )

    val total = items.sumOf { it.cantidad }
    val totalSeguro = total.coerceAtLeast(1).toFloat()

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(130.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                var anguloInicio = -90f
                val grosor = 18.dp.toPx()

                items.forEach { item ->
                    val barridoTotal = if (total > 0) {
                        (item.cantidad / totalSeguro) * 360f
                    } else {
                        0f
                    }
                    val barridoAnimado = barridoTotal * progreso

                    drawArc(
                        color = item.color,
                        startAngle = anguloInicio,
                        sweepAngle = barridoAnimado,
                        useCenter = false,
                        style = Stroke(width = grosor, cap = StrokeCap.Round)
                    )
                    anguloInicio += barridoTotal
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = total.toString(),
                    fontSize = 24.sp,
                    fontFamily = Epilogue,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Total",
                    fontSize = 12.sp,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items.forEach { item ->
                val porcentaje = if (total > 0) {
                    ((item.cantidad / totalSeguro) * 100).toInt()
                } else {
                    0
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(item.color)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item.etiqueta,
                            fontSize = 14.sp,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "$porcentaje%",
                            fontSize = 15.sp,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            color = item.color
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "(${item.cantidad})",
                            fontSize = 12.sp,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SwitchEstiloStoryboard(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) Orange else MaterialTheme.colorScheme.surfaceVariant,
        label = "trackColor"
    )
    val bias by animateFloatAsState(
        targetValue = if (checked) 1f else -1f,
        label = "thumbBias"
    )

    Box(
        modifier = Modifier
            .width(46.dp)
            .height(26.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
            .padding(3.dp),
        contentAlignment = BiasAlignment(bias, 0f)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(WhiteText)
        )
    }
}

@Composable
fun TarjetaPreferencias(
    modoOscuro: Boolean = false,
    onModoOscuroChange: (Boolean) -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Modo oscuro",
                fontSize = 16.sp,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            SwitchEstiloStoryboard(
                checked = modoOscuro,
                onCheckedChange = onModoOscuroChange
            )
        }
    }
}

@Composable
fun TituloSeccion(texto: String) {
    Text(
        text = texto,
        fontSize = 20.sp,
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewTarjetaFolderSecretas() {
    SaborioTheme { TarjetaFolderSecretas(cantidad = 1, onDesbloquearClick = {}) }
}

@Preview(showBackground = true)
@Composable
fun PreviewRecetasSecretasScreen() {
    SaborioTheme {
        RecetasSecretasScreen(
            recetas = emptyList(),
            onVolverClick = {}
        )
    }
}

//@Preview(showBackground = true, heightDp = 1350)
//@Composable
//fun PreviewPerfilScreen() {
//    SaborioTheme {
//        PerfilScreen(usuarioMuestra, {}, {}, {}, {}, {}, {}, {})
//    }
//}
//
//@Preview(showBackground = true)
//@Composable
//fun PreviewEncabezadoPerfil() {
//    SaborioTheme {
//        EncabezadoPerfil(usuarioMuestra)
//    }
//}

@Preview(showBackground = true)
@Composable
fun PreviewEstadisticasPerfil() {
    SaborioTheme {
        EstadisticasPerfil(recetas = 3, secretas = 1)
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewTarjetaPreferencias() {
    SaborioTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            TituloSeccion("Preferencias de la aplicación")
            TarjetaPreferencias()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewTarjetaGrafica() {
    SaborioTheme {
        Column {
            TarjetaGraficaActividad()
            TarjetaGraficaDistribucion()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewBotonCerrarSesion() {
    SaborioTheme {
        BotonCerrarSesion(onClick = {})
    }
}