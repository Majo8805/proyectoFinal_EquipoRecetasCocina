package equipo.recetario.saborio.model.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import equipo.recetario.saborio.model.data.database.entities.IngredienteEntity
import equipo.recetario.saborio.model.data.database.entities.PasoEntity
import equipo.recetario.saborio.model.data.database.entities.RecetaEntity
import equipo.recetario.saborio.model.data.database.entities.RecetaEtiquetaCrossRef

@Dao
interface RecetaEscrituraDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarReceta(receta: RecetaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRecetas(recetas: List<RecetaEntity>): List<Long>

    @Update
    suspend fun actualizarReceta(receta: RecetaEntity): Int

    @Delete
    suspend fun eliminarReceta(receta: RecetaEntity): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarIngrediente(ingrediente: IngredienteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarIngredientes(ingredientes: List<IngredienteEntity>): List<Long>

    @Update
    suspend fun actualizarIngrediente(ingrediente: IngredienteEntity): Int

    @Update
    suspend fun actualizarIngredientes(ingredientes: List<IngredienteEntity>): Int

    @Delete
    suspend fun eliminarIngrediente(ingrediente: IngredienteEntity): Int

    @Delete
    suspend fun eliminarIngredientes(ingredientes: List<IngredienteEntity>): Int

    @Query("DELETE FROM Ingredientes WHERE idReceta = :idReceta")
    suspend fun eliminarIngredientesPorReceta(idReceta: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarPaso(paso: PasoEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarPasos(pasos: List<PasoEntity>): List<Long>

    @Update
    suspend fun actualizarPaso(paso: PasoEntity): Int

    @Update
    suspend fun actualizarPasos(pasos: List<PasoEntity>): Int

    @Delete
    suspend fun eliminarPaso(paso: PasoEntity): Int

    @Delete
    suspend fun eliminarPasos(pasos: List<PasoEntity>): Int

    @Query("DELETE FROM Pasos WHERE idReceta = :idReceta")
    suspend fun eliminarPasosPorReceta(idReceta: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRecetaEtiqueta(crossRef: RecetaEtiquetaCrossRef): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRecetasEtiquetas(crossRefs: List<RecetaEtiquetaCrossRef>): List<Long>

    @Update
    suspend fun actualizarRecetaEtiqueta(crossRef: RecetaEtiquetaCrossRef): Int

    @Update
    suspend fun actualizarRecetasEtiquetas(crossRefs: List<RecetaEtiquetaCrossRef>): Int

    @Delete
    suspend fun eliminarRecetaEtiqueta(crossRef: RecetaEtiquetaCrossRef): Int

    @Delete
    suspend fun eliminarRecetasEtiquetas(crossRefs: List<RecetaEtiquetaCrossRef>): Int

    @Query("DELETE FROM RecetasEtiquetas WHERE idReceta = :idReceta")
    suspend fun eliminarRecetasEtiquetasPorReceta(idReceta: Int): Int

    /**
     * Guarda o actualiza una receta completa en una sola transacción atómica.
     * Si la receta ya existe (edición), limpia sus datos anteriores e inserta las listas actualizadas.
     */
    @Transaction
    suspend fun guardarOActualizarRecetaCompleta(
        receta: RecetaEntity,
        ingredientes: List<IngredienteEntity>,
        pasos: List<PasoEntity>,
        etiquetasCrossRef: List<RecetaEtiquetaCrossRef>
    ): Long {
        val esEdicion = receta.id != 0
        val recetaId = if (esEdicion) {
            actualizarReceta(receta)
            eliminarIngredientesPorReceta(receta.id)
            eliminarPasosPorReceta(receta.id)
            eliminarRecetasEtiquetasPorReceta(receta.id)
            receta.id
        } else {
            insertarReceta(receta).toInt()
        }

        if (ingredientes.isNotEmpty()) {
            insertarIngredientes(ingredientes.map { it.copy(idReceta = recetaId) })
        }

        if (pasos.isNotEmpty()) {
            insertarPasos(pasos.map { it.copy(idReceta = recetaId) })
        }

        if (etiquetasCrossRef.isNotEmpty()) {
            insertarRecetasEtiquetas(etiquetasCrossRef.map { it.copy(idReceta = recetaId) })
        }

        return recetaId.toLong()
    }

    @Transaction
    suspend fun insertarRecetaCompletaTransaccional(
        receta: RecetaEntity,
        ingredientes: List<IngredienteEntity>,
        pasos: List<PasoEntity>,
        etiquetasCrossRef: List<RecetaEtiquetaCrossRef>
    ): Long {
        return guardarOActualizarRecetaCompleta(receta, ingredientes, pasos, etiquetasCrossRef)
    }

    @Transaction
    suspend fun actualizarRecetaCompletaTransaccional(
        receta: RecetaEntity,
        ingredientes: List<IngredienteEntity>,
        pasos: List<PasoEntity>,
        etiquetasCrossRef: List<RecetaEtiquetaCrossRef>
    ) {
        guardarOActualizarRecetaCompleta(receta, ingredientes, pasos, etiquetasCrossRef)
    }

    @Transaction
    suspend fun eliminarRecetaCompletaTransaccional(receta: RecetaEntity) {
        eliminarIngredientesPorReceta(receta.id)
        eliminarPasosPorReceta(receta.id)
        eliminarRecetasEtiquetasPorReceta(receta.id)
        eliminarReceta(receta)
    }
}
