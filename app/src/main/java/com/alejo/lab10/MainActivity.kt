package com.alejo.lab10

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
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.alejo.lab10.ui.theme.Lab10Theme
import com.alejo.lab10.view.SeriesApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab10Theme {
                val permiso = "android.permission.ACCESS_LOCAL_NETWORK"
                var autorizado by remember {
                    mutableStateOf(Build.VERSION.SDK_INT < 37 ||
                        ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED)
                }
                val solicitud = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
                    autorizado = it
                }
                if (autorizado) SeriesApp()
                else Scaffold { pv ->
                    Column(Modifier.fillMaxSize().padding(pv).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Text("Conectar con Django", style = MaterialTheme.typography.headlineMedium)
                        Text("Android 17 solicita acceso a la red local para consultar el servidor del laboratorio en 10.0.2.2:8000.")
                        Button(onClick = { solicitud.launch(permiso) }) { Text("Permitir conexión local") }
                    }
                }
            }
        }
    }
}
