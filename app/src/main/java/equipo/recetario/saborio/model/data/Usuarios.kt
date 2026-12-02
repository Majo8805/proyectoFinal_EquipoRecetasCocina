package equipo.recetario.saborio.model.data

import equipo.recetario.saborio.R
import equipo.recetario.saborio.model.domain.Usuario

val listaUsuarios = mutableListOf<Usuario>()

val usuarioMuestra = Usuario(id = "1",
    nombre = "Tryndamere Gonzales",
    correo = "tryndamere@gmail.com",
    fechaNacimiento = "20/11/2000",
    genero = "Hombre",
    "123321",
    fotoPerfil = R.drawable.trynda)

private val patronCorreo = Regex(
    "^[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*@(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,63}$"
)

fun correoTieneFormatoValido(correo: String): Boolean {
    return patronCorreo.matches(correo.trim())
}

fun agregarUsuario(usuario: Usuario) {
    listaUsuarios.add(usuario)
}

fun existeCorreo(correo: String): Boolean {
    return usuarioMuestra.correo.equals(correo.trim(), ignoreCase = true) ||
        listaUsuarios.any {
            it.correo.equals(correo.trim(), ignoreCase = true)
        }
}

fun autenticarUsuario(correo: String, password: String): Usuario? {
    if (!correoTieneFormatoValido(correo) || password.isBlank()) return null

    return (listOf(usuarioMuestra) + listaUsuarios).firstOrNull {
        it.correo.equals(correo.trim(), ignoreCase = true) && it.password == password
    }
}
