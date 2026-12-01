package equipo.recetario.saborio.model.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import equipo.recetario.saborio.model.data.database.entities.CalificacionEntity
import equipo.recetario.saborio.model.data.database.entities.EtiquetaEntity
import equipo.recetario.saborio.model.data.database.entities.IngredienteEntity
import equipo.recetario.saborio.model.data.database.entities.PasoEntity
import equipo.recetario.saborio.model.data.database.entities.RecetaEntity
import equipo.recetario.saborio.model.data.database.entities.RecetaEtiquetaEntity
import equipo.recetario.saborio.model.data.database.entities.RecetaGuardadaEntity
import equipo.recetario.saborio.model.data.database.entities.UsuarioEntity
import equipo.recetario.saborio.model.data.database.dao.GuardadosDao
import equipo.recetario.saborio.model.data.database.dao.UsuarioDao

@Database(
    entities = [
        UsuarioEntity::class,
        RecetaEntity::class,
        IngredienteEntity::class,
        PasoEntity::class,
        EtiquetaEntity::class,
        RecetaEtiquetaEntity::class,
        CalificacionEntity::class,
        RecetaGuardadaEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SaborioDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun guardadosDao(): GuardadosDao

    companion object {
        private const val DATABASE_NAME = "saborio.db"

        @Volatile
        private var INSTANCE: SaborioDatabase? = null

        fun getInstance(context: Context): SaborioDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SaborioDatabase::class.java,
                    DATABASE_NAME
                )
                    .addCallback(SaborioDatabaseCallback(context.applicationContext))
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}