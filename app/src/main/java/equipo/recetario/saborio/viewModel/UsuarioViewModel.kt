package equipo.recetario.saborio.viewModel

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import equipo.recetario.saborio.R
import equipo.recetario.saborio.utilities.correoTieneFormatoValido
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
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import equipo.recetario.saborio.model.data.AuthRepository
import equipo.recetario.saborio.model.data.PerfilRemoto
import equipo.recetario.saborio.model.data.UsuariosRemoteDataSource
import equipo.recetario.saborio.model.data.database.entities.UsuarioEntity
import equipo.recetario.saborio.model.data.SesionPreferences
import equipo.recetario.saborio.model.data.database.SaborioDatabase
import equipo.recetario.saborio.utilities.codificarImagenBase64

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModel(context: Context) : ViewModel() {

    private val appContext = context.applicationContext
    private val database = SaborioDatabase.getInstance(appContext)
    private val usuarioDao = database.usuarioDao()
    private val guardadosDao = database.guardadosDao()
    private val sesionPreferences = SesionPreferences(appContext)
    private val authRepository = AuthRepository()
    private val usuariosRemoto = UsuariosRemoteDataSource()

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
                if (idGuardado != null && authRepository.usuarioActual != null) {
                    val entity = usuarioDao.obtenerPorId(idGuardado)
                    if (entity != null) {
                        usuarioActivo = entity.toDomain(appContext)
                        observarRecetasGuardadas(entity.id)
                    } else {
                        sesionPreferences.cerrarSesion()
                    }
                } else if (idGuardado != null) {
                    sesionPreferences.cerrarSesion()
                }
            } catch (_: Exception) {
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

    fun actualizarCorreo(valor: String) {
        correo = valor
        correoYaRegistrado = false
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

    fun limpiarFormulario() {
        nombre = ""
        correo = ""
        fechaNacimiento = ""
        genero = ""
        password = ""
        confirmarPassword = ""
        correoYaRegistrado = false
    }

    private suspend fun entrarComoUsuario(
        uid: String,
        correoAuth: String,
        perfilInicial: PerfilRemoto? = null
    ): Usuario {
        val perfil = perfilInicial ?: usuariosRemoto.obtener(uid) ?: PerfilRemoto(
            nombre = correoAuth.substringBefore("@"),
            correo = correoAuth,
            fechaNacimiento = "01/01/2000",
            genero = "Prefiero no decirlo"
        ).also { usuariosRemoto.guardar(uid, it) }

        val base = UsuarioEntity(
            uidFirebase = uid,
            nombre = perfil.nombre,
            correo = perfil.correo,
            fechaNacimiento = perfil.fechaNacimiento,
            genero = perfil.genero,
            fotoPerfil = perfil.fotoPerfil,
            descripcionUsuario = perfil.descripcionUsuario
        )
        val idLocal = usuarioDao.obtenerOCrearPorUid(base).id
        val entity = base.copy(id = idLocal)
        usuarioDao.actualizarUsuario(entity)

        val domain = entity.toDomain(appContext)
        usuarioActivo = domain
        observarRecetasGuardadas(idLocal)
        sesionPreferences.guardarSesion(idLocal)
        return domain
    }

    fun login(correoInput: String, passwordInput: String, onResultado: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            authRepository.iniciarSesion(correoInput, passwordInput)
                .onSuccess { user ->
                    try {
                        entrarComoUsuario(user.uid, user.email ?: correoInput.trim())
                        onResultado(true, null)
                    } catch (e: Exception) {
                        onResultado(false, e.message ?: "Error al cargar tu perfil.")
                    }
                }
                .onFailure { onResultado(false, it.message) }
        }
    }

    fun registrarUsuario(onResultado: (Boolean, String?) -> Unit) {
        if (!formularioValido()) {
            onResultado(false, "El formulario contiene datos inválidos.")
            return
        }

        viewModelScope.launch {
            authRepository.registrar(correo, password)
                .onSuccess { user ->
                    try {
                        val perfil = PerfilRemoto(
                            nombre = nombre.trim(),
                            correo = correo.trim(),
                            fechaNacimiento = fechaNacimiento,
                            genero = genero,
                            fotoPerfil = "avatar_default"
                        )
                        usuariosRemoto.guardar(user.uid, perfil)
                        entrarComoUsuario(user.uid, perfil.correo, perfil)
                        limpiarFormulario()
                        onResultado(true, null)
                    } catch (e: Exception) {
                        onResultado(false, e.message ?: "No se pudo guardar tu perfil.")
                    }
                }
                .onFailure { error ->
                    if (error.cause is FirebaseAuthUserCollisionException) correoYaRegistrado = true
                    onResultado(false, error.message)
                }
        }
    }

    fun loginConBiometria(onResultado: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val id = sesionPreferences.idUsuarioBiometrico().first()
                val entity = id?.let { usuarioDao.obtenerPorId(it) }

                // La huella solo reabre la sesión si Firebase sigue autenticado con ese mismo usuario
                if (entity != null && authRepository.usuarioActual?.uid == entity.uidFirebase) {
                    usuarioActivo = entity.toDomain(appContext)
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

    fun actualizarUsuario(
        usuarioActualizado: Usuario,
        onResultado: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            try {
                val uid = checkNotNull(authRepository.usuarioActual?.uid) { "Sin sesión de Firebase" }
                val entityInicial = usuarioActualizado.toEntity(appContext, uid)
                val fotoPerfil = codificarImagenBase64(appContext, entityInicial.fotoPerfil)
                val entity = entityInicial.copy(fotoPerfil = fotoPerfil)
                val usuarioPersistido = entity.toDomain(appContext)

                usuarioDao.actualizarUsuario(entity)
                usuarioActivo = usuarioPersistido
                try {
                    usuariosRemoto.guardarEnSegundoPlano(
                        uid,
                        PerfilRemoto(
                            nombre = entity.nombre,
                            correo = entity.correo,
                            fechaNacimiento = entity.fechaNacimiento,
                            genero = entity.genero,
                            fotoPerfil = entity.fotoPerfil,
                            descripcionUsuario = entity.descripcionUsuario
                        )
                    )
                } catch (e: Exception) {
                    android.util.Log.e(
                        "UsuarioViewModel",
                        "Perfil guardado localmente, pero no se pudo iniciar su sincronización",
                        e
                    )
                }
                onResultado(true, null)
            } catch (e: Exception) {
                android.util.Log.e("UsuarioViewModel", "Error al guardar perfil", e)
                onResultado(false, e.message ?: "No se pudieron guardar los cambios del perfil.")
            }
        }
    }

    fun enviarCorreoRestablecer(correoInput: String, onResultado: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            authRepository.restablecerContrasena(correoInput)
                .onSuccess { onResultado(true, null) }
                .onFailure { onResultado(false, it.message) }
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