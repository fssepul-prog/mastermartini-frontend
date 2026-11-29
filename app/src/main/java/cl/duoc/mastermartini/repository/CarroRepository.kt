package cl.duoc.mastermartini.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import cl.duoc.mastermartini.data.model.ItemCarro
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Se borra junto con la sesión (SesionRepository.cerrar) para que otra persona no vea el carro.
val CLAVE_CARRO = stringPreferencesKey("carro")

// Carro guardado en el teléfono con DataStore: sigue ahí aunque se cierre la app.
class CarroRepository(private val dataStore: DataStore<Preferences>) {
    private val gson = Gson()

    val items: Flow<List<ItemCarro>> = dataStore.data.map { p ->
        p[CLAVE_CARRO]?.let { runCatching { gson.fromJson(it, Array<ItemCarro>::class.java).toList() }.getOrNull() }.orEmpty()
    }

    suspend fun guardar(items: List<ItemCarro>) {
        dataStore.edit { it[CLAVE_CARRO] = gson.toJson(items) }
    }
}
