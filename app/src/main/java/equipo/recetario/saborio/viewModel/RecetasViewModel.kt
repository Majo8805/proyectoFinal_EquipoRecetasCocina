package equipo.recetario.saborio.viewModel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import equipo.recetario.saborio.model.data.database.SaborioDatabase
import equipo.recetario.saborio.model.data.database.entities.EtiquetaEntity
import equipo.recetario.saborio.model.data.database.mappers.toDomain
import equipo.recetario.saborio.model.data.database.relations.RecetaCompleta
import equipo.recetario.saborio.model.data.filtrarPorEtiqueta
import equipo.recetario.saborio.model.data.guardadoGlobalDeRecetas
import equipo.recetario.saborio.model.domain.Receta
import java.text.Normalizer
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecetasViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val database = SaborioDatabase.getInstance(application)
    private val recetaConsultaDao = database.recetaConsultaDao()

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
    private var nombreUsuarioActual = ""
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

    fun observarRecetasCompletas(): Flow<List<RecetaCompleta>> =
        recetaConsultaDao.observarRecetasCompletas()

    fun observarRecetaCompleta(recetaId: String): Flow<Receta?> {
        val id = recetaId.toIntOrNull() ?: return flowOf(null)
        return recetaConsultaDao.observarRecetaCompleta(id)
            .map { it?.toDomain(appContext) }
    }

    fun observarPromedioCalificacion(recetaId: String): Flow<Float?> {
        val id = recetaId.toLongOrNull() ?: return flowOf(null)
        return database.calificacionDao().observarPromedio(id)
    }

    fun cargarRecetas(pestana: String, nombreUsuario: String) {
        pestanaActual = pestana
        nombreUsuarioActual = nombreUsuario
        textoBusqueda = ""
        observadorRecetas?.cancel()
        observadorRecetas = viewModelScope.launch {
            observarRecetasCompletas().collect { recetas ->
                todasLasRecetas = recetas.map { it.toDomain(appContext) }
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

    fun cambiarEstadoGuardado(recetaSeleccionada: Receta) {
        guardadoGlobalDeRecetas(recetaSeleccionada.nombre)
        todasLasRecetas = todasLasRecetas.map { receta ->
            if (receta.nombre == recetaSeleccionada.nombre) {
                receta.copy(esGuardada = !receta.esGuardada)
            } else {
                receta
            }
        }
        actualizarListaVisible()
    }

    private fun actualizarListaVisible() {
        listaBasePorPestaña = when (pestanaActual) {
            "Inicio" -> todasLasRecetas.filter {
                it.nombreAutor == nombreUsuarioActual && !it.esSecreta
            }
            "Explorar" -> todasLasRecetas.filter {
                it.esPublica && it.nombreAutor != nombreUsuarioActual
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
