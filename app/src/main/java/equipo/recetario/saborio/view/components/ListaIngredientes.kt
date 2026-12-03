package equipo.recetario.saborio.view.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import equipo.recetario.saborio.R
import equipo.recetario.saborio.ui.theme.*

data class IngredienteItem(val nombre: String, val cantidad: String, val unidad: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaIngredientes(
    ingredientes: List<IngredienteItem>,
    onAddIngrediente: (IngredienteItem) -> Unit,
    onDeleteIngrediente: (IngredienteItem) -> Unit
) {
    var ingredienteInput by remember { mutableStateOf("") }
    var cantidadInput by remember { mutableStateOf("") }
    var unidadSeleccionada by remember { mutableStateOf("") }
    var expandedComboBox by remember { mutableStateOf(false) }

    val opcionesUnidades = listOf("Unidades", "gr", "kg", "ml", "lt", "Cucharada", "Cucharadita", "Taza", "Pizca")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.recipeSection)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Orange, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.shopping_cart_24px),
                        contentDescription = "Ingredientes",
                        modifier = Modifier.size(22.dp),
                        colorFilter = ColorFilter.tint(Color.White)
                    )
                }
                Column {
                    Text(
                        text = "Ingredientes",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 17.sp,
                            fontFamily = PlusJakartaSans
                        )
                    )
                    Text(
                        text = "Agrega proporciones exactas",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontFamily = PlusJakartaSans
                        )
                    )
                }
            }


            ingredientes.forEach { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.recipeSubsection)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("⋮⋮", color = Peach, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = PlusJakartaSans)
                            Column {
                                Text(
                                    text = item.nombre,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 15.sp,
                                    fontFamily = PlusJakartaSans
                                )
                                Text(
                                    text = "${item.cantidad} ${item.unidad}",
                                    color = Orange,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = PlusJakartaSans
                                )
                            }
                        }
                        IconButton(
                            onClick = { onDeleteIngrediente(item) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.delete_24px),
                                contentDescription = "Eliminar",
                                modifier = Modifier.size(18.dp),
                                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.recipeInputWell
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    CampoIngrediente(
                        value = ingredienteInput,
                        onValueChange = { ingredienteInput = it },
                        placeholder = "Ingrediente (ej. Salsa de tomate)",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CampoIngrediente(
                            value = cantidadInput,
                            onValueChange = { cantidadInput = it },
                            placeholder = "Cantidad (ej. 2)",
                            modifier = Modifier.weight(1f)
                        )


                        ExposedDropdownMenuBox(
                            expanded = expandedComboBox,
                            onExpandedChange = { expandedComboBox = !expandedComboBox },
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                                    .height(38.dp),
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.recipeInput
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 14.dp, end = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = unidadSeleccionada.ifBlank { "Unidad de medida" },
                                        color = if (unidadSeleccionada.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 13.sp,
                                        fontFamily = PlusJakartaSans,
                                        maxLines = 1
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = "Seleccionar unidad",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            ExposedDropdownMenu(
                                expanded = expandedComboBox,
                                onDismissRequest = { expandedComboBox = false },
                                modifier = Modifier.background(MaterialTheme.colorScheme.recipeInput)
                            ) {
                                opcionesUnidades.forEach { opcion ->
                                    DropdownMenuItem(
                                        text = { Text(opcion, color = MaterialTheme.colorScheme.onSurface, fontFamily = PlusJakartaSans) },
                                        onClick = {
                                            unidadSeleccionada = opcion
                                            expandedComboBox = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (ingredienteInput.isNotBlank() && cantidadInput.isNotBlank()) {
                                onAddIngrediente(
                                    IngredienteItem(
                                        nombre = ingredienteInput,
                                        cantidad = cantidadInput,
                                        unidad = unidadSeleccionada.ifBlank { "Unidades" }
                                    )
                                )
                                ingredienteInput = ""
                                cantidadInput = ""
                                unidadSeleccionada = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Orange),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.plus_icon),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                colorFilter = ColorFilter.tint(Color.White)
                            )
                            Text(
                                "Añadir ingrediente",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontFamily = PlusJakartaSans,
                                fontSize = 14.sp
                            )
                        }
                    }

                }
            }
        }
    }
}

@Composable
private fun CampoIngrediente(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.recipeInput
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = PlusJakartaSans
                ),
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                            fontFamily = PlusJakartaSans,
                            maxLines = 1
                        )
                    }
                    innerTextField()
                }
            )
        }
    }
}
