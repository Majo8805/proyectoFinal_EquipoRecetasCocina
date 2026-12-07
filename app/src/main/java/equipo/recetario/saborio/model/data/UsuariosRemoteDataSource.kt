package equipo.recetario.saborio.model.data

import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

data class PerfilRemoto(
    val nombre: String = "",
    val correo: String = "",
    val fechaNacimiento: String = "",
    val genero: String = "",
    val fotoPerfil: String = "avatar_default",
    val descripcionUsuario: String = "Hola! Estoy usando Saborío!"
)

class UsuariosRemoteDataSource {

    private val coleccion = Firebase.firestore.collection("usuarios")

    suspend fun guardar(uid: String, perfil: PerfilRemoto) {
        coleccion.document(uid).set(perfil).await()
    }

    suspend fun obtener(uid: String): PerfilRemoto? =
        coleccion.document(uid).get().await().toObject(PerfilRemoto::class.java)

    fun guardarEnSegundoPlano(uid: String, perfil: PerfilRemoto) {
        coleccion.document(uid).set(perfil)
    }
}