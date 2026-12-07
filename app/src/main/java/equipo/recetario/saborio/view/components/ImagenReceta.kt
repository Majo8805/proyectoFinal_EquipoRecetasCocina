package equipo.recetario.saborio.view.components

import android.graphics.BitmapFactory
import android.net.Uri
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ImagenReceta(
    receta: Receta,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val fotoGaleria by produceState<ImageBitmap?>(initialValue = null, key1 = receta.fotoUri, key2 = receta.id) {
        value = receta.fotoUri?.let { uriTexto ->
            withContext(Dispatchers.IO) {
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
                } catch (e: Exception) {
                    e.printStackTrace()
                    null
                }
            }
        }
    }

    val bitmap = fotoGaleria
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