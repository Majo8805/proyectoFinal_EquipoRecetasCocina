package equipo.recetario.saborio.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import equipo.recetario.saborio.R
import equipo.recetario.saborio.ui.theme.Orange

@Composable
fun SelectorGenero(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .background(
                color =
                    if (seleccionado)
                        Orange
                    else
                        MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable {
                onClick()
            }
            .padding(
                horizontal = 18.dp,
                vertical = 10.dp
            )
    ) {

        Row {
            val icono = when (texto) {
                "Femenino" -> R.drawable.ic_mujer
                "Masculino" -> R.drawable.ic_hombre
                "Otros" -> R.drawable.ic_otros
                "Prefiero no decirlo" -> R.drawable.ic_nodecir
                else -> R.drawable.ic_persona
            }
            Icon(
                painter = painterResource(icono),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (seleccionado) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = texto,
                color = if (seleccionado) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}