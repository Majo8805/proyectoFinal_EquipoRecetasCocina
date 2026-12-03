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
    val fotoGaleria by produceState<ImageBitmap?>(initialValue = null, key1 = receta.fotoUri) {
        value = receta.fotoUri?.let { uri ->
            withContext(Dispatchers.IO) {
                try {
                    val opciones = BitmapFactory.Options().apply { inSampleSize = 2 } // menos memoria
                    context.contentResolver.openInputStream(Uri.parse(uri))
                        ?.use { BitmapFactory.decodeStream(it, null, opciones) }
                        ?.asImageBitmap()
                } catch (_: Exception) {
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
            painter = painterResource(id = receta.fotografia),
            contentDescription = receta.nombre,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}