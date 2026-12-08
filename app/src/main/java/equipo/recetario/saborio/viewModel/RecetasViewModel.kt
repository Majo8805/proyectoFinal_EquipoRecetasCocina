package equipo.recetario.saborio.viewModel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import equipo.recetario.saborio.model.data.AuthRepository
import equipo.recetario.saborio.model.data.InteraccionesRemoteDataSource
import equipo.recetario.saborio.model.data.database.SaborioDatabase
import equipo.recetario.saborio.model.data.RecetasRemoteDataSource
import equipo.recetario.saborio.model.data.RecetasRepository
import equipo.recetario.saborio.model.data.database.entities.CalificacionEntity
import equipo.recetario.saborio.model.data.database.entities.EtiquetaEntity
import equipo.recetario.saborio.model.data.database.entities.RecetaGuardadaEntity
import equipo.recetario.saborio.model.data.database.mappers.toDomain
import equipo.recetario.saborio.model.domain.Receta
import equipo.recetario.saborio.utilities.filtrarPorEtiqueta
import java.text.Normalizer
import com.google.firebase.firestore.ListenerRegistration
import equipo.recetario.saborio.model.data.database.entities.UsuarioEntity
import equipo.recetario.saborio.model.data.UsuariosRemoteDataSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecetasViewModel(context: Context) : ViewModel() {
    private val appContext = context.applicationContext
    private val database = SaborioDatabase.getInstance(appContext)
    private val recetaConsultaDao = database.recetaConsultaDao()
    private val guardadosDao = database.guardadosDao()
    private val calificacionDao = database.calificacionDao()
    private val usuarioDao = database.usuarioDao()
    private var listenerGuardados: ListenerRegistration? = null
    private val listenersCalificaciones = mutableMapOf<Int, ListenerRegistration>()
    private val authRepository = AuthRepository()
    private val interaccionesRemote = InteraccionesRemoteDataSource()
    private val recetasRepository = RecetasRepository(
        recetaDao = database.recetaDao(),
        usuarioDao = usuarioDao,
        remoto = RecetasRemoteDataSource(),
        contexto = appContext
    )

    init {
        viewModelScope.launch {
            recetasRepository.observarPublicas().collect { }
        }
    }

    val etiquetasDisponibles: StateFlow<List<EtiquetaEntity>> =
        database.etiquetaDao()
            .observarEtiquetas()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var recetasAMostrar by mutableStateOf<List<Receta>>(emptyList())
        private set

    val hayRecetas: Boolean
        get() = recetasAMostrar.isNotEmpty()

    var textoBusqueda by mutableStateOf("")
        private set

    private var todasLasRecetas: List<Receta> = emptyList()
    private var listaBasePorPestaña: List<Receta> = emptyList()
    private var pestanaActual = "Inicio"
    private var idUsuarioActual = 0
    private var observadorRecetas: Job? = null
    private var ordenAscendente = false
    private var ordenSeleccionado = false

    var categoriaSeleccionada by mutableStateOf("Todas")
        private set

    val titulo: String
        get() = when (pestanaActual) {
            "Inicio" -> "Mis Recetas"
            "Guardadas" -> "Guardadas"
            else -> "Explorar"
        }

    val mostrarBotonGuardar: Boolean
        get() = pestanaActual == "Explorar" || pestanaActual == "Guardadas"

    // Todas las recetas desde Room: autor (JOIN), promedio y "guardada" para este usuario
    private fun observarTodasLasRecetas(idUsuario: Int): Flow<List<Receta>> =
        combine(
            recetaConsultaDao.observarRecetasCompletas(),
            calificacionDao.observarResumenes(),
            guardadosDao.observarIdsGuardados(idUsuario)
        ) { recetas, resumenes, idsGuardados ->
            val resumenPorReceta = resumenes.associateBy { it.idReceta }
            recetas.map { completa ->
                completa.toDomain(
                    context = appContext,
                    resumen = resumenPorReceta[completa.receta.id],
                    esGuardada = completa.receta.id in idsGuardados
                )
            }
        }

    fun observarMisRecetas(idUsuario: Int): Flow<List<Receta>> =
        observarTodasLasRecetas(idUsuario).map { lista ->
            lista.filter { it.idAutor == idUsuario && !it.esSecreta }
        }

    fun observarRecetasSecretas(idUsuario: Int): Flow<List<Receta>> =
        observarTodasLasRecetas(idUsuario).map { lista ->
            lista.filter { it.idAutor == idUsuario && it.esSecreta }
        }

    fun observarReceta(recetaId: String, idUsuario: Int): Flow<Receta?> {
        val id = recetaId.toIntOrNull() ?: return flowOf(null)
        return combine(
            recetaConsultaDao.observarRecetaCompleta(id),
            calificacionDao.observarResumen(id),
            guardadosDao.observarEsGuardada(idUsuario, id)
        ) { completa, resumen, guardada ->
            completa?.toDomain(appContext, resumen, guardada)
        }
    }

    fun observarMiCalificacion(idUsuario: Int, recetaId: String): Flow<Int?> {
        val id = recetaId.toIntOrNull() ?: return flowOf(null)
        return calificacionDao.observarMiCalificacion(idUsuario, id)
    }

    fun cargarRecetas(pestana: String, idUsuario: Int) {
        iniciarSincronizacionInteracciones(idUsuario)
        pestanaActual = pestana
        idUsuarioActual = idUsuario
        textoBusqueda = ""
        authRepository.usuarioActual?.uid?.let { uid ->
            viewModelScope.launch {
                try {
                    recetasRepository.sincronizarRecetasDelAutorAhora(uid)
                } catch (e: Exception) {
                    android.util.Log.e(
                        "RecetasViewModel",
                        "Error al restaurar las recetas del usuario",
                        e
                    )
                }
            }
        }
        observadorRecetas?.cancel()
        observadorRecetas = viewModelScope.launch {
            observarTodasLasRecetas(idUsuario).collect { recetas ->
                todasLasRecetas = recetas
                iniciarSincronizacionCalificaciones(recetas)
                actualizarListaVisible()
            }
        }
    }

    private fun iniciarSincronizacionInteracciones(idUsuarioLocal: Int) {
        val uidFirebase = authRepository.usuarioActual?.uid ?: return

        listenerGuardados?.remove()
        listenerGuardados = interaccionesRemote.escucharGuardados(uidFirebase) { idsGuardados ->
            viewModelScope.launch {
                try {
                    recetasRepository.sincronizarPublicasAhora()
                    val idsLocalesExistentes = if (idsGuardados.isEmpty()) {
                        emptyList()
                    } else {
                        recetaConsultaDao.obtenerIdsExistentes(idsGuardados.toList())
                    }
                    guardadosDao.eliminarTodosPorUsuario(idUsuarioLocal)
                    idsLocalesExistentes.forEach { idReceta ->
                        guardadosDao.agregarRecetaGuardada(
                            RecetaGuardadaEntity(
                                idUsuario = idUsuarioLocal,
                                idReceta = idReceta
                            )
                        )
                    }
                } catch (e: Exception) {
                    android.util.Log.e(
                        "RecetasViewModel",
                        "Error al sincronizar recetas guardadas",
                        e
                    )
                }
            }
        }

        iniciarSincronizacionCalificaciones(todasLasRecetas)
    }

    private fun iniciarSincronizacionCalificaciones(recetas: List<Receta>) {
        val idsActuales = recetas.mapNotNull { it.id.toIntOrNull() }.toSet()
        listenersCalificaciones.keys.filter { it !in idsActuales }.forEach { id ->
            listenersCalificaciones.remove(id)?.remove()
        }

        recetas.forEach { receta ->
            val idReceta = receta.id.toIntOrNull() ?: return@forEach
            if (idReceta in listenersCalificaciones) return@forEach
            val listener = interaccionesRemote.escucharCalificaciones(idReceta) { calificaciones ->
                viewModelScope.launch {
                    try {
                        calificacionDao.eliminarCalificacionesReceta(idReceta)

                        calificaciones.forEach { (uid, puntuacion) ->
                            var usuario = usuarioDao.obtenerPorUid(uid)
                            if (usuario == null) {
                                val perfil = UsuariosRemoteDataSource().obtener(uid)
                                val nuevoUsuario = UsuarioEntity(
                                    uidFirebase = uid,
                                    nombre = perfil?.nombre?.ifBlank { "Usuario" } ?: "Usuario",
                                    correo = perfil?.correo.orEmpty(),
                                    fechaNacimiento = perfil?.fechaNacimiento.orEmpty(),
                                    genero = perfil?.genero.orEmpty(),
                                    fotoPerfil = perfil?.fotoPerfil?.ifBlank { "avatar_default" } ?: "avatar_default",
                                    descripcionUsuario = perfil?.descripcionUsuario ?: "Hola! Estoy usando Saborío!"
                                )
                                usuario = usuarioDao.obtenerOCrearPorUid(nuevoUsuario)
                            }

                            val usuarioSincronizado = usuario ?: return@launch
                            calificacionDao.calificar(
                                CalificacionEntity(
                                    idUsuario = usuarioSincronizado.id,
                                    idReceta = idReceta,
                                    puntuacion = puntuacion
                                )
                            )
                        }
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        android.util.Log.w("RecetasViewModel", "Error al sincronizar calificaciones", e)
                    }
                }
            }
            listenersCalificaciones[idReceta] = listener
        }
    }

    private fun String.limpiarTexto(): String =
        Normalizer.normalize(this, Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .lowercase()
            .trim()

    fun actualizarBusqueda(nuevoTexto: String) {
        textoBusqueda = nuevoTexto
        actualizarListaVisible()
    }

    fun ordenarPorEstrellas() {
        ordenAscendente = !ordenAscendente
        ordenSeleccionado = true
        actualizarListaVisible()
    }

    fun seleccionarCategoria(categoria: String) {
        categoriaSeleccionada = categoria
        actualizarListaVisible()
    }

    // Escribe en Room; el Flow se encarga de refrescar las listas y el detalle
    fun cambiarEstadoGuardado(idUsuario: Int, receta: Receta) {
        val idReceta = receta.id.toIntOrNull() ?: return
        viewModelScope.launch {
            val uidFirebase = authRepository.usuarioActual?.uid ?: return@launch
            val guardadoId = guardadosDao.obtenerIdRecetaGuardada(idUsuario, idReceta)

            if (guardadoId != null) {
                guardadosDao.eliminarPorUsuarioYReceta(idUsuario, idReceta)
                try {
                    interaccionesRemote.eliminarRecetaGuardada(uidFirebase, idReceta)
                } catch (_: Exception) {
                }
            } else {
                guardadosDao.agregarRecetaGuardada(
                    RecetaGuardadaEntity(idUsuario = idUsuario, idReceta = idReceta)
                )
                try {
                    interaccionesRemote.guardarRecetaGuardada(uidFirebase, idReceta)
                } catch (_: Exception) {
                }
            }
        }
    }

    fun calificar(idUsuario: Int, receta: Receta, puntuacion: Int) {
        val idReceta = receta.id.toIntOrNull() ?: return
        viewModelScope.launch {
            val uidFirebase = authRepository.usuarioActual?.uid ?: return@launch
            calificacionDao.calificar(
                CalificacionEntity(idUsuario = idUsuario, idReceta = idReceta, puntuacion = puntuacion)
            )
            try {
                interaccionesRemote.guardarCalificacion(uidFirebase, idReceta, puntuacion)
            } catch (_: Exception) {
            }
        }
    }

    private fun actualizarListaVisible() {
        listaBasePorPestaña = when (pestanaActual) {
            "Inicio" -> todasLasRecetas.filter {
                it.idAutor == idUsuarioActual && !it.esSecreta
            }
            "Explorar" -> todasLasRecetas.filter {
                it.esPublica && it.idAutor != idUsuarioActual
            }
            "Guardadas" -> todasLasRecetas.filter { it.esGuardada }
            else -> emptyList()
        }

        val filtradasPorEtiqueta = filtrarPorEtiqueta(
            listaBasePorPestaña,
            categoriaSeleccionada
        )
        val texto = textoBusqueda.limpiarTexto()
        val filtradas = if (texto.isBlank()) {
            filtradasPorEtiqueta
        } else {
            filtradasPorEtiqueta.filter { it.nombre.limpiarTexto().contains(texto) }
        }

        recetasAMostrar = when {
            !ordenSeleccionado -> filtradas
            ordenAscendente -> filtradas.sortedBy { it.calificacion }
            else -> filtradas.sortedByDescending { it.calificacion }
        }
    }

    override fun onCleared() {
        listenerGuardados?.remove()
        listenersCalificaciones.values.forEach { it.remove() }
        listenersCalificaciones.clear()
        super.onCleared()
    }
}