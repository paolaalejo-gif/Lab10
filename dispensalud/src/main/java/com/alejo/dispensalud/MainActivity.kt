package com.alejo.dispensalud

import android.os.Bundle
import android.os.Build
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alejo.dispensalud.data.MedicamentosContainer
import com.alejo.dispensalud.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF006B5F))) {
                val permiso = "android.permission.ACCESS_LOCAL_NETWORK"
                var autorizado by remember { mutableStateOf(Build.VERSION.SDK_INT < 37 || ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED) }
                val solicitud = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { autorizado = it }
                if (autorizado) {
                    val vm: MedicamentosViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T = MedicamentosViewModel(MedicamentosContainer.repository) as T
                    })
                    MedicamentosScreen(vm)
                } else Scaffold { padding ->
                    Column(Modifier.padding(padding).padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Text("Conectar el inventario", style = MaterialTheme.typography.headlineMedium)
                        Text("Permite la conexión local para consultar la API del laboratorio en el equipo anfitrión.")
                        Button(onClick = { solicitud.launch(permiso) }) { Text("Permitir conexión local") }
                    }
                }
            }
        }
    }
}
