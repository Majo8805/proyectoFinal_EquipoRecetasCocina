package equipo.recetario.saborio.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import equipo.recetario.saborio.model.domain.Usuario
import equipo.recetario.saborio.view.screens.DetalleRecetaRoute
import equipo.recetario.saborio.view.screens.EditarPerfilScreen
import equipo.recetario.saborio.view.screens.LoginScreen
import equipo.recetario.saborio.view.screens.PantallaAgregarEditarReceta
import equipo.recetario.saborio.view.screens.PerfilScreen
import equipo.recetario.saborio.view.screens.PrincipalScreen
import equipo.recetario.saborio.view.screens.RecetasSecretasRoute
import equipo.recetario.saborio.viewModel.UsuarioViewModel

@Composable
fun AppNavHost(
    usuario: Usuario?,
    usuarioViewModel: UsuarioViewModel,
    modoOscuro: Boolean = false,
    onModoOscuroChange: (Boolean) -> Unit = {},
    onLogout: () -> Unit,
    onActualizarUsuario: (Usuario, (Boolean, String?) -> Unit) -> Unit
) {
    val navController = rememberNavController()
    val destinoInicial = remember {
        if (usuario != null) {
            VerMisRecetas
        } else {
            VerLogin
        }
    }

    NavHost(navController = navController, startDestination = destinoInicial) {
        composable<VerLogin> {
            LoginScreen(
                usuarioViewModel = usuarioViewModel,
                onLoginClick = {
                    navController.navigate(VerMisRecetas) {
                        popUpTo<VerLogin> { inclusive = true }
                    }
                }
            )
        }
        composable<VerMisRecetas> {
            val usuarioActual = usuario ?: return@composable
            PrincipalScreen(
                usuario = usuarioActual,
                pestana = "Inicio",
                onNavigateToInicio = {},
                onNavigateToExplorar = { navController.navigate(VerExplorar) },
                onNavigateToGuardadas = { navController.navigate(VerGuardadas) },
                onNavigateToPerfil = { navController.navigate(VerPerfil) },
                onNavigateToAgregarReceta = {
                    navController.navigate(VerAgregarEditarReceta())
                },
                onRecetaClick = { receta ->
                    navController.navigate(VerDetalleReceta(receta.id))
                }
            )
        }
        composable<VerExplorar> {
            val usuarioActual = usuario ?: return@composable
            PrincipalScreen(
                usuario = usuarioActual,
                pestana = "Explorar",
                onNavigateToInicio = { navController.navigate(VerMisRecetas) },
                onNavigateToExplorar = {},
                onNavigateToGuardadas = { navController.navigate(VerGuardadas) },
                onNavigateToPerfil = { navController.navigate(VerPerfil) },
                onNavigateToAgregarReceta = {
                    navController.navigate(VerAgregarEditarReceta())
                },
                onRecetaClick = { receta ->
                    navController.navigate(VerDetalleReceta(receta.id))
                }
            )
        }
        composable<VerGuardadas> {
            val usuarioActual = usuario ?: return@composable
            PrincipalScreen(
                usuario = usuarioActual,
                pestana = "Guardadas",
                onNavigateToInicio = { navController.navigate(VerMisRecetas) },
                onNavigateToExplorar = { navController.navigate(VerExplorar) },
                onNavigateToGuardadas = {},
                onNavigateToPerfil = { navController.navigate(VerPerfil) },
                onNavigateToAgregarReceta = {
                    navController.navigate(VerAgregarEditarReceta())
                },
                onRecetaClick = { receta ->
                    navController.navigate(VerDetalleReceta(receta.id))
                }
            )
        }
        composable<VerDetalleReceta> { backStackEntry ->
            val usuarioActual = usuario ?: return@composable
            val ruta = backStackEntry.toRoute<VerDetalleReceta>()
            DetalleRecetaRoute(
                usuario = usuarioActual,
                recetaId = ruta.recetaId,
                onEditarClick = { recetaId ->
                    navController.navigate(
                        VerAgregarEditarReceta(recetaId = recetaId, esEdicion = true)
                    )
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable<VerPerfil> {
            val usuarioActual = usuario ?: return@composable
            PerfilScreen(
                usuario = usuarioActual,
                onNavigateToInicio = { navController.navigate(VerMisRecetas) },
                onNavigateToExplorar = { navController.navigate(VerExplorar) },
                onNavigateToGuardadas = { navController.navigate(VerGuardadas) },
                onNavigateToPerfil = {},
                onNavigateToAgregarReceta = {
                    navController.navigate(VerAgregarEditarReceta())
                },
                onEditarClick = { navController.navigate(VerEditarPerfil) },
                onDesbloquearClick = { navController.navigate(VerRecetasSecretas) },
                onCerrarSesionClick = {
                    onLogout()
                    navController.navigate(VerLogin) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                modoOscuro = modoOscuro,
                onModoOscuroChange = onModoOscuroChange,
                usuarioViewModel = usuarioViewModel
            )
        }
        composable<VerAgregarEditarReceta> { backStackEntry ->
            val usuarioActual = usuario ?: return@composable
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
            val usuarioActual = usuario ?: return@composable
            EditarPerfilScreen(
                usuario = usuarioActual,
                onGuardarClick = { actualizado, resultado ->
                    onActualizarUsuario(actualizado) { exito, error ->
                        if (exito) {
                            navController.popBackStack()
                        }
                        resultado(exito, error)
                    }
                },
                onCancelarClick = { navController.popBackStack() }
            )
        }
        composable<VerRecetasSecretas> {
            val usuarioActual = usuario ?: return@composable
            RecetasSecretasRoute(
                usuario = usuarioActual,
                onRecetaClick = { receta ->
                    navController.navigate(VerDetalleReceta(receta.id))
                },
                onVolverClick = { navController.popBackStack() }
            )
        }
    }
}
