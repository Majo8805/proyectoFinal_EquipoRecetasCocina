package equipo.recetario.saborio.model.data.database

import android.content.ContentValues
import android.content.Context
import androidx.core.content.contentValuesOf
import androidx.room.OnConflictStrategy
import androidx.sqlite.db.SupportSQLiteDatabase
import equipo.recetario.saborio.R
import equipo.recetario.saborio.model.data.listaRecetas
import equipo.recetario.saborio.model.data.usuarioMuestra
import equipo.recetario.saborio.utilities.EtiquetasPredeterminadas
import kotlin.math.roundToInt

object DatabaseSeeder {

    fun precargarDatos(context: Context, db: SupportSQLiteDatabase) {

        val etiquetaIds = mutableMapOf<String, Long>()
        EtiquetasPredeterminadas.listaEtiquetas.forEach { nombre ->
            etiquetaIds[nombre.lowercase()] = db.insertar(
                "Etiquetas",
                contentValuesOf(
                    "nombreEtiqueta" to nombre,
                    "esPredeterminadaEtiqueta" to true
                )
            )
        }

        val usuarioIds = linkedMapOf<String, Long>()
        usuarioIds[usuarioMuestra.nombre] = db.insertar(
            "Usuarios",
            contentValuesOf(
                "nombreUsuario" to usuarioMuestra.nombre,
                "correoUsuario" to usuarioMuestra.correo,
                "fechaNacimientoUsuario" to usuarioMuestra.fechaNacimiento,
                "generoUsuario" to usuarioMuestra.genero,
                "passwordUsuario" to usuarioMuestra.password,
                "fotoPerfilUsuario" to context.resources.getResourceEntryName(usuarioMuestra.fotoPerfil),
                "descripcionUsuario" to usuarioMuestra.descripcionUsuario
            )
        )
        listaRecetas.mapNotNull { it.nombreAutor }
            .distinct()
            .filter { it !in usuarioIds }
            .forEachIndexed { i, autor ->
                usuarioIds[autor] = db.insertar(
                    "Usuarios",
                    contentValuesOf(
                        "nombreUsuario" to autor,
                        "correoUsuario" to "autor${i + 1}@saborio.app", // placeholder
                        "fechaNacimientoUsuario" to "01/01/1990",
                        "generoUsuario" to "Otro",
                        "passwordUsuario" to "123456",
                        "fotoPerfilUsuario" to context.resources.getResourceEntryName(R.drawable.avatar_default),
                        "descripcionUsuario" to "Hola! Estoy usando Saborío!"
                    )
                )
            }
        val idUsuarioMuestra = usuarioIds.getValue(usuarioMuestra.nombre)

        listaRecetas.forEach { receta ->
            val idAutor = receta.nombreAutor?.let { usuarioIds[it] } ?: idUsuarioMuestra

            val idReceta = db.insertar(
                "Recetas",
                contentValuesOf(
                    "idUsuario" to idAutor,
                    "nombreReceta" to receta.nombre,
                    "descripcionBreveReceta" to receta.descripcionBreve,
                    "fotografiaReceta" to context.resources.getResourceEntryName(receta.fotografia),
                    "enlaceWebReceta" to receta.enlaceWeb,
                    "esPublicaReceta" to receta.esPublica,
                    "esSecretaReceta" to receta.esSecreta,
                    "fechaCreacion" to System.currentTimeMillis()
                )
            )

            receta.ingredientes.forEach { ing ->
                db.insertar(
                    "Ingredientes",
                    contentValuesOf(
                        "idReceta" to idReceta,
                        "nombreIngrediente" to ing.nombre,
                        "cantidadIngrediente" to ing.cantidad,
                        "unidadMedidaIngrediente" to ing.unidadMedida
                    )
                )
            }

            receta.pasosPreparacion.forEachIndexed { index, paso ->
                db.insertar(
                    "Pasos",
                    contentValuesOf(
                        "idReceta" to idReceta,
                        "numeroPaso" to index + 1,
                        "descripcionPaso" to paso
                    )
                )
            }

            receta.etiquetas.forEach { etiqueta ->
                val idEtiqueta = etiquetaIds.getOrPut(etiqueta.lowercase()) {
                    db.insertar(
                        "Etiquetas",
                        contentValuesOf(
                            "nombreEtiqueta" to etiqueta,
                            "esPredeterminadaEtiqueta" to false
                        )
                    )
                }
                db.insertar(
                    "RecetasEtiquetas",
                    contentValuesOf("idReceta" to idReceta, "idEtiqueta" to idEtiqueta)
                )
            }

            if (receta.esGuardada) {
                db.insertar(
                    "RecetasGuardadas",
                    contentValuesOf(
                        "idUsuario" to idUsuarioMuestra,
                        "idReceta" to idReceta,
                        "fechaGuardado" to System.currentTimeMillis()
                    )
                )
            }

            val calificadores = usuarioIds.values.filter { it != idAutor }
            val total = (receta.calificacion * calificadores.size).roundToInt()
            calificadores.forEachIndexed { i, idCalificador ->
                val puntuacion = total / calificadores.size + if (i < total % calificadores.size) 1 else 0
                db.insertar(
                    "Calificaciones",
                    contentValuesOf(
                        "idUsuario" to idCalificador,
                        "idReceta" to idReceta,
                        "puntuacionCalificacion" to puntuacion
                    )
                )
            }
        }
    }

    private fun SupportSQLiteDatabase.insertar(tabla: String, valores: ContentValues): Long =
        insert(tabla, OnConflictStrategy.IGNORE, valores)
}