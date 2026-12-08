package equipo.recetario.saborio.model.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.tasks.await

data class IngredienteRemoto(
    val nombre: String = "",
    val cantidad: Double = 0.0,
    val unidad: String = ""
)

data class RecetaRemotaSincronizada(
    val idDocumento: String,
    val receta: RecetaRemota
)

data class RecetaRemota(
    val uidAutor: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val fotografia: String = "",
    val ingredientes: List<IngredienteRemoto> = emptyList(),
    val pasos: List<String> = emptyList(),
    val etiquetas: List<String> = emptyList(),
    val enlaceWeb: String? = null,
    val esPublica: Boolean = false,
    val fechaCreacion: Long = 0L
)

class RecetasRemoteDataSource {
    private val coleccion = Firebase.firestore.collection("recetas")

    fun guardar(idDocumento: String, receta: RecetaRemota) {
        encolarEscritura("guardar receta $idDocumento") {
            coleccion.document(idDocumento).set(receta)
        }
    }

    suspend fun obtener(idDocumento: String): RecetaRemota? =
        coleccion.document(idDocumento).get().await()
            .toObject(RecetaRemota::class.java)

    suspend fun obtenerPublicas(): List<RecetaRemota> =
        coleccion
            .whereEqualTo("esPublica", true)
            .get()
            .await()
            .toObjects(RecetaRemota::class.java)

    suspend fun obtenerPublicasSincronizadas(): List<RecetaRemotaSincronizada> =
        coleccion
            .whereEqualTo("esPublica", true)
            .get()
            .await()
            .documents
            .mapNotNull { documento ->
                documento.toObject(RecetaRemota::class.java)?.let { receta ->
                    RecetaRemotaSincronizada(documento.id, receta)
                }
            }

    suspend fun obtenerRecetasDelAutor(uidAutor: String): List<RecetaRemotaSincronizada> =
        coleccion
            .whereEqualTo("uidAutor", uidAutor)
            .get()
            .await()
            .documents
            .mapNotNull { documento ->
                documento.toObject(RecetaRemota::class.java)?.let { receta ->
                    RecetaRemotaSincronizada(documento.id, receta)
                }
            }

    fun eliminar(idDocumento: String) {
        encolarEscritura("eliminar receta $idDocumento") {
            coleccion.document(idDocumento).delete()
        }
    }

    fun escucharPublicas(onCambio: (List<RecetaRemotaSincronizada>) -> Unit): ListenerRegistration {
        return coleccion
            .whereEqualTo("esPublica", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                val recetas = snapshot.documents.mapNotNull { documento ->
                    documento.toObject(RecetaRemota::class.java)?.let { receta ->
                        RecetaRemotaSincronizada(documento.id, receta)
                    }
                }
                onCambio(recetas)
            }
    }

    private fun encolarEscritura(descripcion: String, escritura: () -> Task<*>) {
        try {
            escritura().addOnFailureListener { error ->
                Log.e("RecetasRemoteDataSource", "No se pudo sincronizar: $descripcion", error)
            }
        } catch (e: Exception) {
            Log.e("RecetasRemoteDataSource", "No se pudo encolar: $descripcion", e)
        }
    }
}