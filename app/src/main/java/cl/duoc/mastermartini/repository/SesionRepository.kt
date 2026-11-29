package cl.duoc.mastermartini.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import cl.duoc.mastermartini.data.model.Cuenta
import cl.duoc.mastermartini.data.model.Sesion
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Guarda la sesión (token + cuenta) en DataStore para no pedir el login cada vez que se abre la app.
// La contraseña nunca se guarda en el teléfono.
class SesionRepository(private val dataStore: DataStore<Preferences>) {
    private val clave = stringPreferencesKey("sesion")
    private val gson = Gson()

    val sesion: Flow<Sesion?> = dataStore.data.map { p ->
        p[clave]?.let { runCatching { gson.fromJson(it, Sesion::class.java) }.getOrNull() }
    }

    suspend fun actual(): Sesion? = sesion.first()

    suspend fun guardar(sesion: Sesion) {
        dataStore.edit { it[clave] = gson.toJson(sesion) }
    }

    // Tras programar o cancelar la eliminación, el servidor devuelve la cuenta actualizada.
    suspend fun actualizarCuenta(cuenta: Cuenta) {
        actual()?.let { guardar(it.copy(cuenta = cuenta)) }
    }

    suspend fun cerrar() {
        dataStore.edit {
            it.remove(clave)
            it.remove(CLAVE_CARRO)
        }
    }
}
