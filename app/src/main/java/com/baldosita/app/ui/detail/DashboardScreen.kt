package com.baldosita.app.ui.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.baldosita.app.data.model.ConfiguracionBaldosa
import com.baldosita.app.data.model.HistorialItem
import com.baldosita.app.data.model.ResumenData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    baldosaId: Int,
    viewModel: DashboardViewModel,
    onBack: () -> Unit
) {
    LaunchedEffect(baldosaId) {
        viewModel.cargarDatosCompletos(baldosaId)
    }

    val state by viewModel.uiState.collectAsState()
    var tabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Resumen", "Historial", "Ajustes")
    val icons = listOf(Icons.Default.Dashboard, Icons.Default.BarChart, Icons.Default.Settings)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.resumen?.alias ?: "Cargando...") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {

            // TABS
            TabRow(selectedTabIndex = tabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = tabIndex == index,
                        onClick = { tabIndex = index },
                        text = { Text(title) },
                        icon = { Icon(icons[index], null) }
                    )
                }
            }

            // CONTENIDO
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else {
                    when (tabIndex) {
                        0 -> ResumenContent(state.resumen)
                        1 -> HistorialContent(state.historial)
                        2 -> ConfigContent(state.config) { nuevaConf ->
                            viewModel.guardarConfig(baldosaId, nuevaConf)
                        }
                    }
                }
            }
        }
    }
}

// --- PESTAÑA 1: RESUMEN ---
@Composable
fun ResumenContent(data: ResumenData?) {
    data?.let {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(20.dp))
            VoltageGauge(voltage = it.voltajeActual)
            Spacer(modifier = Modifier.height(30.dp))
            StatCard("Pisadas Hoy", "${it.pisadasHoy}", Color(0xFF2196F3))
            Spacer(modifier = Modifier.height(10.dp))
            StatCard("Energía Hoy", "${it.energiaHoy} J", Color(0xFFFF9800))
        }
    }
}

// --- PESTAÑA 2: HISTORIAL (GRÁFICO RESTAURADO) ---
@Composable
fun HistorialContent(historial: List<HistorialItem>) {
    Column {
        Text("Últimos 7 días", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(32.dp))

        if (historial.isNotEmpty()) {
            BarChart(historial)
        } else {
            Text("No hay datos históricos aún.")
        }
    }
}

@Composable
fun BarChart(data: List<HistorialItem>) {
    // Calculamos el máximo para escalar las barras.
    // Ahora que borraste el duplicado en Baldosa.kt, esto NO dará error rojo.
    val maxPasos = data.maxOfOrNull { it.totalPisadas } ?: 1

    Row(
        modifier = Modifier.fillMaxWidth().height(200.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        data.forEach { item ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                // Barra
                val barHeight = (item.totalPisadas.toFloat() / maxPasos.toFloat()) * 150f

                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(barHeight.dp.coerceAtLeast(10.dp))
                        .background(MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.small)
                )
                Spacer(modifier = Modifier.height(4.dp))

                // Fecha
                Text(
                    text = item.fecha.takeLast(2), // "02"
                    fontSize = 10.sp
                )
            }
        }
    }
}

// --- PESTAÑA 3: CONFIGURACIÓN ---
@Composable
fun ConfigContent(config: ConfiguracionBaldosa?, onSave: (ConfiguracionBaldosa) -> Unit) {
    config?.let { currentConfig ->
        var umbral by remember { mutableStateOf(currentConfig.umbral.toFloat()) }
        var ledsOn by remember { mutableStateOf(currentConfig.ledsOn) }
        // Manejamos el nulo de modoDemo con elvis operator
        var modoDemo by remember { mutableStateOf(currentConfig.modoDemo ?: false) }

        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Ajustes del Dispositivo", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(24.dp))

            Text("Umbral de Pisada: ${umbral.toInt()}")
            Slider(
                value = umbral,
                onValueChange = { umbral = it },
                valueRange = 0f..4095f
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Luces LED")
                Switch(checked = ledsOn, onCheckedChange = { ledsOn = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Modo Demostración")
                Switch(checked = modoDemo, onCheckedChange = { modoDemo = it })
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { onSave(ConfiguracionBaldosa(umbral.toInt(), ledsOn, modoDemo)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Cambios")
            }
        }
    }
}

// --- COMPONENTES VISUALES ---
@Composable
fun VoltageGauge(voltage: Double) {
    val maxVoltage = 5.0
    val progress = (voltage / maxVoltage).toFloat().coerceIn(0f, 1f)
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
        Canvas(modifier = Modifier.size(150.dp)) {
            drawArc(color = Color.LightGray.copy(alpha = 0.3f), startAngle = 135f, sweepAngle = 270f, useCenter = false, style = Stroke(width = 40f, cap = StrokeCap.Round))
            drawArc(color = Color(0xFF4CAF50), startAngle = 135f, sweepAngle = 270f * progress, useCenter = false, style = Stroke(width = 40f, cap = StrokeCap.Round))
        }
        Text(text = String.format("%.2f V", voltage), fontSize = 32.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StatCard(title: String, value: String, color: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)), modifier = Modifier.width(150.dp)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = color)
            Text(title, fontSize = 14.sp)
        }
    }
}