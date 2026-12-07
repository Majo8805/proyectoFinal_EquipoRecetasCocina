package equipo.recetario.saborio.model.data.database.mappers

import android.content.Context
import equipo.recetario.saborio.model.data.database.relations.RecetaCompleta
import equipo.recetario.saborio.model.data.database.relations.ResumenCalificacion
import equipo.recetario.saborio.model.domain.Receta

fun RecetaCompleta.toDomain(
    context: Context,
    resumen: ResumenCalificacion? = null,
    esGuardada: Boolean = false
): Receta {
    val autorDomain = autor.toDomain(context)
    return receta.toDomain(
        context = context,
        ingredientes = ingredientes.map { it.toDomain() },
        pasosPreparacion = pasos.sortedBy { it.numero }.map { it.toDomain() },
        etiquetas = etiquetas.map { it.nombre },
        nombreAutor = autor.nombre,
        fotoPerfilAutor = autorDomain.fotoPerfil,
        fotoUriAutor = autorDomain.fotoUri,
        calificacion = resumen?.promedio ?: 0.0,
        cantidadCalificaciones = resumen?.cantidad ?: 0,
        esGuardada = esGuardada
    )
}