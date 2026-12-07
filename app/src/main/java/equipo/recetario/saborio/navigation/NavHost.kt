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
import equipo.recetario.saborio.view.screens.PantallaAgregarEditarReceta
import equipo.recetario.saborio.view.screens.PerfilScreen
import equipo.recetario.saborio.view.screens.PrincipalScreen
import equipo.recetario.saborio.view.screens.RecetasSecretasRoute
import equipo.recetario.saborio.view.screens.LoginScreen
import equipo.recetario.saborio.viewModel.UsuarioViewModel

@Composable
fun AppNavHost(
    usuario: Usuario,
    sesionActiva: Boolean,
    usuarioViewModel: UsuarioViewModel,
    modoOscuro: Boolean = false,
    onModoOscuroChange: (Boolean) -> Unit = {}
) {
    val navController = rememberNavController()
    val destinoInicial = remember {
        if (sesionActiva) VerMisRecetas else VerLogin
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
            PrincipalScreen(
                usuario = usuario,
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
            PrincipalScreen(
                usuario = usuario,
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
            PrincipalScreen(
                usuario = usuario,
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
            val ruta = backStackEntry.toRoute<VerDetalleReceta>()
            DetalleRecetaRoute(
                usuario = usuario,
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
            PerfilScreen(
                usuario = usuario,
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
            val ruta = backStackEntry.toRoute<VerAgregarEditarReceta>()
            PantallaAgregarEditarReceta(
                usuario = usuario,
                recetaId = ruta.recetaId,
                esEdicion = ruta.esEdicion,
                onVolverClick = { navController.popBackStack() },
                onGuardarExitoso = { navController.popBackStack() },
                onNavigateToPerfil = { navController.navigate(VerPerfil) }
            )
        }
        composable<VerEditarPerfil> {
            EditarPerfilScreen(
                usuario = usuario,
                onGuardarClick = { navController.popBackStack() },
                onCancelarClick = { navController.popBackStack() },
                usuarioViewModel = usuarioViewModel
            )
        }
        composable<VerRecetasSecretas> {
            RecetasSecretasRoute(
                usuario = usuario,
                onRecetaClick = { receta ->
                    navController.navigate(VerDetalleReceta(receta.id))
                },
                onVolverClick = { navController.popBackStack() }
            )
        }
    }
}
