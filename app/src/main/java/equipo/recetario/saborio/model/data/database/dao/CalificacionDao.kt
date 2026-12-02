package equipo.recetario.saborio.model.data.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import equipo.recetario.saborio.model.data.database.entities.CalificacionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalificacionDao {
    @Upsert
    suspend fun calificar(calificacion: CalificacionEntity)

    @Query("SELECT AVG(puntuacionCalificacion) FROM Calificaciones WHERE idReceta = :recetaId")
    fun observarPromedio(recetaId: Long): Flow<Float?>
}
