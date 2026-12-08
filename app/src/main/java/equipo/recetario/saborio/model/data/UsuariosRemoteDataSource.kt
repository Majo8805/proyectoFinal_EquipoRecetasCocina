package equipo.recetario.saborio.model.data

import android.util.Log
import com.google.android.gms.tasks.Task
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

    fun guardar(uid: String, perfil: PerfilRemoto) {
        guardarEnSegundoPlano(uid, perfil)
    }

    suspend fun obtener(uid: String): PerfilRemoto? =
        coleccion.document(uid).get().await().toObject(PerfilRemoto::class.java)

    fun guardarEnSegundoPlano(uid: String, perfil: PerfilRemoto) {
        encolarEscritura("guardar perfil $uid") {
            coleccion.document(uid).set(perfil)
        }
    }

    private fun encolarEscritura(descripcion: String, escritura: () -> Task<*>) {
        try {
            escritura().addOnFailureListener { error ->
                Log.e("UsuariosRemoteDataSource", "No se pudo sincronizar: $descripcion", error)
            }
        } catch (e: Exception) {
            Log.e("UsuariosRemoteDataSource", "No se pudo encolar: $descripcion", e)
        }
    }
}