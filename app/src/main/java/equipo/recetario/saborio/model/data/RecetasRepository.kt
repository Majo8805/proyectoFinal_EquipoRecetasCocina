package equipo.recetario.saborio.model.data

import equipo.recetario.saborio.model.data.database.dao.RecetaDao
import equipo.recetario.saborio.model.data.database.dao.UsuarioDao
import equipo.recetario.saborio.model.data.database.entities.IngredienteEntity
import equipo.recetario.saborio.model.data.database.entities.RecetaEntity
import equipo.recetario.saborio.model.data.database.entities.UsuarioEntity
import equipo.recetario.saborio.utilities.codificarImagenBase64
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

class RecetasRepository(
    private val recetaDao: RecetaDao,
    private val usuarioDao: UsuarioDao,
    private val remoto: RecetasRemoteDataSource,
    private val contexto: android.content.Context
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

        val recetaPersistida = receta.copy(
            fotografia = codificarImagenBase64(contexto, receta.fotografia)
        )
        val idLocal = recetaDao.guardarRecetaCompleta(
            recetaPersistida,
            ingredientes,
            pasos,
            etiquetas
        )

        remoto.guardar(
            idLocal.toString(),
            RecetaRemota(
                uidAutor = uidAutor,
                nombre = receta.nombre,
                descripcion = receta.descripcionBreve,
                fotografia = recetaPersistida.fotografia,
                ingredientes = ingredientes.map {
                    IngredienteRemoto(it.nombre, it.cantidad, it.unidadMedida)
                },
                pasos = pasos,
                etiquetas = etiquetas,
                enlaceWeb = receta.enlaceWeb,
                esPublica = receta.esPublica,
                fechaCreacion = receta.fechaCreacion
            )
        )

        return idLocal
    }

    suspend fun eliminarPublicacion(idReceta: Int) {
        remoto.eliminar(idReceta.toString())
    }

    suspend fun sincronizarPublicasAhora() {
        remoto.obtenerPublicasSincronizadas().forEach { sincronizada ->
            sincronizarEnRoom(sincronizada)
        }
    }

    suspend fun sincronizarRecetasDelAutorAhora(uidAutor: String) {
        remoto.obtenerRecetasDelAutor(uidAutor).forEach { sincronizada ->
            sincronizarEnRoom(sincronizada)
        }
    }

    fun observarPublicas(): Flow<Unit> = callbackFlow {
        val listener = remoto.escucharPublicas { sincronizadas ->
            launch {
                try {
                    sincronizadas.forEach { sincronizada ->
                        sincronizarEnRoom(sincronizada)
                    }
                    trySend(Unit)
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    android.util.Log.w("RecetasRepository", "Error al sincronizar recetas públicas", e)
                }
            }
        }

        awaitClose { listener.remove() }
    }

    private suspend fun sincronizarEnRoom(sincronizada: RecetaRemotaSincronizada) {
        val remota = sincronizada.receta
        if (remota.uidAutor.isBlank()) return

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
            autor = usuarioDao.obtenerOCrearPorUid(autorNuevo)
        }

        val autorFinal = autor ?: return
        val existente = recetaDao.obtenerRecetaCompleta(idRemoto)
        val fotoRemotaEsUrl = remota.fotografia.startsWith("https://") ||
            remota.fotografia.startsWith("http://")
        val fotoFinal = when {
            fotoRemotaEsUrl -> remota.fotografia
            remota.fotografia.isNotBlank() &&
                !remota.fotografia.startsWith("file:") &&
                !remota.fotografia.startsWith("content:") -> remota.fotografia
            existente?.receta?.fotografia?.contains("fotos_recetas") == true ->
                existente.receta.fotografia
            else -> remota.fotografia.ifBlank { existente?.receta?.fotografia.orEmpty() }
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
                esPublica = remota.esPublica,
                esSecreta = !remota.esPublica,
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