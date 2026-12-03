package equipo.recetario.saborio.viewModel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import equipo.recetario.saborio.model.data.database.SaborioDatabase
import equipo.recetario.saborio.model.data.database.entities.CalificacionEntity
import equipo.recetario.saborio.model.data.database.entities.EtiquetaEntity
import equipo.recetario.saborio.model.data.database.entities.RecetaGuardadaEntity
import equipo.recetario.saborio.model.data.database.mappers.toDomain
import equipo.recetario.saborio.model.data.filtrarPorEtiqueta
import equipo.recetario.saborio.model.domain.Receta
import java.text.Normalizer
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecetasViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val database = SaborioDatabase.getInstance(application)
    private val recetaConsultaDao = database.recetaConsultaDao()
    private val guardadosDao = database.guardadosDao()
    private val calificacionDao = database.calificacionDao()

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
        pestanaActual = pestana
        idUsuarioActual = idUsuario
        textoBusqueda = ""
        observadorRecetas?.cancel()
        observadorRecetas = viewModelScope.launch {
            observarTodasLasRecetas(idUsuario).collect { recetas ->
                todasLasRecetas = recetas
                actualizarListaVisible()
            }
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
            val guardadoId = guardadosDao.obtenerIdRecetaGuardada(idUsuario, idReceta)
            if (guardadoId != null) {
                guardadosDao.eliminarPorUsuarioYReceta(idUsuario, idReceta)
            } else {
                guardadosDao.agregarRecetaGuardada(
                    RecetaGuardadaEntity(idUsuario = idUsuario, idReceta = idReceta)
                )
            }
        }
    }

    fun calificar(idUsuario: Int, receta: Receta, puntuacion: Int) {
        val idReceta = receta.id.toIntOrNull() ?: return
        viewModelScope.launch {
            calificacionDao.calificar(
                CalificacionEntity(idUsuario = idUsuario, idReceta = idReceta, puntuacion = puntuacion)
            )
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
}