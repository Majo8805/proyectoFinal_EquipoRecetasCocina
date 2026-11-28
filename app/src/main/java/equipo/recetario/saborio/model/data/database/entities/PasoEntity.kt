package equipo.recetario.saborio.model.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Pasos",
    foreignKeys = [
        ForeignKey(
            entity = RecetaEntity::class,
            parentColumns = ["idReceta"],
            childColumns = ["idReceta"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["idReceta"]),
        Index(value = ["idReceta", "numeroPaso"], unique = true)
    ]
)
data class PasoEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idPaso")
    val id: Int = 0,

    @ColumnInfo(name = "idReceta")
    val idReceta: Int,

    @ColumnInfo(name = "numeroPaso")
    val numero: Int,

    @ColumnInfo(name = "descripcionPaso")
    val descripcion: String
)