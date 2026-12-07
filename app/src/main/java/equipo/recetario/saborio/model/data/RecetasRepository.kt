package equipo.recetario.saborio.model.data

import equipo.recetario.saborio.model.data.database.dao.RecetaDao
import equipo.recetario.saborio.model.data.database.dao.UsuarioDao
import equipo.recetario.saborio.model.data.database.entities.IngredienteEntity
import equipo.recetario.saborio.model.data.database.entities.RecetaEntity
import equipo.recetario.saborio.model.data.database.entities.UsuarioEntity
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

class RecetasRepository(
    private val recetaDao: RecetaDao,
    private val usuarioDao: UsuarioDao,
    private val remoto: RecetasRemoteDataSource
) {
    suspend fun guardarReceta(
        receta: RecetaEntity,
        ingredientes: List<IngredienteEntity>,
        pasos: List<String>,
        etiquetas: List<String>,
        uidAutor: String
    ): Int {
        if (receta.id != 0) {
            val existente = recetaDao.obtenerRecetaCompleta(receta.id)
                ?: throw IllegalStateException("La receta no existe")
            val autor = usuarioDao.obtenerPorId(existente.receta.idUsuario)
            if (autor?.uidFirebase != uidAutor) {
                throw SecurityException("Solo el autor puede editar esta receta")
            }
        }

        val idLocal = recetaDao.guardarRecetaCompleta(
            receta,
            ingredientes,
            pasos,
            etiquetas
        )

        if (receta.esPublica) {
            try {
                remoto.guardar(
                    idLocal.toString(),
                    RecetaRemota(
                        uidAutor = uidAutor,
                        nombre = receta.nombre,
                        descripcion = receta.descripcionBreve,
                        fotografia = receta.fotografia,
                        ingredientes = ingredientes.map {
                            IngredienteRemoto(it.nombre, it.cantidad, it.unidadMedida)
                        },
                        pasos = pasos,
                        etiquetas = etiquetas,
                        enlaceWeb = receta.enlaceWeb,
                        esPublica = true,
                        fechaCreacion = receta.fechaCreacion
                    )
                )
            } catch (e: Exception) {
                android.util.Log.e("SaborioFirestore", "Error al subir receta a Firestore: ${e.message}", e)
            }
        } else {
            try {
                remoto.eliminar(idLocal.toString())
            } catch (_: Exception) {
            }
        }

        return idLocal
    }

    suspend fun eliminarPublicacion(idReceta: Int) {
        remoto.eliminar(idReceta.toString())
    }

    fun observarPublicas(): Flow<Unit> = callbackFlow {
        val listener = remoto.escucharPublicas { sincronizadas ->
            launch {
                sincronizadas.forEach { sincronizada ->
                    sincronizarEnRoom(sincronizada)
                }
                trySend(Unit)
            }
        }

        awaitClose { listener.remove() }
    }

    private suspend fun sincronizarEnRoom(sincronizada: RecetaRemotaSincronizada) {
        val remota = sincronizada.receta
        if (!remota.esPublica || remota.uidAutor.isBlank()) return

        val idRemoto = sincronizada.idDocumento.toIntOrNull() ?: return

        var autor = usuarioDao.obtenerPorUid(remota.uidAutor)
        if (autor == null) {
            val perfil = UsuariosRemoteDataSource().obtener(remota.uidAutor)
            val autorNuevo = UsuarioEntity(
                uidFirebase = remota.uidAutor,
                nombre = perfil?.nombre?.ifBlank { "Usuario" } ?: "Usuario",
                correo = perfil?.correo.orEmpty(),
                fechaNacimiento = perfil?.fechaNacimiento.orEmpty(),
                genero = perfil?.genero.orEmpty(),
                fotoPerfil = perfil?.fotoPerfil?.ifBlank { "avatar_default" } ?: "avatar_default",
                descripcionUsuario = perfil?.descripcionUsuario ?: "Hola! Estoy usando Saborío!"
            )
            val idLocal = usuarioDao.registrarUsuario(autorNuevo).toInt()
            autor = autorNuevo.copy(id = idLocal)
        }

        val autorFinal = autor ?: return
        val existente = recetaDao.obtenerRecetaCompleta(idRemoto)
        val fotoFinal = if (existente != null && existente.receta.fotografia.contains("fotos_recetas") && !remota.fotografia.contains("fotos_recetas")) {
            existente.receta.fotografia
        } else {
            remota.fotografia.ifBlank { existente?.receta?.fotografia.orEmpty() }
        }

        recetaDao.sincronizarRecetaCompleta(
            idRemoto = idRemoto,
            receta = RecetaEntity(
                id = idRemoto,
                idUsuario = autorFinal.id,
                nombre = remota.nombre,
                descripcionBreve = remota.descripcion,
                fotografia = fotoFinal,
                enlaceWeb = remota.enlaceWeb,
                esPublica = true,
                esSecreta = false,
                fechaCreacion = remota.fechaCreacion
            ),
            ingredientes = remota.ingredientes.map {
                IngredienteEntity(
                    idReceta = idRemoto,
                    nombre = it.nombre,
                    cantidad = it.cantidad,
                    unidadMedida = it.unidad
                )
            },
            pasos = remota.pasos,
            etiquetas = remota.etiquetas
        )
    }
}