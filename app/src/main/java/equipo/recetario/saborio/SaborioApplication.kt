package equipo.recetario.saborio

import android.app.Application
import equipo.recetario.saborio.model.data.database.SaborioDatabase

class SaborioApplication : Application() {

    val database: SaborioDatabase by lazy { SaborioDatabase.getInstance(this) }
}