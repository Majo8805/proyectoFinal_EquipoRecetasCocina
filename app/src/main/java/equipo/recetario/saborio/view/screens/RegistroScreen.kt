package equipo.recetario.saborio.view.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import equipo.recetario.saborio.R
import equipo.recetario.saborio.ui.theme.PlusJakartaSans
import equipo.recetario.saborio.ui.theme.Orange
import equipo.recetario.saborio.model.domain.Usuario
import equipo.recetario.saborio.ui.theme.PlusJakartaSans
import equipo.recetario.saborio.view.components.CampoRegistro
import equipo.recetario.saborio.view.components.SelectorGenero
import equipo.recetario.saborio.viewModel.UsuarioViewModel

@Composable
fun tarjetaRegistro(
    viewModel: UsuarioViewModel,
    onRegistroExitoso: (Usuario) -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(24.dp),

    ) {

        Column(
            modifier = Modifier.padding(24.dp)
        ) {

            campoNombre(viewModel)

            campoCorreo(viewModel)

            campoFechaNacimiento(viewModel)

            seccionGenero(viewModel)

            campoPassword(viewModel)

            campoConfirmPassword(viewModel)

            botonCrearCuenta(
                viewModel = viewModel,
                onRegistroExitoso = onRegistroExitoso
            )
        }
    }
}

@Composable
fun campoNombre(
    viewModel: UsuarioViewModel
) {

    Text(
        text = "Nombre de Usuario",
        fontWeight = FontWeight.SemiBold
    )

    Spacer(
        modifier = Modifier.height(8.dp)
    )

    CampoRegistro(
        value = viewModel.nombre,
        onValueChange = viewModel::actualizarNombre,
        placeholder = "Sofía Valenzuela",
        leadingIcon = {
        Icon(
            painter = painterResource(R.drawable.ic_persona),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        }
    )

    Spacer(
        modifier = Modifier.height(20.dp)
    )
}

@Composable
fun campoCorreo(
    viewModel: UsuarioViewModel
) {

    Text(
        text = "Correo electrónico",
        fontWeight = FontWeight.SemiBold
    )

    Spacer(
        modifier = Modifier.height(8.dp)
    )

    CampoRegistro(
        value = viewModel.correo,
        onValueChange = viewModel::actualizarCorreo,
        placeholder = "chef@correo.com",
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_mail),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    )

    if (viewModel.correo.isNotBlank()) {

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        if (viewModel.correoValido() && viewModel.correoDisponible()) {

            Text(
                text = "✓ Correo válido",
                color = Color(0xFF2E7D32),
                fontSize = 12.sp
            )

        } else {

            Text(
                text = if (!viewModel.correoValido()) "Ingresa un correo válido"
                else "Este correo ya está registrado",
                color = Color.Red,
                fontSize = 12.sp
            )
        }
    }

    Spacer(
        modifier = Modifier.height(20.dp)
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun campoFechaNacimiento(
    viewModel: UsuarioViewModel
) {
    var mostrarCalendario by remember { mutableStateOf(false) }
    val estadoCalendario = rememberDatePickerState()

    Text(
        text = "Fecha de nacimiento",
        fontWeight = FontWeight.SemiBold
    )

    Spacer(
        modifier = Modifier.height(8.dp)
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = viewModel.fechaNacimiento,
            onValueChange = {},
            readOnly = true,
            placeholder = {
                Text(
                    text = "DD / MM / AAAA",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_calendario),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            ),
            shape = RoundedCornerShape(24.dp)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { mostrarCalendario = true }
                .semantics {
                    role = Role.Button
                    contentDescription = "Seleccionar fecha de nacimiento"
                }
        )
    }

    if (mostrarCalendario) {
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        estadoCalendario.selectedDateMillis?.let { millis ->
                            val fechaSeleccionada = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault()))
                            viewModel.actualizarFecha(fechaSeleccionada)
                        }
                        mostrarCalendario = false
                    },
                    enabled = estadoCalendario.selectedDateMillis != null
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = estadoCalendario)
        }
    }

    if (viewModel.fechaNacimiento.isNotBlank() && !viewModel.fechaNacimientoValida()) {
        Text(
            text = "Ingresa una fecha válida anterior a hoy",
            color = Color.Red,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
    }

    Spacer(
        modifier = Modifier.height(20.dp)
    )
}

@Composable
fun seccionGenero(
    viewModel: UsuarioViewModel
) {

    Text(
        text = "Género",
        fontWeight = FontWeight.SemiBold
    )

    Spacer(
        modifier = Modifier.height(12.dp)
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        SelectorGenero(
            texto = "Femenino",
            seleccionado = viewModel.genero == "Femenino",
            onClick = {
                viewModel.actualizarGenero("Femenino")
            }
        )

        SelectorGenero(
            texto = "Masculino",
            seleccionado = viewModel.genero == "Masculino",
            onClick = {
                viewModel.actualizarGenero("Masculino")
            }
        )
    }

    Spacer(
        modifier = Modifier.height(12.dp)
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        SelectorGenero(
            texto = "Otros",
            seleccionado = viewModel.genero == "Otros",
            onClick = {
                viewModel.actualizarGenero("Otros")
            }
        )

        SelectorGenero(
            texto = "Prefiero no decirlo",
            seleccionado = viewModel.genero == "Prefiero no decirlo",
            onClick = {
                viewModel.actualizarGenero("Prefiero no decirlo")
            }
        )
    }

    Spacer(
        modifier = Modifier.height(20.dp)
    )
}

@Composable
fun CampoPassword(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    confirmacion: Boolean = false,
    coincide: Boolean = false
) {
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        placeholder = {
            Text(
                text = placeholder,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp
            )
        },
        leadingIcon = {
            Icon(
                painter = painterResource(
                    if (confirmacion) R.drawable.ic_reintentarcontra else R.drawable.ic_lock
                ),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = {
            if (confirmacion) {
                if (coincide) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check_circle_green),
                        contentDescription = "Las contraseñas coinciden",
                        tint = Color(0xFF167C2D)
                    )
                }
            } else {
                IconButton(
                    onClick = { visible = !visible },
                    modifier = Modifier.semantics {
                        contentDescription = if (visible) "Ocultar contraseña"
                        else "Mostrar contraseña"
                    }
                ) {
                    Icon(
                        painter = painterResource(
                            if (visible) R.drawable.ic_nodecir else R.drawable.ic_eye
                        ),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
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
fun campoPassword(
    viewModel: UsuarioViewModel
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "Contraseña", fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (viewModel.password.length >= 8) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_circle_green),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = Color(0xFF167C2D)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = "Mínimo 8 caracteres",
                color = if (viewModel.password.length >= 8) Color(0xFF167C2D)
                else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    Spacer(
        modifier = Modifier.height(8.dp)
    )

    CampoPassword(
        value = viewModel.password,
        onValueChange = viewModel::actualizarPassword,
        placeholder = "Mínimo 8 caracteres"
    )

    if (viewModel.password.isNotEmpty() && viewModel.password.length < 8) {
        Text(
            text = "La contraseña debe tener al menos 8 caracteres",
            color = Color.Red,
            fontSize = 12.sp
        )
    }

    Spacer(
        modifier = Modifier.height(20.dp)
    )
}

@Composable
fun campoConfirmPassword(
    viewModel: UsuarioViewModel
) {

    Text(
        text = "Confirmar contraseña",
        fontWeight = FontWeight.SemiBold
    )

    Spacer(
        modifier = Modifier.height(8.dp)
    )

    CampoPassword(
        value = viewModel.confirmarPassword,
        onValueChange = viewModel::actualizarConfirmPassword,
        placeholder = "Confirma tu contraseña",
        confirmacion = true,
        coincide = viewModel.confirmarPassword.isNotBlank() && viewModel.passwordsCoinciden()
    )

    if (viewModel.confirmarPassword.isNotBlank()) {

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        if (!viewModel.passwordsCoinciden()) {

            Text(
                text = "Las contraseñas no coinciden",
                color = Color.Red,
                fontSize = 12.sp
            )
        }
    }

    Spacer(
        modifier = Modifier.height(20.dp)
    )
}

@Composable
fun botonCrearCuenta(
    viewModel: UsuarioViewModel,
    onRegistroExitoso: (Usuario) -> Unit
) {
    var errorRegistro by remember { mutableStateOf<String?>(null) }

    Button(
        onClick = {
            viewModel.registrarUsuario { exito, error ->
                if (exito) {
                    viewModel.usuarioActivo?.let(onRegistroExitoso)
                } else {
                    errorRegistro = error ?: "No se pudo crear la cuenta"
                }
            }
        },
        enabled = viewModel.formularioValido(),
        colors = ButtonDefaults.buttonColors(
            containerColor = Orange
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(28.dp)
    ) {

        Text(
            text = "Crear Cuenta",
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
    }
    errorRegistro?.let { mensaje ->
        Text(
            text = mensaje,
            color = MaterialTheme.colorScheme.error,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
