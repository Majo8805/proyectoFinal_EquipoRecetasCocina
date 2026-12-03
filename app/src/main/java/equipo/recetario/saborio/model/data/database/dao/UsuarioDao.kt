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

    @Query("SELECT * FROM Usuarios WHERE correoUsuario = :correo AND passwordUsuario = :pass LIMIT 1")
    suspend fun login(correo: String, pass: String): UsuarioEntity?

    @Update
    suspend fun actualizarUsuario(usuario: UsuarioEntity)

    @Query("SELECT * FROM Usuarios WHERE idUsuario = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): UsuarioEntity?

    @Query("SELECT COUNT(*) FROM Usuarios WHERE correoUsuario = :correo")
    suspend fun contarPorCorreo(correo: String): Int
}