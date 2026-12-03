package equipo.recetario.saborio.model.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sesion")

class SesionPreferences(private val context: Context) {

    private companion object {
        val ID_USUARIO_ACTIVO = intPreferencesKey("id_usuario_activo")
        val ID_USUARIO_BIOMETRICO = intPreferencesKey("id_usuario_biometrico")
        val MODO_OSCURO = booleanPreferencesKey("modo_oscuro")
    }

    val idUsuarioActivo: Flow<Int?> = context.dataStore.data.map { prefs ->
        prefs[ID_USUARIO_ACTIVO]
    }

    val modoOscuro: Flow<Boolean?> = context.dataStore.data.map { prefs ->
        prefs[MODO_OSCURO]
    }

    suspend fun guardarSesion(idUsuario: Int) {
        context.dataStore.edit { prefs ->
            prefs[ID_USUARIO_ACTIVO] = idUsuario
            prefs[ID_USUARIO_BIOMETRICO] = idUsuario
        }
    }

    suspend fun guardarModoOscuro(activo: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[MODO_OSCURO] = activo
        }
    }

    fun idUsuarioBiometrico(): Flow<Int?> = context.dataStore.data.map { prefs ->
        prefs[ID_USUARIO_BIOMETRICO]
    }

    suspend fun cerrarSesion() {
        context.dataStore.edit { prefs -> prefs.remove(ID_USUARIO_ACTIVO) }
    }
}