package cl.duoc.mastermartini

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import cl.duoc.mastermartini.data.remote.esServidorLocal
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mastermartini.navigation.AppNavigation
import cl.duoc.mastermartini.ui.theme.MasterMartiniTheme
import cl.duoc.mastermartini.ui.utils.anchoVentana
import cl.duoc.mastermartini.viewmodel.PreferenciasViewModel

class MainActivity : ComponentActivity() {

    private val permisoRedLocal = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Android 17 bloquea la conexión a la red local sin este permiso; con el backend en EC2 no se pide.
        if (esServidorLocal(BuildConfig.API_URL) &&
            checkSelfPermission(PERMISO_RED_LOCAL) != PackageManager.PERMISSION_GRANTED
        ) {
            permisoRedLocal.launch(PERMISO_RED_LOCAL)
        }
        setContent {
            // Se crea aquí porque "letra grande" afecta al tema de toda la app.
            val preferenciasViewModel: PreferenciasViewModel = viewModel(factory = PreferenciasViewModel.Factory)
            val letraGrande by preferenciasViewModel.letraGrande.collectAsState()
            MasterMartiniTheme(letraGrande = letraGrande) {
                AppNavigation(anchoVentana = anchoVentana(), preferenciasViewModel = preferenciasViewModel)
            }
        }
    }

    private companion object {
        const val PERMISO_RED_LOCAL = "android.permission.ACCESS_LOCAL_NETWORK"
    }
}
