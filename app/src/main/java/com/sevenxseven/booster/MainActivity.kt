package com.sevenxseven.booster

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import java.util.concurrent.Executors

private data class Game(val name: String, val packageName: String)

class MainActivity : ComponentActivity() {
    private val games = listOf(
        Game("Free Fire", "com.dts.freefireth"),
        Game("Free Fire MAX", "com.dts.freefiremax")
    )
    private val worker = Executors.newSingleThreadExecutor()
    private var shizukuReady by mutableStateOf(false)
    private var shizukuGranted by mutableStateOf(false)
    private var statusMessage by mutableStateOf("Comprobando Shizuku…")

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQUEST_CODE) {
            shizukuGranted = grantResult == PackageManager.PERMISSION_GRANTED
            statusMessage = if (shizukuGranted) "Permiso concedido. Shizuku está listo." else "Permiso de Shizuku denegado."
        }
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshShizukuState()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        shizukuReady = false
        shizukuGranted = false
        statusMessage = "Shizuku se desconectó. Inicia el servicio e inténtalo otra vez."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        refreshShizukuState()

        val prefs = getSharedPreferences("profiles", MODE_PRIVATE)
        val installed = games.filter {
            try {
                packageManager.getPackageInfo(it.packageName, PackageManager.GET_ACTIVITIES)
                true
            } catch (_: Exception) { false }
        }

        setContent {
            var selected by remember { mutableStateOf(installed.firstOrNull()) }
            var resultMessage by remember { mutableStateOf("Aún no se ha aplicado ningún ajuste.") }

            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFB7C4D8),
                    background = Color(0xFF090B10),
                    surface = Color(0xFF151922)
                )
            ) {
                Surface(Modifier.fillMaxSize(), color = Color(0xFF090B10)) {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("7xBooster", fontSize = 29.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Text("CONTROL DEL DISPOSITIVO", color = Color(0xFF8D9AAF), fontSize = 11.sp, letterSpacing = 2.sp)

                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF151922))) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Conexión Shizuku", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    when {
                                        !shizukuReady -> "Servicio no conectado"
                                        shizukuGranted -> "Conectado · permiso autorizado"
                                        else -> "Conectado · falta autorizar 7xBooster"
                                    },
                                    color = if (shizukuReady && shizukuGranted) Color(0xFF9ED6AE) else Color(0xFFE6C78A)
                                )
                                Text(statusMessage, color = Color(0xFF9AA7B8), fontSize = 12.sp)
                                Button(
                                    onClick = { requestShizukuPermission() },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = shizukuReady && !shizukuGranted
                                ) { Text(if (shizukuReady) "AUTORIZAR 7xBOOSTER" else "ABRE SHIZUKU Y ACTIVA EL SERVICIO") }
                            }
                        }

                        Text("Tus juegos", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        if (installed.isEmpty()) {
                            Text("No se detectó Free Fire ni Free Fire MAX.", color = Color.LightGray)
                        } else {
                            installed.forEach { game ->
                                Card(
                                    onClick = { selected = game },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selected == game) Color(0xFF263244) else Color(0xFF151922)
                                    )
                                ) {
                                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(game.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                                            Text("Perfil seleccionado", color = Color(0xFF9AA7B8), fontSize = 12.sp)
                                        }
                                        if (selected == game) Text("ACTIVO", color = Color(0xFFB7C4D8), fontSize = 10.sp)
                                    }
                                }
                            }
                        }

                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF151922))) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Pantalla", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    "Aplica el máximo refresco que el panel del teléfono anuncie como compatible. Esto cambia la fluidez visual; no aumenta la sensibilidad táctil ni modifica Free Fire.",
                                    color = Color(0xFF9AA7B8), fontSize = 12.sp
                                )
                                Button(
                                    onClick = {
                                        val maxRate = windowManager.defaultDisplay.supportedModes.maxOfOrNull { it.refreshRate } ?: 60f
                                        applyRefreshRate(maxRate) { resultMessage = it }
                                    },
                                    enabled = shizukuReady && shizukuGranted,
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("APLICAR MÁXIMO REFRESCO COMPATIBLE") }
                                Text(resultMessage, color = Color(0xFFB7C4D8), fontSize = 12.sp)
                            }
                        }

                        selected?.let { game ->
                            OutlinedButton(
                                onClick = {
                                    prefs.edit().putString("last_game", game.packageName).apply()
                                    packageManager.getLaunchIntentForPackage(game.packageName)?.let { startActivity(it) }
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) { Text("ABRIR ${game.name}") }
                        }

                        Text(
                            "La sensibilidad real del panel depende del firmware y del controlador táctil. 7xBooster no inventa un ajuste táctil si Xiaomi/Android no lo expone.",
                            color = Color(0xFF778397), fontSize = 11.sp, lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }

    private fun refreshShizukuState() {
        shizukuReady = try { Shizuku.pingBinder() } catch (_: Exception) { false }
        shizukuGranted = if (shizukuReady) {
            try { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED } catch (_: Exception) { false }
        } else false
        statusMessage = when {
            !shizukuReady -> "Inicia Shizuku desde su propia aplicación."
            shizukuGranted -> "Permiso concedido. Shizuku está listo."
            else -> "Conexión detectada. Autoriza el permiso para continuar."
        }
    }

    private fun requestShizukuPermission() {
        try {
            if (Shizuku.isPreV11()) {
                statusMessage = "Tu versión de Shizuku es antigua. Actualízala para continuar."
            } else {
                Shizuku.requestPermission(REQUEST_CODE)
            }
        } catch (_: Exception) {
            statusMessage = "No se pudo solicitar el permiso. Comprueba que Shizuku siga activo."
        }
    }

    private fun applyRefreshRate(rate: Float, onResult: (String) -> Unit) {
        val safeRate = rate.coerceIn(60f, 240f)
        worker.execute {
            try {
                val command = "settings put system peak_refresh_rate $safeRate; settings put system min_refresh_rate 60.0; settings get system peak_refresh_rate"
                val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
                val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
                val exitCode = process.waitFor()
                runOnUiThread {
                    onResult(
                        if (exitCode == 0 && output.isNotBlank() && output != "null")
                            "Ajuste enviado y lectura del sistema: $output Hz. Si el sistema lo limita, puede no mantenerse."
                        else "Android no confirmó el cambio. Tu fabricante puede bloquear este ajuste."
                    )
                }
            } catch (e: Exception) {
                runOnUiThread { onResult("No se pudo aplicar: ${e.message ?: "error de Shizuku"}") }
            }
        }
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        worker.shutdown()
        super.onDestroy()
    }

    companion object { private const val REQUEST_CODE = 7107 }
}
