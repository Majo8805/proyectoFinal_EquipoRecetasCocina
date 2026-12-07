package equipo.recetario.saborio.view.components

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import equipo.recetario.saborio.R
import equipo.recetario.saborio.ui.theme.CirclePeachBg
import equipo.recetario.saborio.ui.theme.Orange
import equipo.recetario.saborio.ui.theme.recipePhotoGradientEnd
import equipo.recetario.saborio.ui.theme.recipePhotoGradientStart

@Composable
fun FotoPlatillo(
    fotoDrawableRes: Int? = null,
    fotoUri: String? = null,
    onFotoLoadError: () -> Unit = {},
    onSubirFotoClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val bitmapState by produceState<ImageBitmap?>(initialValue = null, key1 = fotoUri) {
        value = fotoUri?.let { uriTexto ->
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, Uri.parse(uriTexto))
                    ImageDecoder.decodeBitmap(source).asImageBitmap()
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, Uri.parse(uriTexto)).asImageBitmap()
                }
            } catch (_: Exception) {
                try {
                    val uriParsed = Uri.parse(uriTexto)
                    val filePath = when {
                        uriParsed.scheme == "file" -> uriParsed.path
                        uriTexto.startsWith("/") -> uriTexto
                        uriTexto.startsWith("file:") -> uriTexto.removePrefix("file:").removePrefix("//")
                        else -> null
                    }
                    if (!filePath.isNullOrBlank() && java.io.File(filePath).exists()) {
                        BitmapFactory.decodeFile(filePath)?.asImageBitmap()
                    } else {
                        context.contentResolver.openInputStream(uriParsed)?.use { stream ->
                            BitmapFactory.decodeStream(stream)?.asImageBitmap()
                        }
                    }
                } catch (_: Exception) {
                    null
                }
            }
        }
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
                val bitmap = bitmapState
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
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
                } else {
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
