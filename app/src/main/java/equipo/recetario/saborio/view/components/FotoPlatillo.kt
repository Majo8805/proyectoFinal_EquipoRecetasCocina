package equipo.recetario.saborio.view.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import equipo.recetario.saborio.R
import equipo.recetario.saborio.ui.theme.*

private data class FotoCargada(
    val imagen: ImageBitmap?,
    val error: Boolean
)

@Composable
fun FotoPlatillo(
    fotoDrawableRes: Int? = null,
    fotoUri: String? = null,
    onFotoLoadError: () -> Unit = {},
    onSubirFotoClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val fotoCargada = produceState<FotoCargada?>(initialValue = null, key1 = fotoUri) {
        value = fotoUri?.let { uriTexto ->
            withContext(Dispatchers.IO) {
                try {
                    val uri = Uri.parse(uriTexto)
                    val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, medidas)
                    }
                    val ladoMayor = maxOf(medidas.outWidth, medidas.outHeight)
                    var reduccion = 1
                    while (ladoMayor / reduccion > 1600) reduccion *= 2
                    val opciones = BitmapFactory.Options().apply { inSampleSize = reduccion }
                    val imagen = context.contentResolver.openInputStream(uri)
                        ?.use { BitmapFactory.decodeStream(it, null, opciones) }
                        ?.asImageBitmap()
                    FotoCargada(imagen, imagen == null)
                } catch (_: IOException) {
                    FotoCargada(null, true)
                } catch (_: SecurityException) {
                    FotoCargada(null, true)
                } catch (_: IllegalArgumentException) {
                    FotoCargada(null, true)
                } catch (_: OutOfMemoryError) {
                    FotoCargada(null, true)
                }
            }
        }
    }.value
    LaunchedEffect(fotoCargada?.error) {
        if (fotoCargada?.error == true) onFotoLoadError()
    }

    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.recipePhotoGradientStart,
            MaterialTheme.colorScheme.recipePhotoGradientEnd
        )
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = gradientBrush, shape = RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (fotoCargada?.imagen != null) {
                    Image(
                        bitmap = fotoCargada.imagen,
                        contentDescription = "Foto del platillo seleccionada",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                } else if (fotoDrawableRes != null) {
                    Image(
                        painter = painterResource(id = fotoDrawableRes),
                        contentDescription = "Foto del platillo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                } else if (fotoUri == null) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .background(CirclePeachBg, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.photo_camera_24px),
                            contentDescription = "Foto",
                            modifier = Modifier.size(32.dp),
                            colorFilter = ColorFilter.tint(Orange)
                        )
                    }
                } else if (fotoCargada?.error == true) {
                    Text(
                        text = "No se pudo cargar la imagen seleccionada",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 14.sp
                    )
                }

                Text(
                    text = "Foto del platillo",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 20.sp
                    )
                )

                Text(
                    text = "Una imagen apetitosa despierta todos los sentidos antes del primer bocado.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Button(
                    onClick = onSubirFotoClick,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Orange),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.photo_camera_24px),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            colorFilter = ColorFilter.tint(Color.White)
                        )
                        Text(
                            text = if (fotoDrawableRes != null || fotoUri != null) "Cambiar foto" else "Seleccionar foto",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}
