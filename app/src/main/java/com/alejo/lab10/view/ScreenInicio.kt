package com.alejo.lab10.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ScreenInicio(onVerSeries: () -> Unit = {}) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text("LABORATORIO 10", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Tu catálogo de series", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("Consulta, registra, edita y elimina series con una API REST y Retrofit.", style = MaterialTheme.typography.bodyLarge)
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Compose + Retrofit + Django", style = MaterialTheme.typography.titleMedium)
                Text("GET · POST · PUT · DELETE")
                Text("Servidor del emulador: 10.0.2.2:8000", style = MaterialTheme.typography.bodySmall)
            }
        }
        Button(onClick = onVerSeries, modifier = Modifier.fillMaxWidth()) { Text("Ver mis series") }
    }
}
