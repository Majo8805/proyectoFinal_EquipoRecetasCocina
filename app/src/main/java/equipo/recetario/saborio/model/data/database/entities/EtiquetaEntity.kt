package equipo.recetario.saborio.model.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Etiquetas",
    indices = [Index(value = ["nombreEtiqueta"], unique = true)]
)
data class EtiquetaEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idEtiqueta")
    val id: Int = 0,

    @ColumnInfo(name = "nombreEtiqueta", collate = ColumnInfo.NOCASE)
    val nombre: String,

    @ColumnInfo(name = "esPredeterminadaEtiqueta")
    val esPredeterminada: Boolean = false
)