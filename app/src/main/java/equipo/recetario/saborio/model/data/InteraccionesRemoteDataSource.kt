package equipo.recetario.saborio.model.data

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore

class InteraccionesRemoteDataSource {
    private val firestore = Firebase.firestore

    fun guardarRecetaGuardada(uidUsuario: String, idReceta: Int) {
        encolarEscritura("guardar receta favorita $idReceta") {
            firestore.collection("usuarios")
                .document(uidUsuario)
                .collection("recetasGuardadas")
                .document(idReceta.toString())
                .set(mapOf("idReceta" to idReceta, "fechaGuardado" to System.currentTimeMillis()))
        }
    }

    fun eliminarRecetaGuardada(uidUsuario: String, idReceta: Int) {
        encolarEscritura("quitar receta favorita $idReceta") {
            firestore.collection("usuarios")
                .document(uidUsuario)
                .collection("recetasGuardadas")
                .document(idReceta.toString())
                .delete()
        }
    }

    fun guardarCalificacion(uidUsuario: String, idReceta: Int, puntuacion: Int) {
        require(puntuacion in 1..5)

        encolarEscritura("guardar calificación de receta $idReceta") {
            firestore.collection("recetas")
                .document(idReceta.toString())
                .collection("calificaciones")
                .document(uidUsuario)
                .set(mapOf(
                    "uidUsuario" to uidUsuario,
                    "puntuacion" to puntuacion,
                    "fechaCalificacion" to System.currentTimeMillis()
                ))
        }
    }

    fun eliminarCalificacion(uidUsuario: String, idReceta: Int) {
        encolarEscritura("eliminar calificación de receta $idReceta") {
            firestore.collection("recetas")
                .document(idReceta.toString())
                .collection("calificaciones")
                .document(uidUsuario)
                .delete()
        }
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

    private fun encolarEscritura(descripcion: String, escritura: () -> Task<*>) {
        try {
            escritura().addOnFailureListener { error ->
                Log.e("InteraccionesRemoteDataSource", "No se pudo sincronizar: $descripcion", error)
            }
        } catch (e: Exception) {
            Log.e("InteraccionesRemoteDataSource", "No se pudo encolar: $descripcion", e)
        }
    }
}
