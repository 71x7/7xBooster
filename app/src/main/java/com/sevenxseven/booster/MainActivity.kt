package com.sevenxseven.booster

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

private data class Game(val name: String, val packageName: String)
private data class ButtonProfile(val id: String, val title: String)

class MainActivity : ComponentActivity() {
    private val games = listOf(
        Game("Free Fire", "com.dts.freefireth"),
        Game("Free Fire MAX", "com.dts.freefiremax")
    )
    private val buttonProfiles = listOf(
        ButtonProfile("fire", "Disparo"),
        ButtonProfile("scope", "Mira"),
        ButtonProfile("joystick", "Joystick"),
        ButtonProfile("jump", "Saltar"),
        ButtonProfile("crouch", "Agacharse"),
        ButtonProfile("reload", "Recargar"),
        ButtonProfile("weapon", "Cambiar arma")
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

        val prefs = getSharedPreferences("profiles", MODE_PRIVATE)
        val installed = games.filter {
            try { packageManager.getPackageInfo(it.packageName, PackageManager.GET_ACTIVITIES); true }
            catch (_: Exception) { false }
        }

        setContent {
            var selectedGame by remember { mutableStateOf(installed.firstOrNull()) }
            var selectedButton by remember { mutableStateOf("fire") }
            var sensitivityX by remember { mutableFloatStateOf(1f) }
            var sensitivityY by remember { mutableFloatStateOf(1f) }
            var acceleration by remember { mutableStateOf(false) }
            var enabled by remember { mutableStateOf(true) }
            var savedMessage by remember { mutableStateOf("Selecciona un botón para configurar su perfil.") }

            fun loadProfile(game: Game?, buttonId: String) {
                if (game == null) return
                val key = "${game.packageName}_$buttonId"
                sensitivityX = prefs.getFloat("${key}_x", 1f)
                sensitivityY = prefs.getFloat("${key}_y", 1f)
                acceleration = prefs.getBoolean("${key}_accel", false)
                enabled = prefs.getBoolean("${key}_enabled", true)
            }

            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFF8EDBFF),
                background = Color(0xFF090D14),
                surface = Color(0xFF151E2B)
            )) {
                Surface(Modifier.fillMaxSize(), color = Color(0xFF090D14)) {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(13.dp)
                    ) {
                        Text("7xBooster", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Text("BUTTON CONTROL  ·  PERFILES POR JUEGO", color = Color(0xFF8EDBFF), fontSize = 10.sp, letterSpacing = 1.5.sp)

                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF151E2B))) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text("SHIZUKU", color = Color.White, fontWeight = FontWeight.Bold)
                                Text(
                                    when {
                                        !shizukuReady -> "Servicio desconectado"
                                        shizukuGranted -> "Conectado · permiso concedido"
                                        else -> "Conectado · falta permiso"
                                    },
                                    color = if (shizukuReady && shizukuGranted) Color(0xFF9ED6AE) else Color(0xFFFFD18A)
                                )
                                Text(statusMessage, color = Color.LightGray, fontSize = 12.sp)
                                Button(
                                    onClick = { requestShizukuPermission() },
                                    enabled = shizukuReady && !shizukuGranted,
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("AUTORIZAR SHIZUKU") }
                            }
                        }

                        Text("Selecciona juego", color = Color.White, fontWeight = FontWeight.Bold)
                        installed.forEach { game ->
                            OutlinedButton(
                                onClick = { selectedGame = game; loadProfile(game, selectedButton) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = if (selectedGame == game) Color(0xFF8EDBFF) else Color.White
                                )
                            ) { Text(if (selectedGame == game) "✓  ${game.name}" else game.name) }
                        }

                        Text("BOTONES DEL HUD", color = Color(0xFF8EDBFF), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        buttonProfiles.chunked(2).forEach { rowButtons ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowButtons.forEach { item ->
                                    val active = selectedButton == item.id
                                    OutlinedButton(
                                        onClick = { selectedButton = item.id; loadProfile(selectedGame, item.id) },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (active) Color(0xFF203B50) else Color.Transparent,
                                            contentColor = Color.White
                                        )
                                    ) { Text(item.title) }
                                }
                                if (rowButtons.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }

                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF151E2B))) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                val buttonName = buttonProfiles.firstOrNull { it.id == selectedButton }?.title ?: "Botón"
                                Text("Ajustes: $buttonName", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Perfil activado", color = Color.White, modifier = Modifier.weight(1f))
                                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                                }
                                Text("Sensibilidad X  ·  ${"%.2f".format(sensitivityX)}", color = Color(0xFFB9C7D8))
                                Slider(value = sensitivityX, onValueChange = { sensitivityX = it }, valueRange = 0.25f..3f)
                                Text("Sensibilidad Y  ·  ${"%.2f".format(sensitivityY)}", color = Color(0xFFB9C7D8))
                                Slider(value = sensitivityY, onValueChange = { sensitivityY = it }, valueRange = 0.25f..3f)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Aceleración táctil", color = Color.White)
                                        Text("Perfil individual del botón", color = Color.Gray, fontSize = 11.sp)
                                    }
                                    Switch(checked = acceleration, onCheckedChange = { acceleration = it })
                                }
                                Button(
                                    onClick = {
                                        val game = selectedGame
                                        if (game != null) {
                                            val key = "${game.packageName}_$selectedButton"
                                            prefs.edit()
                                                .putFloat("${key}_x", sensitivityX)
                                                .putFloat("${key}_y", sensitivityY)
                                                .putBoolean("${key}_accel", acceleration)
                                                .putBoolean("${key}_enabled", enabled)
                                                .apply()
                                            savedMessage = "Perfil de $buttonName guardado para ${game.name}."
                                        } else savedMessage = "Instala y selecciona un juego primero."
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("GUARDAR PERFIL") }
                                Text(savedMessage, color = Color(0xFF9ED6AE), fontSize = 12.sp)
                            }
                        }

                        Text(
                            "IMPORTANTE: esta versión guarda perfiles independientes. Todavía no modifica los toques dentro de Free Fire. Android no ofrece a una app externa una API pública para cambiar la sensibilidad de cada botón del HUD; Shizuku por sí solo no elimina esa limitación.",
                            color = Color(0xFFFFD18A), fontSize = 11.sp, lineHeight = 16.sp
                        )
                        selectedGame?.let { game ->
                            Button(
                                onClick = { packageManager.getLaunchIntentForPackage(game.packageName)?.let { startActivity(it) } },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("ABRIR ${game.name}") }
                        }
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
