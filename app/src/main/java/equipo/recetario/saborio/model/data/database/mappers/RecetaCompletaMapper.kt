package equipo.recetario.saborio.model.data.database.mappers

import android.content.Context
import equipo.recetario.saborio.model.data.listaRecetas
import equipo.recetario.saborio.model.data.database.relations.RecetaCompleta
import equipo.recetario.saborio.model.domain.Receta

fun RecetaCompleta.toDomain(context: Context): Receta {
    val recetaAnterior = listaRecetas.firstOrNull { it.nombre == receta.nombre }

    return receta.toDomain(
        context = context,
        ingredientes = ingredientes.map { it.toDomain() },
        pasosPreparacion = pasos.sortedBy { it.numero }.map { it.toDomain() },
        etiquetas = etiquetas.map { it.nombre },
        nombreAutor = recetaAnterior?.nombreAutor,
        calificacion = recetaAnterior?.calificacion ?: 0.0,
        cantidadCalificaciones = recetaAnterior?.cantidadCalificaciones ?: 0,
        esGuardada = recetaAnterior?.esGuardada ?: false
    )
}
