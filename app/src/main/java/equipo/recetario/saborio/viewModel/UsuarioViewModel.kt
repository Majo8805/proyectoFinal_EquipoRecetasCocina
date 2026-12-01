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
import equipo.recetario.saborio.model.data.database.entities.RecetaGuardadaEntity
import equipo.recetario.saborio.model.data.database.mappers.toDomain
import equipo.recetario.saborio.model.data.database.mappers.toEntity
import equipo.recetario.saborio.model.domain.Usuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UsuarioViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SaborioApplication
    private val usuarioDao = app.database.usuarioDao()
    private val guardadosDao = app.database.guardadosDao()

    var usuarioActivo by mutableStateOf<Usuario?>(null)
        private set

    private val _idsGuardados = MutableStateFlow<List<Int>>(emptyList())
    val idsGuardados: StateFlow<List<Int>> = _idsGuardados.asStateFlow()

    private var jobObservarGuardados: Job? = null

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

    fun actualizarCorreo(valor: String) {
        correo = valor
    }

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

    fun correoValido(): Boolean {
        return correo.contains("@") && correo.endsWith(".com")
    }

    fun passwordsCoinciden(): Boolean {
        return password == confirmarPassword
    }

    fun formularioValido(): Boolean {
        return nombre.isNotBlank()
                && correoValido()
                && fechaNacimiento.isNotBlank()
                && genero.isNotBlank()
                && password.isNotEmpty()
                && passwordsCoinciden()
    }

    fun login(correoInput: String, passwordInput: String, onResultado: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val entity = usuarioDao.login(correoInput, passwordInput)
                if (entity != null) {
                    val domainUser = entity.toDomain(getApplication())
                    usuarioActivo = domainUser
                    observarRecetasGuardadas(entity.id)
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
                    nombre = nombre,
                    correo = correo,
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
}