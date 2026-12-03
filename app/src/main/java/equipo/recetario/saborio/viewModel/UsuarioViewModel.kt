package equipo.recetario.saborio.viewModel

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import equipo.recetario.saborio.R
import equipo.recetario.saborio.SaborioApplication
import equipo.recetario.saborio.model.data.correoTieneFormatoValido
import equipo.recetario.saborio.model.data.database.entities.RecetaGuardadaEntity
import equipo.recetario.saborio.model.data.database.mappers.toDomain
import equipo.recetario.saborio.model.data.database.mappers.toEntity
import equipo.recetario.saborio.model.domain.Usuario
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.UUID
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SaborioApplication
    private val usuarioDao = app.database.usuarioDao()
    private val guardadosDao = app.database.guardadosDao()
    private val sesionPreferences = app.sesionPreferences

    val modoOscuro: Flow<Boolean?> = sesionPreferences.modoOscuro

    fun cambiarModoOscuro(activo: Boolean) {
        viewModelScope.launch {
            sesionPreferences.guardarModoOscuro(activo)
        }
    }

    var usuarioActivo by mutableStateOf<Usuario?>(null)
        private set

    private val _idsGuardados = MutableStateFlow<List<Int>>(emptyList())
    val idsGuardados: StateFlow<List<Int>> = _idsGuardados.asStateFlow()

    val actividadMensual: StateFlow<List<Pair<String, Int>>> = sesionPreferences.idUsuarioActivo
        .flatMapLatest { idUsuario ->
            if (idUsuario == null) flowOf(emptyList<Pair<String, Int>>())
            else guardadosDao.observarFechasGuardadas(idUsuario).map { fechas ->
                calcularActividadUltimos6Meses(fechas)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private fun calcularActividadUltimos6Meses(fechas: List<Long>): List<Pair<String, Int>> {
        val hoy = java.time.YearMonth.now()
        val ultimos6Meses = (5 downTo 0).map { offset ->
            hoy.minusMonths(offset.toLong())
        }

        val conteoPorMes = fechas.mapNotNull { epochMs ->
            try {
                java.time.YearMonth.from(
                    java.time.Instant.ofEpochMilli(epochMs)
                        .atZone(java.time.ZoneId.systemDefault())
                )
            } catch (_: Exception) {
                null
            }
        }.groupingBy { it }.eachCount()

        return ultimos6Meses.map { yearMonth ->
            val nombreMes = yearMonth.month.getDisplayName(
                java.time.format.TextStyle.SHORT,
                java.util.Locale.forLanguageTag("es-ES")
            ).replaceFirstChar { it.uppercase() }.take(3)

            val cantidad = conteoPorMes[yearMonth] ?: 0
            nombreMes to cantidad
        }
    }

    private var jobObservarGuardados: Job? = null

    var sesionCargada by mutableStateOf(false)
        private set

    init {
        restaurarSesion()
    }

    private fun restaurarSesion() {
        viewModelScope.launch {
            try {
                val idGuardado = sesionPreferences.idUsuarioActivo.first()
                if (idGuardado != null) {
                    val entity = usuarioDao.obtenerPorId(idGuardado)
                    if (entity != null) {
                        usuarioActivo = entity.toDomain(getApplication())
                        observarRecetasGuardadas(entity.id)
                    } else {
                        // El usuario ya no existe en Room: limpiamos la sesión
                        sesionPreferences.cerrarSesion()
                    }
                }
            } catch (_: Exception) {
                // Si algo falla, simplemente se muestra el login
            } finally {
                sesionCargada = true
            }
        }
    }

    var nombre by mutableStateOf("")
        private set

    var correo by mutableStateOf("")
        private set

    var fechaNacimiento by mutableStateOf("")
        private set

    var genero by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var confirmarPassword by mutableStateOf("")
        private set

    fun actualizarNombre(valor: String) {
        nombre = valor
    }

    private var correoYaRegistrado by mutableStateOf(false)
    private var jobVerificarCorreo: Job? = null

    fun actualizarCorreo(valor: String) {
        correo = valor
        verificarCorreoEnRoom(valor)
    }

    private fun verificarCorreoEnRoom(valor: String) {
        jobVerificarCorreo?.cancel()
        val limpio = valor.trim()
        if (limpio.isBlank()) {
            correoYaRegistrado = false
            return
        }
        jobVerificarCorreo = viewModelScope.launch {
            correoYaRegistrado = usuarioDao.contarPorCorreo(limpio) > 0
        }
    }

    fun correoDisponible(): Boolean = !correoYaRegistrado

    fun actualizarFecha(valor: String) {
        fechaNacimiento = valor
    }

    fun actualizarGenero(valor: String) {
        genero = valor
    }

    fun actualizarPassword(valor: String) {
        password = valor
    }

    fun actualizarConfirmPassword(valor: String) {
        confirmarPassword = valor
    }

    fun correoValido(valor: String = correo): Boolean {
        return correoTieneFormatoValido(valor)
    }

    fun passwordsCoinciden(): Boolean {
        return password == confirmarPassword
    }

    fun fechaNacimientoValida(): Boolean {
        val fecha = try {
            LocalDate.parse(
                fechaNacimiento,
                DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT)
            )
        } catch (_: DateTimeParseException) {
            return false
        }

        return fecha.isBefore(LocalDate.now())
    }

    fun formularioValido(): Boolean {
        return nombre.isNotBlank()
                && correoValido()
                && fechaNacimientoValida()
                && genero in generosValidos
                && password.length >= 8
                && passwordsCoinciden()
                && correoDisponible()
    }

    fun login(correoInput: String, passwordInput: String, onResultado: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val entity = usuarioDao.login(correoInput, passwordInput)
                if (entity != null) {
                    val domainUser = entity.toDomain(getApplication())
                    usuarioActivo = domainUser
                    observarRecetasGuardadas(entity.id)
                    sesionPreferences.guardarSesion(entity.id)
                    onResultado(true, null)
                } else {
                    onResultado(false, "Correo o contraseña incorrectos.")
                }
            } catch (e: Exception) {
                onResultado(false, e.message ?: "Error al iniciar sesión.")
            }
        }
    }

    fun registrarUsuario(onResultado: (Boolean, String?) -> Unit) {
        if (!formularioValido()) {
            onResultado(false, "El formulario contiene datos inválidos.")
            return
        }

        viewModelScope.launch {
            try {
                val nuevoUsuarioDomain = Usuario(
                    id = "0",
                    nombre = nombre.trim(),
                    correo = correo.trim(),
                    fechaNacimiento = fechaNacimiento,
                    genero = genero,
                    password = password,
                    fotoPerfil = R.drawable.avatar_default,
                    descripcionUsuario = "Hola! Estoy usando Saborío!",
                )
                val entity = nuevoUsuarioDomain.toEntity(getApplication())
                val idGenerado = usuarioDao.registrarUsuario(entity)

                if (idGenerado > 0) {
                    val usuarioGuardado = nuevoUsuarioDomain.copy(id = idGenerado.toString())
                    usuarioActivo = usuarioGuardado
                    observarRecetasGuardadas(idGenerado.toInt())
                    sesionPreferences.guardarSesion(idGenerado.toInt())
                    onResultado(true, null)
                } else {
                    onResultado(false, "Error al registrar el usuario.")
                }
            } catch (_: SQLiteConstraintException) {
                onResultado(false, "El correo electrónico ya está registrado.")
            } catch (e: Exception) {
                onResultado(false, e.message ?: "Error inesperado al registrar.")
            }
        }
    }

    fun loginConBiometria(onResultado: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val id = sesionPreferences.idUsuarioBiometrico().first()
                val entity = id?.let { usuarioDao.obtenerPorId(it) }

                if (entity != null) {
                    usuarioActivo = entity.toDomain(getApplication())
                    observarRecetasGuardadas(entity.id)
                    sesionPreferences.guardarSesion(entity.id)
                    onResultado(true, null)
                } else {
                    onResultado(false, "Inicia sesión con correo y contraseña primero.")
                }
            } catch (e: Exception) {
                onResultado(false, e.message ?: "Error al iniciar sesión con huella.")
            }
        }
    }

    fun actualizarUsuario(usuarioActualizado: Usuario, onResultado: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            try {
                val entity = usuarioActualizado.toEntity(getApplication())
                usuarioDao.actualizarUsuario(entity)
                usuarioActivo = usuarioActualizado
                onResultado(true)
            } catch (_: Exception) {
                onResultado(false)
            }
        }
    }

    fun logout() {
        jobObservarGuardados?.cancel()
        jobObservarGuardados = null
        _idsGuardados.value = emptyList()
        usuarioActivo = null
        viewModelScope.launch { sesionPreferences.cerrarSesion() }
    }

    fun alternarGuardado(idReceta: Int) {
        val usuario = usuarioActivo ?: return
        val idUsuario = usuario.id.toIntOrNull() ?: return

        viewModelScope.launch {
            val guardadoId = guardadosDao.obtenerIdRecetaGuardada(idUsuario, idReceta)
            if (guardadoId != null) {
                guardadosDao.eliminarPorUsuarioYReceta(idUsuario, idReceta)
            } else {
                guardadosDao.agregarRecetaGuardada(
                    RecetaGuardadaEntity(
                        idUsuario = idUsuario,
                        idReceta = idReceta,
                    )
                )
            }
        }
    }

    private fun observarRecetasGuardadas(idUsuario: Int) {
        jobObservarGuardados?.cancel()
        jobObservarGuardados = viewModelScope.launch {
            guardadosDao.observarIdsGuardados(idUsuario).collect { ids ->
                _idsGuardados.value = ids
            }
        }
    }

    private companion object {
        val generosValidos = setOf(
            "Femenino",
            "Masculino",
            "Otros",
            "Prefiero no decirlo"
        )
    }
}