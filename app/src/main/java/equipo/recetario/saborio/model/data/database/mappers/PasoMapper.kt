package equipo.recetario.saborio.model.data.database.mappers

import equipo.recetario.saborio.model.data.database.entities.PasoEntity

fun String.toPasoEntity(idReceta: Int, numero: Int): PasoEntity {
    return PasoEntity(
        idReceta = idReceta,
        numero = numero,
        descripcion = this
    )
}

fun PasoEntity.toDomain(): String {
    return descripcion
}