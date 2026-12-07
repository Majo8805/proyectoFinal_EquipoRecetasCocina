package equipo.recetario.saborio.utilities

import equipo.recetario.saborio.model.domain.Receta

fun filtrarPorEtiqueta(
    listaActual: List<Receta>,
    etiquetaSeleccionada: String
): List<Receta> {
    if (etiquetaSeleccionada.equals("Todas", ignoreCase = true)) {
        return listaActual
    }

    if (
        etiquetaSeleccionada.equals("Otras", ignoreCase = true) ||
        etiquetaSeleccionada.equals("Otros", ignoreCase = true)
    ) {
        val predeterminadas = EtiquetasPredeterminadas.listaEtiquetas

        return listaActual.filter { receta ->
            receta.etiquetas.any { etiqueta ->
                predeterminadas.none { predeterminada ->
                    predeterminada.equals(etiqueta, ignoreCase = true)
                }
            }
        }
    }

    return listaActual.filter { receta ->
        receta.etiquetas.any { it.equals(etiquetaSeleccionada, ignoreCase = true) }
    }
}
