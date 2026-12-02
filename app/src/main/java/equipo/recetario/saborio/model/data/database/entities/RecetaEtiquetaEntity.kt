package equipo.recetario.saborio.model.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

typealias RecetaEtiquetaCrossRef = RecetaEtiquetaEntity

@Entity(
    tableName = "RecetasEtiquetas",
    foreignKeys = [
        ForeignKey(
            entity = RecetaEntity::class,
            parentColumns = ["idReceta"],
            childColumns = ["idReceta"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EtiquetaEntity::class,
            parentColumns = ["idEtiqueta"],
            childColumns = ["idEtiqueta"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["idReceta"]),
        Index(value = ["idEtiqueta"]),
        Index(value = ["idReceta", "idEtiqueta"], unique = true)
    ]
)
data class RecetaEtiquetaEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idRecetaEtiqueta")
    val id: Int = 0,

    @ColumnInfo(name = "idReceta")
    val idReceta: Int,

    @ColumnInfo(name = "idEtiqueta")
    val idEtiqueta: Int
)
