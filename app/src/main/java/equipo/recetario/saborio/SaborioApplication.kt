package equipo.recetario.saborio

import android.app.Application
import equipo.recetario.saborio.model.data.database.SaborioDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SaborioApplication : Application() {

    val database: SaborioDatabase by lazy { SaborioDatabase.getInstance(this) }

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch { database.openHelper.writableDatabase }
    }
}