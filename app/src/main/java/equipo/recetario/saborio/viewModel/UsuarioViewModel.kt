package equipo.recetario.saborio.viewModel


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import equipo.recetario.saborio.R
import equipo.recetario.saborio.model.data.agregarUsuario
import equipo.recetario.saborio.model.data.autenticarUsuario
import equipo.recetario.saborio.model.data.correoTieneFormatoValido
import equipo.recetario.saborio.model.data.existeCorreo
import equipo.recetario.saborio.model.domain.Usuario
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.UUID

class UsuarioViewModel : ViewModel() {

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

    fun correoValido(valor: String = correo): Boolean {
        return correoTieneFormatoValido(valor)
    }

    fun correoDisponible(): Boolean {
        return !existeCorreo(correo.trim())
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

    fun autenticar(correo: String, password: String): Usuario? {
        return autenticarUsuario(correo, password)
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

    fun registrarUsuario(): Usuario? {

        if (!formularioValido()) {
            return null
        }

        val nuevoUsuario = Usuario(
            id = UUID.randomUUID().toString(),
            nombre = nombre.trim(),
            correo = correo.trim(),
            fechaNacimiento = fechaNacimiento,
            genero = genero,
            password = password,
            fotoPerfil = R.drawable.avatar_default
        )

        agregarUsuario(nuevoUsuario)

        return nuevoUsuario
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