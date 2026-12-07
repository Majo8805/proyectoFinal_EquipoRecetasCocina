package equipo.recetario.saborio.utilities

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.URL

suspend fun cargarImagen(context: Context, uriTexto: String): ImageBitmap? =
    withContext(Dispatchers.IO) {
        try {
            val opciones = BitmapFactory.Options().apply { inSampleSize = 2 }
            if (uriTexto.startsWith("data:image/")) {
                val contenido = uriTexto.substringAfter(',', "")
                if (contenido.isBlank()) return@withContext null
                val bytes = Base64.decode(contenido, Base64.DEFAULT)
                return@withContext BitmapFactory.decodeByteArray(
                    bytes,
                    0,
                    bytes.size,
                    opciones
                )?.asImageBitmap()
            }

            val stream = if (uriTexto.startsWith("https://") || uriTexto.startsWith("http://")) {
                URL(uriTexto).openConnection().apply {
                    connectTimeout = 10_000
                    readTimeout = 15_000
                }.getInputStream()
            } else {
                context.contentResolver.openInputStream(Uri.parse(uriTexto))
            }

            stream?.use { BitmapFactory.decodeStream(it, null, opciones)?.asImageBitmap() }
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }
