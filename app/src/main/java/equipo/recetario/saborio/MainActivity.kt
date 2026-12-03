package equipo.recetario.saborio

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import equipo.recetario.saborio.model.data.usuarioMuestra
import equipo.recetario.saborio.navigation.AppNavHost
import equipo.recetario.saborio.ui.theme.SaborioTheme
import equipo.recetario.saborio.viewModel.UsuarioViewModel

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val usuarioViewModel: UsuarioViewModel = viewModel()
            val modoOscuroGuardado by usuarioViewModel.modoOscuro.collectAsState(initial = null)
            val temaDelSistema = isSystemInDarkTheme()
            val modoOscuro = modoOscuroGuardado ?: temaDelSistema

            SaborioTheme(darkTheme = modoOscuro) {
                AppNavHost(
                    usuario = usuarioMuestra,
                    modoOscuro = modoOscuro,
                    onModoOscuroChange = { activo ->
                        usuarioViewModel.cambiarModoOscuro(activo)
                    }
                )
            }
        }
    }
}