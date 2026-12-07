package equipo.recetario.saborio.model.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import equipo.recetario.saborio.model.data.database.entities.UsuarioEntity

@Dao
abstract class UsuarioDao {
    @Insert
    abstract suspend fun registrarUsuario(usuario: UsuarioEntity): Long
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertarSiNoExiste(usuario: UsuarioEntity): Long

    @Update
    abstract suspend fun actualizarUsuario(usuario: UsuarioEntity)

    @Query("SELECT * FROM Usuarios WHERE idUsuario = :id LIMIT 1")
    abstract suspend fun obtenerPorId(id: Int): UsuarioEntity?

    @Query("SELECT * FROM Usuarios WHERE uidFirebase = :uid LIMIT 1")
    abstract suspend fun obtenerPorUid(uid: String): UsuarioEntity?

    @Transaction
    open suspend fun obtenerOCrearPorUid(nuevo: UsuarioEntity): UsuarioEntity {
        insertarSiNoExiste(nuevo)
        return checkNotNull(obtenerPorUid(nuevo.uidFirebase))
    }
}