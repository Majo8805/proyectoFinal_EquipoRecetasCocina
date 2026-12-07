package equipo.recetario.saborio.model.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import equipo.recetario.saborio.model.data.database.entities.UsuarioEntity

@Dao
interface UsuarioDao {
    @Insert
    suspend fun registrarUsuario(usuario: UsuarioEntity): Long

    @Update
    suspend fun actualizarUsuario(usuario: UsuarioEntity)

    @Query("SELECT * FROM Usuarios WHERE idUsuario = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): UsuarioEntity?

    @Query("SELECT * FROM Usuarios WHERE uidFirebase = :uid LIMIT 1")
    suspend fun obtenerPorUid(uid: String): UsuarioEntity?
}