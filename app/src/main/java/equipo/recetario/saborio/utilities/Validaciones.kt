package equipo.recetario.saborio.utilities

private val patronCorreo = Regex(
    "^[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*@(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,63}$"
)

fun correoTieneFormatoValido(correo: String): Boolean {
    return patronCorreo.matches(correo.trim())
}