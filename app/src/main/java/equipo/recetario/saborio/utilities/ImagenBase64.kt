package equipo.recetario.saborio.utilities

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream

private const val TAG = "ImagenBase64"
private const val PREFIJO_IMAGEN_BASE64 = "data:image/jpeg;base64,"
private const val TAMANO_MAXIMO_IMAGEN = 450 * 1024
private const val DIMENSION_MAXIMA = 1600

fun codificarImagenBase64(context: Context, uriTexto: String): String {
    if (uriTexto.startsWith("data:image/")) return uriTexto
    if (uriTexto.startsWith("https://") || uriTexto.startsWith("http://")) return uriTexto

    val uri = Uri.parse(uriTexto)
    if (uri.scheme != "file" && uri.scheme != "content") return uriTexto

    // Paso 1: solo medir. Con inJustDecodeBounds = true decodeStream devuelve null
    // SIEMPRE, así que su resultado no sirve para saber si el archivo se abrió.
    // Si abrirImagen() no lanza excepción, el archivo sí se abrió.
    val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    abrirImagen(context, uri).use { BitmapFactory.decodeStream(it, null, limites) }
    if (limites.outWidth <= 0 || limites.outHeight <= 0) {
        Log.w(TAG, "Sin dimensiones. ${describirUri(context, uri)}")
        throw IOException("El archivo seleccionado no es una imagen válida")
    }

    var sampleSize = 1
    while (maxOf(limites.outWidth, limites.outHeight) / sampleSize > DIMENSION_MAXIMA) {
        sampleSize *= 2
    }
    val opciones = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    var bitmap = abrirImagen(context, uri).use { BitmapFactory.decodeStream(it, null, opciones) }
        ?: run {
            Log.w(TAG, "decodeStream devolvió null. ${describirUri(context, uri)}")
            throw IOException("No se pudo decodificar la imagen (formato no compatible)")
        }

    try {
        while (true) {
            for (quality in 85 downTo 45 step 10) {
                val output = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
                val bytes = output.toByteArray()
                if (bytes.size <= TAMANO_MAXIMO_IMAGEN) {
                    return PREFIJO_IMAGEN_BASE64 + Base64.encodeToString(bytes, Base64.NO_WRAP)
                }
            }

            val dimension = maxOf(bitmap.width, bitmap.height)
            if (dimension <= 320) {
                throw IOException("La imagen es demasiado grande para guardarse en Firestore")
            }
            val scaled = Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * 0.75f).toInt().coerceAtLeast(1),
                (bitmap.height * 0.75f).toInt().coerceAtLeast(1),
                true
            )
            if (scaled !== bitmap) bitmap.recycle()
            bitmap = scaled
        }
    } finally {
        if (!bitmap.isRecycled) bitmap.recycle()
    }
}

private fun abrirImagen(context: Context, uri: Uri): InputStream {
    try {
        val stream = if (uri.scheme == "file") {
            uri.path?.let(::File)?.takeIf(File::exists)?.inputStream()
        } else {
            context.contentResolver.openInputStream(uri)
        }
        if (stream != null) return stream
        Log.w(TAG, "El proveedor devolvió null. ${describirUri(context, uri)}")
    } catch (e: Exception) {
        Log.w(TAG, "Fallo al abrir. ${describirUri(context, uri)}", e)
        throw e
    }
    throw IOException("El proveedor de la imagen no entregó datos (${uri.scheme}).")
}

private fun describirUri(context: Context, uri: Uri): String {
    val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()
    return "scheme=${uri.scheme} authority=${uri.authority} mime=$mime"
}