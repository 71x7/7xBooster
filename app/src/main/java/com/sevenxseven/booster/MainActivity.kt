package com.sevenxseven.booster

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rikka.shizuku.Shizuku
import java.util.Locale

private data class Game(val name: String, val packageName: String)
private enum class TouchArea(val label: String) {
    LEFT("Izq."), ALL("Todo"), RIGHT("Der."), FOCUS("Enfoque")
}

private val Navy = Color(0xFF071A2D)
private val Panel = Color(0xFF102B45)
private val Panel2 = Color(0xFF173852)
private val Cyan = Color(0xFF79D9F7)
private val Muted = Color(0xFF9CB5C9)

class MainActivity : ComponentActivity() {
    private val games = listOf(
        Game("Free Fire", "com.dts.freefireth"),
        Game("Free Fire MAX", "com.dts.freefiremax")
    )
    private var shizukuReady by mutableStateOf(false)
    private var shizukuGranted by mutableStateOf(false)
    private var statusMessage by mutableStateOf("Comprobando Shizuku…")

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQUEST_CODE) {
            shizukuGranted = grantResult == PackageManager.PERMISSION_GRANTED
            statusMessage = if (shizukuGranted) "Permiso concedido." else "Permiso denegado."
        }
    }
    private val binderReceivedListener = Shizuku.OnBinderReceivedListener { refreshShizukuState() }
    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        shizukuReady = false
        shizukuGranted = false
        statusMessage = "Shizuku se desconectó."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        refreshShizukuState()

        val prefs = getSharedPreferences("zayon_style_settings", MODE_PRIVATE)
        val installed = games.filter {
            try { packageManager.getPackageInfo(it.packageName, PackageManager.GET_ACTIVITIES); true }
            catch (_: Exception) { false }
        }

        setContent {
            var selectedGame by remember { mutableStateOf(installed.firstOrNull()) }
            var area by remember { mutableStateOf(TouchArea.ALL) }
            var sensitivityX by remember { mutableFloatStateOf(1.45f) }
            var sensitivityY by remember { mutableFloatStateOf(1.45f) }
            var acceleration by remember { mutableStateOf(false) }
            var enabled by remember { mutableStateOf(false) }
            var focusPosition by remember { mutableFloatStateOf(0.5f) }
            var focusSize by remember { mutableFloatStateOf(0.5f) }
            var showFocus by remember { mutableStateOf(false) }
            var message by remember { mutableStateOf("Ajusta los valores y pulsa Guardar.") }

            fun load() {
                val game = selectedGame ?: return
                val key = "${game.packageName}_${area.name}"
                sensitivityX = prefs.getFloat("${key}_x", 1.45f)
                sensitivityY = prefs.getFloat("${key}_y", 1.45f)
                acceleration = prefs.getBoolean("${key}_accel", false)
                enabled = prefs.getBoolean("${key}_enabled", false)
                focusPosition = prefs.getFloat("${key}_position", 0.5f)
                focusSize = prefs.getFloat("${key}_size", 0.5f)
                message = "Perfil cargado."
            }

            MaterialTheme(colorScheme = darkColorScheme(
                primary = Cyan, background = Navy, surface = Panel,
                onPrimary = Navy, onBackground = Color.White, onSurface = Color.White
            )) {
                Surface(Modifier.fillMaxSize(), color = Navy) {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(13.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("7xBooster", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                                Text("SENSIBILIDAD TÁCTIL", color = Cyan, fontSize = 11.sp, letterSpacing = 2.sp)
                            }
                            Text("●", color = if (shizukuReady && shizukuGranted) Color(0xFF7DE0A0) else Color(0xFFFFC66D), fontSize = 20.sp)
                        }

                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                Text("JUEGO", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    installed.forEach { game ->
                                        FilterChip(
                                            selected = selectedGame == game,
                                            onClick = { selectedGame = game; load() },
                                            label = { Text(game.name, fontSize = 12.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Cyan, selectedLabelColor = Navy
                                            )
                                        )
                                    }
                                }
                                if (installed.isEmpty()) Text("No se detectó Free Fire instalado.", color = Muted, fontSize = 12.sp)
                            }
                        }

                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                                Text("FUNCIÓN", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                                Text("Ajustes de sensibilidad", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("Configura los valores X e Y y selecciona el área de referencia.", color = Muted, fontSize = 12.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Activar sensibilidad", color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Text("Activar este perfil de configuración", color = Muted, fontSize = 11.sp)
                                    }
                                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                                }
                                HorizontalDivider(color = Color(0xFF294760))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Aceleración táctil", color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Text("Opción guardada en el perfil", color = Muted, fontSize = 11.sp)
                                    }
                                    Switch(checked = acceleration, onCheckedChange = { acceleration = it })
                                }
                            }
                        }

                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text("ÁREA DE APLICACIÓN", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                    TouchArea.entries.forEach { item ->
                                        val selected = area == item
                                        TextButton(
                                            onClick = { area = item; load() },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.textButtonColors(
                                                containerColor = if (selected) Cyan else Panel2,
                                                contentColor = if (selected) Navy else Color.White
                                            ),
                                            contentPadding = PaddingValues(horizontal = 3.dp, vertical = 7.dp)
                                        ) { Text(item.label, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                    }
                                }
                                SensitivityControl("Y", sensitivityY, { sensitivityY = it })
                                SensitivityControl("X", sensitivityX, { sensitivityX = it })
                                OutlinedButton(
                                    onClick = { showFocus = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)
                                ) {
                                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                                        Text("Zona de enfoque", fontWeight = FontWeight.SemiBold)
                                        Text("Ajusta posición y tamaño del área", color = Muted, fontSize = 11.sp)
                                    }
                                    Text("›", fontSize = 22.sp)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = { load() }, modifier = Modifier.weight(1f)) { Text("CARGAR") }
                            Button(
                                onClick = {
                                    val game = selectedGame
                                    if (game == null) {
                                        message = "Instala Free Fire para crear un perfil."
                                    } else {
                                        val key = "${game.packageName}_${area.name}"
                                        prefs.edit()
                                            .putFloat("${key}_x", sensitivityX)
                                            .putFloat("${key}_y", sensitivityY)
                                            .putBoolean("${key}_accel", acceleration)
                                            .putBoolean("${key}_enabled", enabled)
                                            .putFloat("${key}_position", focusPosition)
                                            .putFloat("${key}_size", focusSize)
                                            .apply()
                                        message = "Configuración guardada para ${game.name} · ${area.label}."
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Navy)
                            ) { Text("GUARDAR", fontWeight = FontWeight.Bold) }
                        }
                        Text(message, color = Color(0xFF9DE2B1), fontSize = 12.sp)
                        Card(colors = CardDefaults.cardColors(containerColor = Panel2), shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("SHIZUKU · ${if (shizukuReady && shizukuGranted) "CONECTADO" else "NO AUTORIZADO"}", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text(statusMessage, color = Muted, fontSize = 11.sp)
                                if (shizukuReady && !shizukuGranted) {
                                    TextButton(onClick = { requestShizukuPermission() }) { Text("AUTORIZAR SHIZUKU") }
                                }
                            }
                        }
                        Text(
                            "Aviso: esta versión guarda los ajustes X/Y y las áreas en el dispositivo. No cambia por sí sola la sensibilidad interna de Free Fire ni inyecta o transforma toques. Shizuku no concede esa capacidad automáticamente.",
                            color = Color(0xFFFFD18A), fontSize = 11.sp, lineHeight = 16.sp
                        )
                        selectedGame?.let { game ->
                            Button(
                                onClick = { packageManager.getLaunchIntentForPackage(game.packageName)?.let { startActivity(it) } },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Panel2)
                            ) { Text("ABRIR ${game.name}", color = Color.White) }
                        }
                    }
                }
            }

            if (showFocus) {
                AlertDialog(
                    onDismissRequest = { showFocus = false },
                    containerColor = Panel,
                    title = { Text("Zona de enfoque", color = Color.White) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Posición", color = Muted)
                            Slider(value = focusPosition, onValueChange = { focusPosition = it })
                            Text("Tamaño", color = Muted)
                            Slider(value = focusSize, onValueChange = { focusSize = it })
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showFocus = false }) { Text("LISTO", color = Cyan) }
                    }
                )
            }
        }
    }

    @Composable
    private fun SensitivityControl(axis: String, value: Float, onValue: (Float) -> Unit) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(axis, color = Cyan, fontWeight = FontWeight.Black, modifier = Modifier
                    .background(Panel2, RoundedCornerShape(5.dp)).padding(horizontal = 8.dp, vertical = 4.dp))
                Text("  Sensibilidad $axis", color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(String.format(Locale.US, "%.2f", value), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { onValue((value - 0.05f).coerceAtLeast(0.10f)) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(42.dp)) { Text("−", fontSize = 20.sp) }
                Slider(value = value, onValueChange = onValue, valueRange = 0.10f..3.00f, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = { onValue((value + 0.05f).coerceAtMost(3.00f)) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(42.dp)) { Text("+", fontSize = 20.sp) }
            }
        }
    }

    private fun refreshShizukuState() {
        shizukuReady = try { Shizuku.pingBinder() } catch (_: Exception) { false }
        shizukuGranted = if (shizukuReady) {
            try { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED } catch (_: Exception) { false }
        } else false
        statusMessage = when {
            !shizukuReady -> "Inicia el servicio desde Shizuku."
            shizukuGranted -> "Permiso concedido a 7xBooster."
            else -> "Autoriza 7xBooster para continuar."
        }
    }

    private fun requestShizukuPermission() {
        try {
            if (Shizuku.isPreV11()) statusMessage = "Actualiza Shizuku."
            else Shizuku.requestPermission(REQUEST_CODE)
        } catch (_: Exception) { statusMessage = "No se pudo solicitar el permiso." }
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        super.onDestroy()
    }

    companion object { private const val REQUEST_CODE = 7107 }
}
