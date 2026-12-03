package equipo.recetario.saborio.view.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import equipo.recetario.saborio.R
import equipo.recetario.saborio.ui.theme.*

@Composable
fun ConfiguracionPrivacidad(
    compartirReceta: Boolean,
    onCompartirChange: (Boolean) -> Unit,
    recetaSecreta: Boolean,
    onSecretaChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "CONFIGURACIÓN DE PRIVACIDAD",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                letterSpacing = 1.sp
            )
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (compartirReceta) 1.5.dp else 0.dp,
                    color = if (compartirReceta) Orange else Color.Transparent,
                    shape = RoundedCornerShape(20.dp)
                )
                .clickable {
                    onCompartirChange(true)
                },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.recipeSection)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.public_24px),
                            contentDescription = "Pública",
                            modifier = Modifier.size(20.dp),
                            colorFilter = ColorFilter.tint(Orange)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Compartir receta (Pública)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "La receta será visible para otros usuarios en la sección \"Explorar recetas\". Si no se activa, solo tú podrás verla.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(
                            color = if (compartirReceta) Orange else MaterialTheme.colorScheme.recipeSubsection,
                            shape = CircleShape
                        )
                        .border(
                            width = if (compartirReceta) 0.dp else 1.5.dp,
                            color = if (compartirReceta) Color.Transparent else Color(0xFFC4C4C4),
                            shape = CircleShape
                        )
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (recetaSecreta) 1.5.dp else 0.dp,
                    color = if (recetaSecreta) Orange else Color.Transparent,
                    shape = RoundedCornerShape(20.dp)
                )
                .clickable {
                    onSecretaChange(true)
                },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.recipeSection)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.lock_24px),
                            contentDescription = "Secreta",
                            modifier = Modifier.size(20.dp),
                            colorFilter = ColorFilter.tint(Orange)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Receta secreta (Privada)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Solo tú podrás acceder desde tu perfil a esta receta, autenticando con tu huella dactilar.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(
                            color = if (recetaSecreta) Orange else MaterialTheme.colorScheme.recipeSubsection,
                            shape = CircleShape
                        )
                        .border(
                            width = if (recetaSecreta) 0.dp else 1.5.dp,
                            color = if (recetaSecreta) Color.Transparent else Color(0xFFC4C4C4),
                            shape = CircleShape
                        )
                )
            }
        }
    }
}
