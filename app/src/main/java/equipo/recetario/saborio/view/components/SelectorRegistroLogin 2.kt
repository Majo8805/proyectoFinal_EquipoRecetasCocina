package equipo.recetario.saborio.view.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import equipo.recetario.saborio.ui.theme.Orange

@Composable
fun selectorAutenticacion(
    esRegistro: Boolean,
    onToggle: () -> Unit
) {
    Button(
        onClick = onToggle,
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Orange)
    ) {
        Text(if (esRegistro) "Iniciar Sesión" else "Registro")
    }
}

@Preview
@Composable
fun previewSelector(){
    selectorAutenticacion(true, {})
}
