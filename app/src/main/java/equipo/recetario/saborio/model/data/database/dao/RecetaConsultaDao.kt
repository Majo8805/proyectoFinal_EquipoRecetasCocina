package equipo.recetario.saborio.model.data.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import equipo.recetario.saborio.model.data.database.relations.RecetaCompleta
import kotlinx.coroutines.flow.Flow

@Dao
interface RecetaConsultaDao {
    @Transaction
    @Query("SELECT * FROM Recetas ORDER BY nombreReceta COLLATE NOCASE")
    fun observarRecetasCompletas(): Flow<List<RecetaCompleta>>

    @Transaction
    @Query("SELECT * FROM Recetas WHERE idReceta = :recetaId")
    fun observarRecetaCompleta(recetaId: Int): Flow<RecetaCompleta?>

    @Query("SELECT idReceta FROM Recetas WHERE idReceta IN (:ids)")
    suspend fun obtenerIdsExistentes(ids: List<Int>): List<Int>
}
