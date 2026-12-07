package equipo.recetario.saborio.model.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import equipo.recetario.saborio.model.data.database.entities.CalificacionEntity
import equipo.recetario.saborio.model.data.database.relations.ResumenCalificacion
import kotlinx.coroutines.flow.Flow

@Dao
interface CalificacionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun calificar(calificacion: CalificacionEntity)

    @Query("DELETE FROM Calificaciones WHERE idReceta = :recetaId")
    suspend fun eliminarCalificacionesReceta(recetaId: Int)

    @Query("SELECT idReceta, AVG(puntuacionCalificacion) AS promedio, COUNT(*) AS cantidad FROM Calificaciones GROUP BY idReceta")
    fun observarResumenes(): Flow<List<ResumenCalificacion>>

    @Query("SELECT idReceta, AVG(puntuacionCalificacion) AS promedio, COUNT(*) AS cantidad FROM Calificaciones WHERE idReceta = :recetaId GROUP BY idReceta")
    fun observarResumen(recetaId: Int): Flow<ResumenCalificacion?>

    @Query("SELECT puntuacionCalificacion FROM Calificaciones WHERE idUsuario = :usuarioId AND idReceta = :recetaId LIMIT 1")
    fun observarMiCalificacion(usuarioId: Int, recetaId: Int): Flow<Int?>
}