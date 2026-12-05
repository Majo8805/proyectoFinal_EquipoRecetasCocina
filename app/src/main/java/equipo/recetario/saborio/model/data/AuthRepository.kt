package equipo.recetario.saborio.model.data

import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth = Firebase.auth

    val usuarioActual: FirebaseUser? get() = auth.currentUser

    suspend fun registrar(correo: String, password: String): Result<FirebaseUser> =
        llamar {
            val resultado = auth.createUserWithEmailAndPassword(correo.trim(), password).await()
            checkNotNull(resultado.user)
        }

    suspend fun iniciarSesion(correo: String, password: String): Result<FirebaseUser> =
        llamar {
            val resultado = auth.signInWithEmailAndPassword(correo.trim(), password).await()
            checkNotNull(resultado.user)
        }

    suspend fun restablecerContrasena(correo: String): Result<Unit> =
        llamar {
            auth.sendPasswordResetEmail(correo.trim()).await()
            Unit
        }

    fun cerrarSesion() = auth.signOut()

    private suspend fun <T> llamar(bloque: suspend () -> T): Result<T> =
        try {
            Result.success(bloque())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(mensaje(e), e))
        }

    private fun mensaje(e: Exception): String = when (e) {
        is FirebaseAuthWeakPasswordException -> "La contraseña es muy débil (mínimo 6 caracteres)."
        is FirebaseAuthUserCollisionException -> "El correo electrónico ya está registrado."
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> "Correo o contraseña incorrectos."
        is FirebaseTooManyRequestsException -> "Demasiados intentos. Intenta más tarde."
        is FirebaseNetworkException -> "Sin conexión a internet."
        else -> e.message ?: "Ocurrió un error inesperado."
    }
}
