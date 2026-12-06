package equipo.recetario.saborio.model.data.database.mappers

import android.content.Context
import equipo.recetario.saborio.model.data.database.entities.UsuarioEntity
import equipo.recetario.saborio.model.domain.Usuario

fun Usuario.toEntity(context: Context, uidFirebase: String): UsuarioEntity {
    return UsuarioEntity(
        id = id.toIntOrNull() ?: 0,
        uidFirebase = uidFirebase,
        nombre = nombre,
        correo = correo,
        fechaNacimiento = fechaNacimiento,
        genero = genero,
        fotoPerfil = context.resources.getResourceEntryName(fotoPerfil),
        descripcionUsuario = descripcionUsuario
    )
}

fun UsuarioEntity.toDomain(context: Context): Usuario {
    val recursoImagen = context.resources.getIdentifier(fotoPerfil, "drawable", context.packageName)
    require(recursoImagen != 0) { "No se encontró la foto de perfil guardada para $nombre." }

    return Usuario(
        id = id.toString(),
        nombre = nombre,
        correo = correo,
        fechaNacimiento = fechaNacimiento,
        genero = genero,
        fotoPerfil = recursoImagen,
        descripcionUsuario = descripcionUsuario
    )
}