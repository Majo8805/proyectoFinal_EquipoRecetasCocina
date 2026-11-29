package equipo.recetario.saborio.model.data.database.mappers

import equipo.recetario.saborio.model.data.database.entities.EtiquetaEntity
import equipo.recetario.saborio.utilities.EtiquetasPredeterminadas

fun String.toEtiquetaEntity(): EtiquetaEntity {
    return EtiquetaEntity(
        nombre = this,
        esPredeterminada = EtiquetasPredeterminadas.listaEtiquetas.any { it.equals(this, ignoreCase = true) }
    )
}

fun EtiquetaEntity.toDomain(): String {
    return nombre
}