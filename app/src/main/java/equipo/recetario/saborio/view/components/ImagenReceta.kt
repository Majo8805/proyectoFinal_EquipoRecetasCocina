package equipo.recetario.saborio.view.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import equipo.recetario.saborio.model.domain.Receta
import equipo.recetario.saborio.utilities.cargarImagen

@Composable
fun ImagenReceta(
    receta: Receta,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val bitmapState by produceState<ImageBitmap?>(initialValue = null, key1 = receta.fotoUri, key2 = receta.id) {
        value = receta.fotoUri?.let { cargarImagen(context, it) }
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
