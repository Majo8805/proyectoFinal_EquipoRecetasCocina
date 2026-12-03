package equipo.recetario.saborio.model.data.database.relations

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import equipo.recetario.saborio.model.data.database.entities.EtiquetaEntity
import equipo.recetario.saborio.model.data.database.entities.IngredienteEntity
import equipo.recetario.saborio.model.data.database.entities.PasoEntity
import equipo.recetario.saborio.model.data.database.entities.RecetaEntity
import equipo.recetario.saborio.model.data.database.entities.RecetaEtiquetaCrossRef
import equipo.recetario.saborio.model.data.database.entities.UsuarioEntity

data class RecetaCompleta(
    @Embedded
    val receta: RecetaEntity,

    @Relation(
        parentColumn = "idReceta",
        entityColumn = "idReceta"
    )
    val ingredientes: List<IngredienteEntity>,

    @Relation(
        parentColumn = "idReceta",
        entityColumn = "idReceta"
    )
    val pasos: List<PasoEntity>,

    @Relation(
        parentColumn = "idReceta",
        entityColumn = "idEtiqueta",
        associateBy = Junction(
            value = RecetaEtiquetaCrossRef::class,
            parentColumn = "idReceta",
            entityColumn = "idEtiqueta"
        )
    )
    val etiquetas: List<EtiquetaEntity>,

    @Relation(
        parentColumn = "idUsuario",
        entityColumn = "idUsuario"
    )
    val autor: UsuarioEntity
)
