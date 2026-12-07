package equipo.recetario.saborio.view.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import equipo.recetario.saborio.R
import equipo.recetario.saborio.model.domain.Usuario
import equipo.recetario.saborio.ui.theme.Orange
import equipo.recetario.saborio.ui.theme.Epilogue
import equipo.recetario.saborio.ui.theme.PlusJakartaSans
import equipo.recetario.saborio.ui.theme.Peach
import equipo.recetario.saborio.view.components.selectorAutenticacion
import equipo.recetario.saborio.utilities.contextViewModel
import equipo.recetario.saborio.viewModel.UsuarioViewModel
import java.util.concurrent.Executor
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton

@Composable
fun LoginScreen(
    usuarioViewModel: UsuarioViewModel = contextViewModel { UsuarioViewModel(it) },
    onLoginClick: (Usuario) -> Unit
) {
    var esRegistro by remember { mutableStateOf(false) }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var authStatus by remember { mutableStateOf("") }
    var isBiometricAvailable by remember { mutableStateOf(true) }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val biometricManager = BiometricManager.from(context)
        when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                authStatus = ""
                isBiometricAvailable = true
            }
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                authStatus = "El dispositivo no cuenta con sensor biométrico"
                isBiometricAvailable = false
            }
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                authStatus = "La biometría no se encuentra disponible"
                isBiometricAvailable = false
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                authStatus = "No hay datos biométricos registrados en el dispositivo"
                isBiometricAvailable = false
            }
            else -> {
                isBiometricAvailable = false
            }
        }
    }

    val activity = context as? FragmentActivity
    val executor: Executor = ContextCompat.getMainExecutor(context)

    val biometricPrompt = remember(activity) {
        activity?.let {
            BiometricPrompt(
                it, executor, object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        authStatus = errString.toString()
                    }

                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        usuarioViewModel.loginConBiometria { exito, error ->
                            if (exito) {
                                authStatus = "Autenticación biométrica exitosa"
                                usuarioViewModel.usuarioActivo?.let(onLoginClick)
                            } else {
                                authStatus = error ?: "Inicia sesión con correo y contraseña primero"
                            }
                        }
                    }

                    override fun onAuthenticationFailed() {
                        authStatus = "Autenticación fallida"
                    }
                }
            )
        }
    }

    val promptInfo = remember {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("Autenticación biométrica")
            .setSubtitle("Usa tu huella para iniciar sesión en Saborío")
            .setDescription("Coloca tu dedo en el sensor biométrico")
            .setNegativeButtonText("Cancelar")
            .build()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.logo_icon),
                contentDescription = "Logo de Saborío",
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Orange)
                    .padding(9.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Saborío",
                color = Orange,
                fontSize = 27.sp,
                fontFamily = Epilogue,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(28.dp))
        Text(
            text = if (esRegistro) "Crear Cuenta" else "Bienvenido a Saborío",
            fontSize = if (esRegistro) 30.sp else 21.sp,
            fontFamily = Epilogue,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (esRegistro) "¡Crea tu cuenta hoy mismo!"
            else "Tu recetario personal y social de cocina",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp,
            fontFamily = PlusJakartaSans,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(30.dp))
        selectorAutenticacion(
            esRegistro = esRegistro,
            onNavigateLogin = { esRegistro = false },
            onNavigateRegistro = { esRegistro = true }
        )

        Spacer(Modifier.height(24.dp))
        if (esRegistro) {
            tarjetaRegistro(
                viewModel = usuarioViewModel,
                onRegistroExitoso = onLoginClick
            )
        } else {
            tarjetaLogin(
                correo = correo,
                onCorreoChange = { correo = it },
                password = password,
                onPasswordChange = { password = it },
                passwordVisible = passwordVisible,
                onPasswordVisibilityChange = { passwordVisible = !passwordVisible },
                viewModel = usuarioViewModel,
                onLoginClick = onLoginClick
            )
        }
        if (!esRegistro) {
            Spacer(Modifier.height(22.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = isBiometricAvailable) {
                            biometricPrompt?.authenticate(promptInfo)
                        }
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Ingresar con huella digital",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        fontFamily = PlusJakartaSans
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(84.dp)
                            .shadow(2.dp, CircleShape)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, Peach, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Fingerprint,
                            contentDescription = "Iniciar sesión con huella",
                            tint = if (isBiometricAvailable) Orange else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    if (authStatus.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = authStatus,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontFamily = PlusJakartaSans,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun tarjetaLogin(
    correo: String,
    onCorreoChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onPasswordVisibilityChange: () -> Unit,
    viewModel: UsuarioViewModel,
    onLoginClick: (Usuario) -> Unit
) {
    var errorLogin by remember { mutableStateOf<String?>(null) }

    var mostrarRecuperar by remember { mutableStateOf(false) }
    var correoRecuperar by remember { mutableStateOf("") }
    var mensajeRecuperar by remember { mutableStateOf<String?>(null) }

    if (mostrarRecuperar) {
        AlertDialog(
            onDismissRequest = { mostrarRecuperar = false },
            title = { Text("Recuperar contraseña") },
            text = {
                Column {
                    Text("Escribe tu correo y te enviaremos un enlace para crear una nueva contraseña.")
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = correoRecuperar,
                        onValueChange = {
                            correoRecuperar = it
                            mensajeRecuperar = null
                        },
                        singleLine = true,
                        label = { Text("Correo electrónico") }
                    )
                    mensajeRecuperar?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = viewModel.correoValido(correoRecuperar),
                    onClick = {
                        viewModel.enviarCorreoRestablecer(correoRecuperar) { exito, error ->
                            mensajeRecuperar = if (exito) {
                                "Si el correo está registrado, te enviamos un enlace para restablecer tu contraseña."
                            } else error
                        }
                    }
                ) { Text("Enviar enlace") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarRecuperar = false }) { Text("Cerrar") }
            }
        )
    }

    val correoValido = viewModel.correoValido(correo)
    val puedeIniciarSesion = correoValido && password.isNotBlank()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = "Correo Electrónico",
                fontFamily = PlusJakartaSans,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            CampoLogin(
                value = correo,
                onValueChange = {
                    onCorreoChange(it)
                    errorLogin = null
                },
                placeholder = "chef@correo.com",
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_mail),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            )
            if (correo.isNotBlank() && !correoValido) {
                Text(
                    text = "Ingresa un correo válido",
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Contraseña",
                    fontFamily = PlusJakartaSans,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "¿Olvidaste tu contraseña?",
                    modifier = Modifier.clickable {
                        correoRecuperar = correo
                        mensajeRecuperar = null
                        mostrarRecuperar = true
                    },
                    color = Orange,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            CampoLogin(
                value = password,
                onValueChange = {
                    onPasswordChange(it)
                    errorLogin = null
                },
                placeholder = "************",
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_lock),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = onPasswordVisibilityChange,
                        modifier = Modifier.semantics {
                            contentDescription = if (passwordVisible) "Ocultar contraseña"
                            else "Mostrar contraseña"
                        }
                    ) {
                        Icon(
                            painter = painterResource(
                                if (passwordVisible) R.drawable.ic_nodecir else R.drawable.ic_eye
                            ),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                passwordVisible = passwordVisible
            )
            errorLogin?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    errorLogin = null
                    viewModel.login(correo.trim(), password) { exito, error ->
                        if (exito) {
                            viewModel.usuarioActivo?.let(onLoginClick)
                        } else {
                            errorLogin = error ?: "No se pudo iniciar sesión."
                        }
                    }
                },
                enabled = puedeIniciarSesion,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Orange,
                    disabledContainerColor = Color(0xFFEAE6E0),
                    disabledContentColor = Color(0xFF9C938B)
                )
            ) {
                Text(
                    "Iniciar Sesión",
                    fontSize = 14.sp,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right),
                    contentDescription = null,
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun CampoLogin(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: @Composable () -> Unit,
    trailingIcon: (@Composable () -> Unit)? = null,
    passwordVisible: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp
            )
        },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent
        )
    )
}


@Composable
@Preview
fun LoginScreenPreview() {
    LoginScreen { }
}
