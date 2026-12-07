package equipo.recetario.saborio.model.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import equipo.recetario.saborio.model.data.database.entities.RecetaGuardadaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GuardadosDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun agregarRecetaGuardada(recetaGuardada: RecetaGuardadaEntity): Long

    @Delete
    suspend fun eliminarRecetaGuardada(recetaGuardada: RecetaGuardadaEntity)

    @Query("DELETE FROM RecetasGuardadas WHERE idUsuario = :usuarioId AND idReceta = :recetaId")
    suspend fun eliminarPorUsuarioYReceta(usuarioId: Int, recetaId: Int)

    @Query("SELECT idRecetaGuardada FROM RecetasGuardadas WHERE idUsuario = :usuarioId AND idReceta = :recetaId LIMIT 1")
    suspend fun obtenerIdRecetaGuardada(usuarioId: Int, recetaId: Int): Int?

    @Query("SELECT idReceta FROM RecetasGuardadas WHERE idUsuario = :usuarioId")
    fun observarIdsGuardados(usuarioId: Int): Flow<List<Int>>

    @Query("DELETE FROM RecetasGuardadas WHERE idUsuario = :usuarioId")
    suspend fun eliminarTodosPorUsuario(usuarioId: Int)

    @Query("SELECT fechaGuardado FROM RecetasGuardadas WHERE idUsuario = :usuarioId")
    fun observarFechasGuardadas(usuarioId: Int): Flow<List<Long>>

    @Query("SELECT EXISTS(SELECT 1 FROM RecetasGuardadas WHERE idUsuario = :usuarioId AND idReceta = :recetaId)")
    fun observarEsGuardada(usuarioId: Int, recetaId: Int): Flow<Boolean>
}
