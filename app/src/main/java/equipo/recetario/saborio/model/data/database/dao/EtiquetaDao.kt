package equipo.recetario.saborio.model.data.database.dao

import androidx.room.Dao
import androidx.room.Query
import equipo.recetario.saborio.model.data.database.entities.EtiquetaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EtiquetaDao {
    @Query("SELECT * FROM Etiquetas ORDER BY nombreEtiqueta COLLATE NOCASE")
    fun observarEtiquetas(): Flow<List<EtiquetaEntity>>
}
