package equipo.recetario.saborio.model.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import equipo.recetario.saborio.model.data.database.entities.EtiquetaEntity
import equipo.recetario.saborio.model.data.database.entities.IngredienteEntity
import equipo.recetario.saborio.model.data.database.entities.PasoEntity
import equipo.recetario.saborio.model.data.database.entities.RecetaEntity
import equipo.recetario.saborio.model.data.database.entities.RecetaEtiquetaCrossRef
import equipo.recetario.saborio.model.data.database.relations.RecetaCompleta

@Dao
abstract class RecetaDao {

    @Insert
    abstract suspend fun insertarReceta(receta: RecetaEntity): Long

    @Update
    abstract suspend fun actualizarReceta(receta: RecetaEntity)

    @Insert
    abstract suspend fun insertarIngredientes(ingredientes: List<IngredienteEntity>)

    @Insert
    abstract suspend fun insertarPasos(pasos: List<PasoEntity>)

    @Insert
    abstract suspend fun insertarRelaciones(relaciones: List<RecetaEtiquetaCrossRef>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertarEtiqueta(etiqueta: EtiquetaEntity): Long

    @Query("SELECT idEtiqueta FROM Etiquetas WHERE nombreEtiqueta = :nombre LIMIT 1")
    abstract suspend fun obtenerIdEtiqueta(nombre: String): Int?

    @Query("DELETE FROM Ingredientes WHERE idReceta = :recetaId")
    abstract suspend fun borrarIngredientes(recetaId: Int)

    @Query("DELETE FROM Pasos WHERE idReceta = :recetaId")
    abstract suspend fun borrarPasos(recetaId: Int)

    @Query("DELETE FROM RecetasEtiquetas WHERE idReceta = :recetaId")
    abstract suspend fun borrarRelaciones(recetaId: Int)

    @Transaction
    @Query("SELECT * FROM Recetas WHERE idReceta = :recetaId")
    abstract suspend fun obtenerRecetaCompleta(recetaId: Int): RecetaCompleta?

    @Transaction
    open suspend fun sincronizarRecetaCompleta(
        idRemoto: Int,
        receta: RecetaEntity,
        ingredientes: List<IngredienteEntity>,
        pasos: List<String>,
        etiquetas: List<String>
    ): Int {
        val existente = obtenerRecetaCompleta(idRemoto)
        val idReceta = if (existente == null) {
            insertarReceta(receta.copy(id = idRemoto)).toInt()
        } else {
            actualizarReceta(receta.copy(id = idRemoto))
            borrarIngredientes(idRemoto)
            borrarPasos(idRemoto)
            borrarRelaciones(idRemoto)
            idRemoto
        }

        insertarIngredientes(ingredientes.map { it.copy(idReceta = idReceta) })
        insertarPasos(pasos.mapIndexed { i, texto ->
            PasoEntity(idReceta = idReceta, numero = i + 1, descripcion = texto)
        })

        val idsEtiquetas = etiquetas.map { nombre ->
            obtenerIdEtiqueta(nombre)
                ?: insertarEtiqueta(EtiquetaEntity(nombre = nombre, esPredeterminada = false)).toInt()
        }.distinct()
        insertarRelaciones(idsEtiquetas.map { RecetaEtiquetaCrossRef(idReceta = idReceta, idEtiqueta = it) })

        return idReceta
    }

    @Transaction
    open suspend fun guardarRecetaCompleta(
        receta: RecetaEntity,
        ingredientes: List<IngredienteEntity>,
        pasos: List<String>,
        etiquetas: List<String>
    ): Int {
        val idReceta = if (receta.id == 0) {
            insertarReceta(receta).toInt()
        } else {
            actualizarReceta(receta)
            borrarIngredientes(receta.id)
            borrarPasos(receta.id)
            borrarRelaciones(receta.id)
            receta.id
        }

        insertarIngredientes(ingredientes.map { it.copy(idReceta = idReceta) })
        insertarPasos(
            pasos.mapIndexed { i, texto ->
                PasoEntity(idReceta = idReceta, numero = i + 1, descripcion = texto)
            }
        )

        val idsEtiquetas = etiquetas.map { nombre ->
            obtenerIdEtiqueta(nombre)
                ?: insertarEtiqueta(EtiquetaEntity(nombre = nombre, esPredeterminada = false)).toInt()
        }.distinct()
        insertarRelaciones(idsEtiquetas.map { RecetaEtiquetaCrossRef(idReceta = idReceta, idEtiqueta = it) })

        return idReceta
    }
}