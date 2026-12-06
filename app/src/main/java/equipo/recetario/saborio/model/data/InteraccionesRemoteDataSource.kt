package equipo.recetario.saborio.model.data

import com.google.firebase.Firebase
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class InteraccionesRemoteDataSource {
    private val firestore = Firebase.firestore

    suspend fun guardarRecetaGuardada(uidUsuario: String, idReceta: Int) {
        firestore.collection("usuarios")
            .document(uidUsuario)
            .collection("recetasGuardadas")
            .document(idReceta.toString())
            .set(mapOf("idReceta" to idReceta, "fechaGuardado" to System.currentTimeMillis()))
            .await()
    }

    suspend fun eliminarRecetaGuardada(uidUsuario: String, idReceta: Int) {
        firestore.collection("usuarios")
            .document(uidUsuario)
            .collection("recetasGuardadas")
            .document(idReceta.toString())
            .delete()
            .await()
    }

    suspend fun guardarCalificacion(uidUsuario: String, idReceta: Int, puntuacion: Int) {
        require(puntuacion in 1..5)

        firestore.collection("recetas")
            .document(idReceta.toString())
            .collection("calificaciones")
            .document(uidUsuario)
            .set(mapOf(
                "uidUsuario" to uidUsuario,
                "puntuacion" to puntuacion,
                "fechaCalificacion" to System.currentTimeMillis()
            ))
            .await()
    }

    suspend fun eliminarCalificacion(uidUsuario: String, idReceta: Int) {
        firestore.collection("recetas")
            .document(idReceta.toString())
            .collection("calificaciones")
            .document(uidUsuario)
            .delete()
            .await()
    }

    fun escucharGuardados(
        uidUsuario: String,
        onCambio: (Set<Int>) -> Unit
    ): ListenerRegistration {
        return firestore.collection("usuarios")
            .document(uidUsuario)
            .collection("recetasGuardadas")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                onCambio(snapshot.documents.mapNotNull { it.id.toIntOrNull() }.toSet())
            }
    }

    fun escucharCalificaciones(
        idReceta: Int,
        onCambio: (Map<String, Int>) -> Unit
    ): ListenerRegistration {
        return firestore.collection("recetas")
            .document(idReceta.toString())
            .collection("calificaciones")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                val calificaciones = snapshot.documents.associate { documento ->
                    documento.id to (documento.getLong("puntuacion")?.toInt() ?: 0)
                }.filterValues { it in 1..5 }

                onCambio(calificaciones)
            }
    }
}
