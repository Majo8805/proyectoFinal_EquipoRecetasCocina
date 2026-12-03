package equipo.recetario.saborio.model.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Recetas",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idUsuario"])]
)
data class RecetaEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idReceta")
    val id: Int = 0,

    @ColumnInfo(name = "idUsuario")
    val idUsuario: Int,

    @ColumnInfo(name = "nombreReceta")
    val nombre: String,

    @ColumnInfo(name = "descripcionBreveReceta")
    val descripcionBreve: String,

    @ColumnInfo(name = "fotografiaReceta")
    val fotografia: String,

    @ColumnInfo(name = "enlaceWebReceta")
    val enlaceWeb: String?,

    @ColumnInfo(name = "esPublicaReceta")
    val esPublica: Boolean,

    @ColumnInfo(name = "esSecretaReceta")
    val esSecreta: Boolean,

    @ColumnInfo(name = "fechaCreacion")
    val fechaCreacion: Long = System.currentTimeMillis()
)