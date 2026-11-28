package cl.duoc.mastermartini.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import java.io.File
import kotlinx.coroutines.CoroutineScope

// DataStore real guardado en un archivo temporal: prueba el guardado sin un teléfono.
fun dataStoreDePrueba(scope: CoroutineScope): DataStore<Preferences> {
    val archivo = File.createTempFile("mastermartini", ".preferences_pb").apply { delete() }
    return PreferenceDataStoreFactory.create(scope = scope) { archivo }
}
