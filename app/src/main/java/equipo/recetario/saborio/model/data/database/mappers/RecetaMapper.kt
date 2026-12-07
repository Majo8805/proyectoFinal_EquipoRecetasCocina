package equipo.recetario.saborio.model.data.database.mappers

import android.content.Context
import equipo.recetario.saborio.R
import equipo.recetario.saborio.model.data.database.entities.RecetaEntity
import equipo.recetario.saborio.model.domain.Ingrediente
import equipo.recetario.saborio.model.domain.Receta

fun Receta.toEntity(context: Context, idUsuario: Int): RecetaEntity {
    val fotoNombre = if (!fotoUri.isNullOrBlank()) {
        fotoUri
    } else {
        try {
            context.resources.getResourceEntryName(fotografia)
        } catch (_: Exception) {
            "logo_icon"
        }
    }

    return RecetaEntity(
        id = id.toIntOrNull() ?: 0,
        idUsuario = idUsuario,
        nombre = nombre,
        descripcionBreve = descripcionBreve,
        fotografia = fotoNombre,
        enlaceWeb = enlaceWeb,
        esPublica = esPublica,
        esSecreta = esSecreta
    )
}

fun RecetaEntity.toDomain(
    context: Context,
    ingredientes: List<Ingrediente> = emptyList(),
    pasosPreparacion: List<String> = emptyList(),
    etiquetas: List<String> = emptyList(),
    nombreAutor: String? = null,
    fotoPerfilAutor: Int = R.drawable.avatar_default,
    fotoUriAutor: String? = null,
    calificacion: Double = 0.0,
    cantidadCalificaciones: Int = 0,
    esGuardada: Boolean = false
): Receta {
    val esFotoDeGaleria = fotografia.contains("://") ||
            fotografia.startsWith("data:image/") ||
            fotografia.startsWith("/") ||
            fotografia.contains("content:") ||
            fotografia.contains("file:") ||
            fotografia.contains("fotos_")

    val recursoImagen = if (esFotoDeGaleria) {
        R.drawable.logo_icon
    } else {
        val id = context.resources.getIdentifier(fotografia, "drawable", context.packageName)
        if (id != 0) id else R.drawable.logo_icon
    }

    return Receta(
        id = id.toString(),
        nombre = nombre,
        descripcionBreve = descripcionBreve,
        fotografia = recursoImagen,
        ingredientes = ingredientes,
        pasosPreparacion = pasosPreparacion,
        etiquetas = etiquetas,
        enlaceWeb = enlaceWeb,
        esPublica = esPublica,
        esSecreta = esSecreta,
        nombreAutor = nombreAutor,
        calificacion = calificacion,
        esGuardada = esGuardada,
        cantidadCalificaciones = cantidadCalificaciones,
        idAutor = idUsuario,
        fotoUri = fotografia.takeIf { esFotoDeGaleria },
        fotoPerfilAutor = fotoPerfilAutor,
        fotoUriAutor = fotoUriAutor
    )
}