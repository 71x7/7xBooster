package com.sevenxseven.booster

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Game(val name: String, val packageName: String)

class MainActivity : ComponentActivity() {
    private val games = listOf(
        Game("Free Fire", "com.dts.freefireth"),
        Game("Free Fire MAX", "com.dts.freefiremax")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("profiles", MODE_PRIVATE)
        val installed = games.filter {
            try {
                packageManager.getPackageInfo(it.packageName, PackageManager.GET_ACTIVITIES)
                true
            } catch (_: Exception) { false }
        }

        setContent {
            var selected by remember { mutableStateOf(installed.firstOrNull()) }
            var touch by remember { mutableFloatStateOf(50f) }
            var response by remember { mutableFloatStateOf(50f) }
            var saved by remember { mutableStateOf(false) }

            LaunchedEffect(selected) {
                selected?.let {
                    touch = prefs.getFloat("${it.packageName}_touch", 50f)
                    response = prefs.getFloat("${it.packageName}_response", 50f)
                    saved = false
                }
            }

            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFB7C4D8),
                    background = Color(0xFF090B10),
                    surface = Color(0xFF151922)
                )
            ) {
                Surface(Modifier.fillMaxSize(), color = Color(0xFF090B10)) {
                    Column(Modifier.fillMaxSize().padding(20.dp)) {
                        Text("7xBooster", fontSize = 29.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Text("GAME PROFILES", color = Color(0xFF8D9AAF), fontSize = 11.sp, letterSpacing = 2.sp)
                        Spacer(Modifier.height(22.dp))
                        Text("Tus juegos", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))

                        if (installed.isEmpty()) {
                            Text("No se detectó Free Fire ni Free Fire MAX. Puedes instalar uno y volver a abrir 7xBooster.", color = Color.LightGray)
                        } else {
                            installed.forEach { game ->
                                Card(
                                    onClick = { selected = game },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selected == game) Color(0xFF263244) else Color(0xFF151922)
                                    )
                                ) {
                                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(game.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                                            Text("Perfil independiente", color = Color(0xFF9AA7B8), fontSize = 12.sp)
                                        }
                                        if (selected == game) Text("SELECCIONADO", color = Color(0xFFB7C4D8), fontSize = 10.sp)
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(22.dp))
                        Text("Ajustes del perfil", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Guarda tus valores de referencia para cada juego.", color = Color(0xFF9AA7B8), fontSize = 12.sp)
                        Spacer(Modifier.height(18.dp))

                        SettingSlider("Sensibilidad táctil (referencia)", touch) { touch = it; saved = false }
                        SettingSlider("Respuesta de pantalla (referencia)", response) { response = it; saved = false }

                        Button(
                            onClick = {
                                selected?.let {
                                    prefs.edit()
                                        .putFloat("${it.packageName}_touch", touch)
                                        .putFloat("${it.packageName}_response", response)
                                        .apply()
                                    saved = true
                                }
                            },
                            enabled = selected != null,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E8F0), contentColor = Color(0xFF10151D))
                        ) { Text("GUARDAR PERFIL", fontWeight = FontWeight.Bold) }

                        if (saved) Text("Perfil guardado en este dispositivo.", color = Color(0xFF9ED6AE), modifier = Modifier.padding(top = 8.dp))

                        Spacer(Modifier.weight(1f))
                        selected?.let { game ->
                            OutlinedButton(
                                onClick = {
                                    packageManager.getLaunchIntentForPackage(game.packageName)?.let { startActivity(it) }
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) { Text("ABRIR ${game.name}") }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Nota: Android no permite cambiar desde otra app la sensibilidad interna ni un botón concreto de un juego. Estos perfiles guardan referencias; no inyectan toques ni modifican el juego.",
                            color = Color(0xFF778397), fontSize = 11.sp, lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSlider(title: String, value: Float, onValue: (Float) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = Color(0xFFE4EAF2), fontSize = 13.sp)
            Text(value.toInt().toString(), color = Color(0xFFB7C4D8), fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = onValue, valueRange = 0f..100f)
    }
}
