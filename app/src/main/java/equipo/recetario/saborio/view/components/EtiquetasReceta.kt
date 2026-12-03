package equipo.recetario.saborio.view.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import equipo.recetario.saborio.utilities.EtiquetasPredeterminadas

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EtiquetasReceta(
    etiquetasSeleccionadas: List<String>,
    onToggleEtiqueta: (String) -> Unit,
    onAddCustomEtiqueta: (String) -> Boolean
) {
    var nuevaEtiquetaText by remember { mutableStateOf("") }
    val etiquetasPredeterminadas = EtiquetasPredeterminadas.listaEtiquetas

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.recipeSection)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(TagIconBg, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.sell_24px),
                        contentDescription = "Etiquetas",
                        modifier = Modifier.size(22.dp),
                        colorFilter = ColorFilter.tint(Orange)
                    )
                }
                Column {
                    Text(
                        text = "Etiquetas de la receta",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 18.sp
                        )
                    )
                    Text(
                        text = "Ayuda a otros a descubrirla por ocasión o dieta",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }


            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                etiquetasPredeterminadas.forEach { tag ->
                    val isSelected = etiquetasSeleccionadas.contains(tag)
                    Surface(
                        modifier = Modifier.clickable { onToggleEtiqueta(tag) },
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) Orange else MaterialTheme.colorScheme.recipeSubsection
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tag,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (isSelected) {
                                Image(
                                    painter = painterResource(id = R.drawable.checkmark),
                                    contentDescription = "Seleccionado",
                                    modifier = Modifier.size(width = 10.dp, height = 8.dp)
                                )
                            }
                        }
                    }
                }

                etiquetasSeleccionadas
                    .filter { tag ->
                        etiquetasPredeterminadas.none {
                            it.equals(tag, ignoreCase = true)
                        }
                    }
                    .distinctBy { it.lowercase() }
                    .forEach { tag ->
                        Surface(
                            modifier = Modifier.clickable { onToggleEtiqueta(tag) },
                            shape = RoundedCornerShape(50),
                            color = Orange
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = tag,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Image(
                                    painter = painterResource(id = R.drawable.checkmark),
                                    contentDescription = "Seleccionado",
                                    modifier = Modifier.size(width = 10.dp, height = 8.dp)
                                )
                            }
                        }
                    }
            }


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = nuevaEtiquetaText,
                    onValueChange = { nuevaEtiquetaText = it },
                    placeholder = { Text("Añadir otra etiqueta...", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    textStyle = LocalTextStyle.current.copy(fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface),
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.recipeInput,
                        unfocusedContainerColor = MaterialTheme.colorScheme.recipeInput,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    singleLine = true
                )

                Button(
                    onClick = {
                        if (nuevaEtiquetaText.isNotBlank()) {
                            if (onAddCustomEtiqueta(nuevaEtiquetaText)) {
                                nuevaEtiquetaText = ""
                            }
                        }
                    },
                    modifier = Modifier.height(42.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Orange),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp)
                ) {
                    Text(
                        "Agregar",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
