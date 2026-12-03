package equipo.recetario.saborio.view.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import equipo.recetario.saborio.R
import equipo.recetario.saborio.model.data.RecetaPrueba
import equipo.recetario.saborio.model.domain.Receta
import equipo.recetario.saborio.ui.theme.Brown
import equipo.recetario.saborio.ui.theme.DarkBackground
import equipo.recetario.saborio.ui.theme.Epilogue
import equipo.recetario.saborio.ui.theme.Orange
import equipo.recetario.saborio.ui.theme.Peach
import equipo.recetario.saborio.ui.theme.PlusJakartaSans
import equipo.recetario.saborio.utilities.EtiquetasPredeterminadas
import equipo.recetario.saborio.utilities.getColorByEtiqueta

@Composable
fun RecetaElement(
    receta: Receta,
    mostrarBotonGuardar: Boolean,
    onGuardarClick: (Receta) -> Unit,
    onRecetaClick: (Receta) -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onRecetaClick(receta)
            }
    ) {
        Column(
            modifier = Modifier.padding(all = 12.dp)
        ) {
            Box() {
                ImagenReceta(
                    receta = receta,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(shape = RoundedCornerShape(size = 16.dp))
                )
                if (mostrarBotonGuardar) {
                    BtnGuardar(
                        estaGuardada = receta.esGuardada,
                        onClick = { onGuardarClick(receta) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    )
                }
                EtiquetaEstrellas(
                    calificacion = receta.calificacion,
                    esTarjeta = true,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )
            }
            Text(
                text = receta.nombre,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = Epilogue,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                receta.etiquetas.take(3).forEach { tag ->
                    EtiquetaTag(texto = tag)
                }
            }
        }
    }
}

@Composable
fun BtnGuardar(
    estaGuardada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val colorFondo = if (estaGuardada) Orange else MaterialTheme.colorScheme.surfaceVariant
    val colorIcono = if (estaGuardada) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    IconButton(
        onClick = onClick,
        modifier
            .size(48.dp)
            .background(colorFondo, CircleShape)
    ) {
        Image(
            painter = painterResource(R.drawable.guardar_icon),
            contentDescription = "guardar_icon",
            colorFilter = ColorFilter.tint(colorIcono)
        )
    }
}

@Composable
fun EtiquetaEstrellas(
    calificacion: Double,
    modifier: Modifier,
    esTarjeta: Boolean = false
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (esTarjeta) Color.Black.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surfaceVariant
        ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            if (esTarjeta) {
                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = "Calificación",
                    modifier = Modifier.size(16.dp),
                    tint = Peach
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Calificación",
                    modifier = Modifier.size(16.dp),
                    tint = Orange
                )
            }
            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = String.format(Locale.getDefault(), "%.1f", calificacion),
                color = if (esTarjeta) Color.White else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun EtiquetaTag(
    texto: String,
    grande: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colores = getColorByEtiqueta(texto)
    val colorTextoGrande = if (colores.second == Color.White) colores.first else colores.second
    val esPersonalizada = EtiquetasPredeterminadas.listaEtiquetas.none {
        it.equals(texto, ignoreCase = true)
    }
    val textoClaroEnOscuro = grande &&
        MaterialTheme.colorScheme.background == DarkBackground &&
        (esPersonalizada || texto.equals(EtiquetasPredeterminadas.PANADERIA, ignoreCase = true))
    Surface(
        modifier = modifier,
        color = if (grande) MaterialTheme.colorScheme.surfaceVariant else colores.first,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = texto,
            color = when {
                textoClaroEnOscuro -> MaterialTheme.colorScheme.onSurface
                grande -> colorTextoGrande
                else -> colores.second
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = PlusJakartaSans,
            modifier = Modifier.padding(
                horizontal = if (grande) 12.dp else 10.dp,
                vertical = if (grande) 5.dp else 3.dp
            )
        )
    }
}


@Preview(showBackground = true)
@Composable
fun RecetaElementPreview() {
    RecetaElement(
        RecetaPrueba,
        true,
        {},
        {}
    )
}