package equipo.recetario.saborio.model.data.database.mappers

import equipo.recetario.saborio.model.data.database.entities.IngredienteEntity
import equipo.recetario.saborio.model.domain.Ingrediente

fun Ingrediente.toEntity(idReceta: Int): IngredienteEntity {
    return IngredienteEntity(
        idReceta = idReceta,
        nombre = nombre,
        cantidad = cantidad,
        unidadMedida = unidadMedida
    )
}

fun IngredienteEntity.toDomain(): Ingrediente {
    return Ingrediente(
        nombre = nombre,
        cantidad = cantidad,
        unidadMedida = unidadMedida
    )
}