package equipo.recetario.saborio.model.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "RecetasGuardadas",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RecetaEntity::class,
            parentColumns = ["idReceta"],
            childColumns = ["idReceta"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["idUsuario"]),
        Index(value = ["idReceta"]),
        Index(value = ["idUsuario", "idReceta"], unique = true)
    ]
)
data class RecetaGuardadaEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idRecetaGuardada")
    val id: Int = 0,

    @ColumnInfo(name = "idUsuario")
    val idUsuario: Int,

    @ColumnInfo(name = "idReceta")
    val idReceta: Int,

    @ColumnInfo(name = "fechaGuardado")
    val fechaGuardado: Long = System.currentTimeMillis()
)