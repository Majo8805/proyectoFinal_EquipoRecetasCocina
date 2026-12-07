package equipo.recetario.saborio.model.data.database.mappers

import android.content.Context
import equipo.recetario.saborio.R
import equipo.recetario.saborio.model.data.database.entities.UsuarioEntity
import equipo.recetario.saborio.model.domain.Usuario

fun Usuario.toEntity(context: Context, uidFirebase: String): UsuarioEntity {
    val fotoNombre = if (!fotoUri.isNullOrBlank()) {
        fotoUri
    } else {
        try {
            context.resources.getResourceEntryName(fotoPerfil)
        } catch (_: Exception) {
            "avatar_default"
        }
    }

    return UsuarioEntity(
        id = id.toIntOrNull() ?: 0,
        uidFirebase = uidFirebase,
        nombre = nombre,
        correo = correo,
        fechaNacimiento = fechaNacimiento,
        genero = genero,
        fotoPerfil = fotoNombre,
        descripcionUsuario = descripcionUsuario
    )
}

fun UsuarioEntity.toDomain(context: Context): Usuario {
    val esFotoDeGaleria = fotoPerfil.contains("://") ||
        fotoPerfil.startsWith("data:image/") ||
        fotoPerfil.contains("/")
    val recursoImagen = if (esFotoDeGaleria) {
        R.drawable.avatar_default
    } else {
        val id = context.resources.getIdentifier(fotoPerfil, "drawable", context.packageName)
        if (id != 0) id else R.drawable.avatar_default
    }

    return Usuario(
        id = id.toString(),
        nombre = nombre,
        correo = correo,
        fechaNacimiento = fechaNacimiento,
        genero = genero,
        fotoPerfil = recursoImagen,
        descripcionUsuario = descripcionUsuario,
        fotoUri = fotoPerfil.takeIf { esFotoDeGaleria }
    )
}