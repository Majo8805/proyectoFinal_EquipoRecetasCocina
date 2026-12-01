package equipo.recetario.saborio.view.screens

import android.app.DatePickerDialog
import android.icu.util.Calendar
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import equipo.recetario.saborio.ui.theme.Orange
import equipo.recetario.saborio.view.components.CampoRegistro
import equipo.recetario.saborio.view.components.SelectorGenero
import equipo.recetario.saborio.viewModel.UsuarioViewModel

@Composable
fun tarjetaRegistro(
    viewModel: UsuarioViewModel,
    onRegistroExitoso: () -> Unit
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
        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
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
        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) }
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
fun campoFechaNacimiento(
    viewModel: UsuarioViewModel
) {

    val context = LocalContext.current

    val calendar = remember {
        Calendar.getInstance()
    }

    val datePickerDialog = remember(context) {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->

                val fechaSeleccionada =
                    "%02d/%02d/%04d".format(
                        dayOfMonth,
                        month + 1,
                        year
                    )

                viewModel.actualizarFecha(fechaSeleccionada)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    Text(
        text = "Fecha de nacimiento",
        fontWeight = FontWeight.SemiBold
    )

    Spacer(
        modifier = Modifier.height(8.dp)
    )

    OutlinedTextField(
        value = viewModel.fechaNacimiento,
        onValueChange = {},
        readOnly = true,
        placeholder = {
            Text("DD / MM / AAAA")
        },
        leadingIcon = { Text("▦", color = MaterialTheme.colorScheme.onSurfaceVariant) },
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                datePickerDialog.show()
            },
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
            Text(placeholder)
        },
        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
        trailingIcon = {
            if (confirmacion) {
                if (coincide) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Las contraseñas coinciden", tint = Color(0xFF2E7D32))
                }
            } else {
                IconButton(
                    onClick = { visible = !visible },
                    modifier = Modifier.semantics {
                        contentDescription = if (visible) "Ocultar contraseña"
                        else "Mostrar contraseña"
                    }
                ) {
                    Text(
                        text = if (visible) "◉̸" else "◉",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
        Text(
            text = if (viewModel.password.length >= 8) "✓ Mínimo 8 caracteres" else "Mínimo 8 caracteres",
            color = if (viewModel.password.length >= 8) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )
    }

    Spacer(
        modifier = Modifier.height(8.dp)
    )

    CampoPassword(
        value = viewModel.password,
        onValueChange = viewModel::actualizarPassword,
        placeholder = "Mínimo 8 caracteres"
    )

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

        if (viewModel.passwordsCoinciden()) {

            Text(
                text = "✓ Las contraseñas coinciden",
                color = Color(0xFF2E7D32),
                fontSize = 12.sp
            )

        } else {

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
    onRegistroExitoso: () -> Unit
) {

    Button(
        onClick = {
            if (viewModel.registrarUsuario() != null) {
                onRegistroExitoso()
            }
        },
        enabled = viewModel.formularioValido(),
        colors = ButtonDefaults.buttonColors(
            containerColor = Orange
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
    ) {

        Text(
            text = "Crear Cuenta"
        )
    }
}
