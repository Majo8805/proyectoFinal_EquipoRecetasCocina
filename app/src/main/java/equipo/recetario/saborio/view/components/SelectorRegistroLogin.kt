package equipo.recetario.saborio.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import equipo.recetario.saborio.R
import equipo.recetario.saborio.ui.theme.Orange

@Composable
fun selectorAutenticacion(
    esRegistro: Boolean,
    onNavigateLogin: () -> Unit,
    onNavigateRegistro: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(50.dp))
            .padding(6.dp)
            .selectableGroup()
    ) {
        ButtonSelector(
            modifier = Modifier.weight(1f),
            texto = "Iniciar Sesión",
            icono = R.drawable.ic_iniciar_sesion,
            seleccionado = !esRegistro,
            onClick = onNavigateLogin
        )
        ButtonSelector(
            modifier = Modifier.weight(1f),
            texto = "Registro",
            icono = R.drawable.ic_registro,
            seleccionado = esRegistro,
            onClick = onNavigateRegistro
        )
    }
}

@Composable
private fun ButtonSelector(
    modifier: Modifier = Modifier,
    texto: String,
    icono: Int,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(
                if (seleccionado) MaterialTheme.colorScheme.surface else Color.Transparent,
                RoundedCornerShape(50.dp)
            )
            .selectable(
                selected = seleccionado,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(icono),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (seleccionado) Orange else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = texto,
                color = if (seleccionado) Orange else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Preview
@Composable
fun previewSelector() {
    selectorAutenticacion(true, {}, {})
}
