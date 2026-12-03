package equipo.recetario.saborio.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import equipo.recetario.saborio.model.data.database.entities.EtiquetaEntity
import equipo.recetario.saborio.ui.theme.DarkBackground
import equipo.recetario.saborio.ui.theme.LightBrownGrey
import equipo.recetario.saborio.ui.theme.PlusJakartaSans
import equipo.recetario.saborio.utilities.EtiquetasPredeterminadas

@Composable
fun FiltrosCategorias(
    categoriaSeleccionada: String,
    etiquetas: List<EtiquetaEntity>,
    onCategoriaSelected: (String) -> Unit
) {
    val categorias = remember(etiquetas) {
        val nombresPredeterminados = etiquetas
            .filter { etiqueta ->
                etiqueta.esPredeterminada ||
                    EtiquetasPredeterminadas.listaEtiquetas.any {
                        it.equals(etiqueta.nombre, ignoreCase = true)
                    }
            }
            .map { it.nombre }
            .distinct()

        listOf("Todas") + nombresPredeterminados + "Otras"
    }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        items(categorias) { categoria ->
            val esActiva = categoria == categoriaSeleccionada
            val colorScheme = MaterialTheme.colorScheme
            val fondoInactivo = if (colorScheme.background == DarkBackground) {
                colorScheme.surfaceVariant
            } else {
                LightBrownGrey
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        color = if (esActiva) colorScheme.primary else fondoInactivo
                    )
                    .clickable {
                        onCategoriaSelected(categoria)
                    }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = categoria,
                    color = if (esActiva) colorScheme.onPrimary else colorScheme.onSurface,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun FiltrosCategoriasPreview() {
    var categoriaPrueba by remember { mutableStateOf("Todas") }
    FiltrosCategorias(
        categoriaSeleccionada = categoriaPrueba,
        etiquetas = listOf("Comida", "Cena", "Vegetariana").mapIndexed { index, nombre ->
            EtiquetaEntity(
                id = index + 1,
                nombre = nombre,
                esPredeterminada = true
            )
        },
        onCategoriaSelected = { categoriaPrueba = it }
    )
}