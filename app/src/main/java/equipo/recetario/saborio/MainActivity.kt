package equipo.recetario.saborio

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
            val sesionCargada = usuarioViewModel.sesionCargada
            val usuarioActual = usuarioViewModel.usuarioActivo ?: usuarioMuestra

            SaborioTheme(darkTheme = modoOscuro) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!sesionCargada) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        AppNavHost(
                            usuario = usuarioActual,
                            sesionActiva = usuarioViewModel.usuarioActivo != null,
                            usuarioViewModel = usuarioViewModel,
                            modoOscuro = modoOscuro,
                            onModoOscuroChange = { activo ->
                                usuarioViewModel.cambiarModoOscuro(activo)
                            }
                        )
                    }
                }
                AppNavHost(
                    modoOscuro = modoOscuro,
                    onModoOscuroChange = { activo ->
                        usuarioViewModel.cambiarModoOscuro(activo)
                    }
                )
            }
        }
    }
}