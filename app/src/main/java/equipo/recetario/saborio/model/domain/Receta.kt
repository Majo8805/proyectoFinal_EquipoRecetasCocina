package equipo.recetario.saborio.model.domain
import equipo.recetario.saborio.model.domain.Ingrediente

data class Receta (
    val id: String,
    val nombre: String,
    val descripcionBreve: String,
    val fotografia: Int,
    val ingredientes: List<Ingrediente>,
    val pasosPreparacion: List<String>,
    val etiquetas: List<String>,
    val enlaceWeb: String?,
    val esPublica: Boolean,
    val esSecreta: Boolean,
    val nombreAutor: String?,
    val calificacion: Double,
    val esGuardada: Boolean,
    val cantidadCalificaciones: Int,
    val idAutor: Int = 0,
    val fotoUri: String? = null,
    val fotoPerfilAutor: Int = equipo.recetario.saborio.R.drawable.avatar_default,
    val fotoUriAutor: String? = null
)