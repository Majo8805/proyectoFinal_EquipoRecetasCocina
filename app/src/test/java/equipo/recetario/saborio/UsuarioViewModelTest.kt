package equipo.recetario.saborio

import equipo.recetario.saborio.model.data.listaUsuarios
import equipo.recetario.saborio.model.data.usuarioMuestra
import equipo.recetario.saborio.viewModel.UsuarioViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UsuarioViewModelTest {

    @Before
    fun limpiarUsuarios() {
        listaUsuarios.clear()
    }

    @Test
    fun loginCompruebaCorreoYContrasena() {
        val viewModel = UsuarioViewModel()

        assertNull(viewModel.autenticar(usuarioMuestra.correo, "incorrecta"))
        assertEquals(
            usuarioMuestra,
            viewModel.autenticar("  TRYNDAMERE@GMAIL.COM ", usuarioMuestra.password)
        )
        assertNull(viewModel.autenticar("correo-invalido", usuarioMuestra.password))
        assertFalse(viewModel.correoValido("ana..perez@correo.mx"))
    }

    @Test
    fun registroRechazaCorreoDuplicadoConDistintaCapitalizacion() {
        val viewModel = UsuarioViewModel()
        viewModel.actualizarCorreo(" TRYNDAMERE@gmail.com ")

        assertFalse(viewModel.correoDisponible())
    }

    @Test
    fun registroValidoPermiteIniciarSesionConLaCuentaCreada() {
        val viewModel = UsuarioViewModel()
        viewModel.actualizarNombre("  Ana Pérez ")
        viewModel.actualizarCorreo(" Ana@correo.mx ")
        viewModel.actualizarFecha("01/01/2000")
        viewModel.actualizarGenero("Femenino")
        viewModel.actualizarPassword("secreto123")
        viewModel.actualizarConfirmPassword("secreto123")

        assertTrue(viewModel.formularioValido())
        val usuario = viewModel.registrarUsuario()

        assertEquals("Ana Pérez", usuario?.nombre)
        assertEquals("Ana@correo.mx", usuario?.correo)
        assertEquals(usuario, viewModel.autenticar("ana@correo.mx", "secreto123"))
    }

    @Test
    fun registroRechazaFechaInvalidaContrasenaCortaYConfirmacionDistinta() {
        val viewModel = UsuarioViewModel()
        viewModel.actualizarNombre("Ana")
        viewModel.actualizarCorreo("ana@correo.mx")
        viewModel.actualizarFecha("01/01/2999")
        viewModel.actualizarGenero("Femenino")
        viewModel.actualizarPassword("corta")
        viewModel.actualizarConfirmPassword("diferente")

        assertFalse(viewModel.formularioValido())
    }
}
