package equipo.recetario.saborio.model.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Ingredientes",
    foreignKeys = [
        ForeignKey(
            entity = RecetaEntity::class,
            parentColumns = ["idReceta"],
            childColumns = ["idReceta"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idReceta"])]
)
data class IngredienteEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idIngrediente")
    val id: Int = 0,

    @ColumnInfo(name = "idReceta")
    val idReceta: Int,

    @ColumnInfo(name = "nombreIngrediente")
    val nombre: String,

    @ColumnInfo(name = "cantidadIngrediente")
    val cantidad: Double,

    @ColumnInfo(name = "unidadMedidaIngrediente")
    val unidadMedida: String
)