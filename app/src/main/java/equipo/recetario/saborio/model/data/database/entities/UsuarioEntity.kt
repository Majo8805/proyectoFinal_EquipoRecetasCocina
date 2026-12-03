package equipo.recetario.saborio.model.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Usuarios",
    indices = [Index(value = ["correoUsuario"], unique = true)]
)
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idUsuario")
    val id: Int = 0,

    @ColumnInfo(name = "nombreUsuario")
    val nombre: String,

    @ColumnInfo(name = "correoUsuario", collate = ColumnInfo.NOCASE)
    val correo: String,

    @ColumnInfo(name = "fechaNacimientoUsuario")
    val fechaNacimiento: String,

    @ColumnInfo(name = "generoUsuario")
    val genero: String,

    @ColumnInfo(name = "passwordUsuario")
    val password: String,

    @ColumnInfo(name = "fotoPerfilUsuario")
    val fotoPerfil: String,

    @ColumnInfo(name = "descripcionUsuario")
    val descripcionUsuario: String = "Hola! Estoy usando Saborío!"
)