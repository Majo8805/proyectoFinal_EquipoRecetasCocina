package equipo.recetario.saborio.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import equipo.recetario.saborio.view.screens.EditarPerfilScreen
import equipo.recetario.saborio.view.screens.PantallaAgregarEditarReceta
import equipo.recetario.saborio.view.screens.PerfilScreen
import equipo.recetario.saborio.view.screens.PrincipalScreen
import equipo.recetario.saborio.view.screens.RecetasSecretasScreen
import equipo.recetario.saborio.view.screens.detalleRecetaScreen
import equipo.recetario.saborio.view.screens.LoginScreen
import equipo.recetario.saborio.viewModel.RecetasViewModel
import androidx.compose.foundation.background
import equipo.recetario.saborio.viewModel.UsuarioViewModel

@Composable
fun AppNavHost(
    modoOscuro: Boolean = false, onModoOscuroChange: (Boolean) -> Unit = {}
) {
    val usuarioViewModel: UsuarioViewModel = viewModel()

    if (!usuarioViewModel.sesionCargada) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }

    val navController = rememberNavController()
    var usuarioSesion by remember { mutableStateOf(usuarioViewModel.usuarioActivo) }

    val destinoInicial = remember<Any> {
        if (usuarioViewModel.usuarioActivo != null) VerMisRecetas else VerLogin
    }

    NavHost(navController = navController, startDestination = destinoInicial) {
        composable<VerLogin> {
            LoginScreen(
                onLoginClick = { usuarioAutenticado ->
                    usuarioSesion = usuarioAutenticado
                    navController.navigate(VerMisRecetas) {
                        popUpTo<VerLogin> { inclusive = true }
                    }
                }
            )
        }
        composable<VerMisRecetas> {
            val usuarioActual = usuarioSesion ?: return@composable
            PrincipalScreen(usuarioActual, "Inicio", onNavigateToInicio = { }, onNavigateToExplorar = {
                navController.navigate(VerExplorar)
            }, onNavigateToGuardadas = {
                navController.navigate(VerGuardadas)
            }, onNavigateToPerfil = {
                navController.navigate(VerPerfil)
            }, onNavigateToAgregarReceta = {
                navController.navigate(VerAgregarEditarReceta())
            }, onRecetaClick = { receta ->
                navController.navigate(
                    VerDetalleReceta(receta.id, true)
                )
            })
        }
        composable<VerExplorar> {
            val usuarioActual = usuarioSesion ?: return@composable
            PrincipalScreen(
                usuarioActual,
                "Explorar",
                onNavigateToInicio = { navController.navigate(VerMisRecetas) },
                onNavigateToExplorar = { },
                onNavigateToGuardadas = { navController.navigate(VerGuardadas) },
                onNavigateToPerfil = { navController.navigate(VerPerfil) },
                onNavigateToAgregarReceta = { navController.navigate(VerAgregarEditarReceta()) },
                onRecetaClick = { receta ->
                    navController.navigate(
                        VerDetalleReceta(receta.id, false)
                    )
                })
        }
        composable<VerGuardadas> {
            val usuarioActual = usuarioSesion ?: return@composable
            PrincipalScreen(
                usuarioActual,
                "Guardadas",
                onNavigateToInicio = { navController.navigate(VerMisRecetas) },
                onNavigateToExplorar = { navController.navigate(VerExplorar) },
                onNavigateToGuardadas = { },
                onNavigateToPerfil = { navController.navigate(VerPerfil) },
                onNavigateToAgregarReceta = { navController.navigate(VerAgregarEditarReceta()) },
                onRecetaClick = { receta ->
                    navController.navigate(
                        VerDetalleReceta(receta.id, false)
                    )
                }
            )
        }
        composable<VerDetalleReceta> { backStackEntry ->
            val usuarioActual = usuarioSesion ?: return@composable
            val ruta = backStackEntry.toRoute<VerDetalleReceta>()
            val recetasViewModel: RecetasViewModel = viewModel()
            val idUsuario = usuarioActual.id.toIntOrNull() ?: 0
            val receta by remember(ruta.recetaId, idUsuario) {
                recetasViewModel.observarReceta(ruta.recetaId, idUsuario)
            }.collectAsState(initial = null)

            val recetaCargada = receta
            if (recetaCargada == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No se encontró la receta",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            } else {
                detalleRecetaScreen(
                    usuario = usuarioActual,
                    receta = recetaCargada,
                    esPropia = recetaCargada.idAutor == idUsuario,
                    viewModel = recetasViewModel,
                    onEditarClick = { recetaId ->
                        navController.navigate(VerAgregarEditarReceta(recetaId = recetaId, esEdicion = true))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
        composable<VerPerfil> {
            val usuarioActual = usuarioSesion ?: return@composable
            PerfilScreen(
                usuarioActual,
                onNavigateToInicio = { navController.navigate(VerMisRecetas) },
                onNavigateToExplorar = { navController.navigate(VerExplorar) },
                onNavigateToGuardadas = { navController.navigate(VerGuardadas) },
                onNavigateToPerfil = { },
                onNavigateToAgregarReceta = { navController.navigate(VerAgregarEditarReceta()) },
                onEditarClick = { navController.navigate(VerEditarPerfil) },
                onDesbloquearClick = { navController.navigate(VerRecetasSecretas) },
                onCerrarSesionClick = {
                    usuarioViewModel.logout()
                    navController.navigate(VerLogin) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                modoOscuro = modoOscuro,
                onModoOscuroChange = onModoOscuroChange
            )
        }
        composable<VerAgregarEditarReceta> { backStackEntry ->
            val usuarioActual = usuarioSesion ?: return@composable
            val ruta = backStackEntry.toRoute<VerAgregarEditarReceta>()
            PantallaAgregarEditarReceta(
                usuario = usuarioActual,
                recetaId = ruta.recetaId,
                esEdicion = ruta.esEdicion,
                onVolverClick = { navController.popBackStack() },
                onGuardarExitoso = { navController.popBackStack() },
                onNavigateToPerfil = { navController.navigate(VerPerfil) }
            )
        }
        composable<VerEditarPerfil> {
            val usuarioActual = usuarioSesion ?: return@composable
            EditarPerfilScreen(
                usuarioActual,
                onGuardarClick = { actualizado ->
                    usuarioViewModel.actualizarUsuario(actualizado) { exito ->
                        if (exito) {
                            usuarioSesion = actualizado
                            navController.popBackStack()
                        }
                    }
                },
                onCancelarClick = { navController.popBackStack() }
            )
        }
        composable<VerRecetasSecretas> {
            val usuarioActual = usuarioSesion ?: return@composable
            val recetasViewModel: RecetasViewModel = viewModel()
            val idUsuario = usuarioActual.id.toIntOrNull() ?: 0
            val secretas by remember(idUsuario) {
                recetasViewModel.observarRecetasSecretas(idUsuario)
            }.collectAsState(initial = emptyList())

            RecetasSecretasScreen(
                recetas = secretas,
                onRecetaClick = { receta ->
                    navController.navigate(VerDetalleReceta(receta.id, false))
                },
                onVolverClick = { navController.popBackStack() })
        }
    }
}
