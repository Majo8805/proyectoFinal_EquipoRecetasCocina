package equipo.recetario.saborio.view.components

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import equipo.recetario.saborio.model.domain.Receta

@Composable
fun ImagenReceta(
    receta: Receta,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val bitmapState by produceState<ImageBitmap?>(initialValue = null, key1 = receta.fotoUri, key2 = receta.id) {
        value = receta.fotoUri?.let { uriTexto ->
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

    val bitmap = bitmapState
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = receta.nombre,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = if (receta.fotografia != 0) receta.fotografia else equipo.recetario.saborio.R.drawable.logo_icon),
            contentDescription = receta.nombre,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}
