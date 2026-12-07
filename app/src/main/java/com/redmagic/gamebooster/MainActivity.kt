package com.redmagic.gamebooster

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

private val Bg = Color(0xFF101014)
private val Card = Color(0xFF1C1C24)
private val Accent = Color(0xFFB56CFF)

class MainActivity : ComponentActivity() {
    private lateinit var scripts: ScriptManager
    private lateinit var scanner: GameScannerRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        scripts = ScriptManager(this)
        scanner = GameScannerRepository(this)
        setContent { GameBoosterApp() }
    }

    @Composable
    private fun GameBoosterApp() {
        var games by remember { mutableStateOf(emptyList<GameInfo>()) }
        var selected by remember { mutableStateOf<GameInfo?>(null) }
        var status by remember { mutableStateOf("Conecta Shizuku para habilitar las acciones avanzadas.") }
        var tab by remember { mutableStateOf(0) }
        var output by remember { mutableStateOf("") }
        var width by remember { mutableStateOf("1080") }
        var height by remember { mutableStateOf("2400") }
        val overlayPermission = rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { }
        val refreshGames: () -> Unit = {
            lifecycleScope.launch { games = scanner.scanGames() }
        }
        LaunchedEffect(Unit) { refreshGames() }

        MaterialTheme(colorScheme = darkColorScheme(
            primary = Accent, background = Bg, surface = Card,
            onBackground = Color.White, onSurface = Color.White
        )) {
            Scaffold(containerColor = Bg, bottomBar = {
                NavigationBar(containerColor = Card) {
                    listOf("Juegos", "Shizuku", "Panel", "Herramientas").forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = { tab = index },
                            icon = {
                                Icon(
                                    when (index) {
                                        0 -> Icons.Default.SportsEsports
                                        1 -> Icons.Default.Security
                                        2 -> Icons.Default.Dashboard
                                        else -> Icons.Default.Tune
                                    }, contentDescription = label
                                )
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }) { padding ->
                Column(
                    Modifier.fillMaxSize().padding(padding).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("GAME BOOSTER", color = Accent, style = MaterialTheme.typography.labelMedium)
                            Text("Control Center", color = Color.White, style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold)
                        }
                        Surface(color = Card, shape = RoundedCornerShape(14.dp)) {
                            Text(if (scripts.hasPermission()) "Shizuku ✓" else "Shizuku •", modifier = Modifier.padding(10.dp),
                                color = if (scripts.hasPermission()) Color(0xFF78D99A) else Color.LightGray)
                        }
                    }
                    when (tab) {
                        0 -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Biblioteca de juegos", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                                IconButton(onClick = refreshGames) { Icon(Icons.Default.Refresh, "Actualizar") }
                            }
                            Text("Selecciona un juego para ver sus opciones.", color = Color.LightGray)
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                items(games) { game ->
                                    Surface(
                                        color = if (selected == game) Color(0xFF352344) else Card,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth().clickable { selected = game }
                                    ) {
                                        Column(Modifier.padding(15.dp)) {
                                            Text(game.label, fontWeight = FontWeight.SemiBold)
                                            Text(game.packageName, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                            selected?.let { game ->
                                Text("Seleccionado: ${game.label}", color = Accent)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { runAction("compile_game_aot.sh", game.packageName) { output = it } { output = it } }) { Text("Optimizar AOT") }
                                    OutlinedButton(onClick = { runAction("detect_graphics_driver.sh", game.packageName) { output = it } { output = it } }) { Text("Driver") }
                                }
                            }
                        }
                        1 -> {
                            Text("Guía móvil de Shizuku", style = MaterialTheme.typography.titleLarge)
                            InfoCard("1. Instala Shizuku desde su fuente oficial y ábrelo.")
                            InfoCard("2. Inicia el servicio mediante depuración inalámbrica o conexión ADB desde un ordenador.")
                            InfoCard("3. Regresa aquí y concede el permiso cuando Shizuku lo solicite.")
                            InfoCard("4. El permiso puede perderse al reiniciar el teléfono; vuelve a iniciar Shizuku.")
                            Button(onClick = { scripts.requestPermission(); status = if (scripts.hasPermission()) "Permiso concedido." else "Solicitud enviada o Shizuku aún no está iniciado." }) {
                                Text("Solicitar permiso Shizuku")
                            }
                            Text(status, color = Color.LightGray)
                        }
                        2 -> {
                            Text("Panel flotante", style = MaterialTheme.typography.titleLarge)
                            InfoCard("Activa la burbuja sobre otras aplicaciones. El panel es independiente de la biblioteca.")
                            Button(onClick = {
                                if (!Settings.canDrawOverlays(this@MainActivity)) {
                                    overlayPermission.launch(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:$packageName")))
                                } else {
                                    startForegroundService(Intent(this@MainActivity, OverlayService::class.java))
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Activar panel flotante") }
                            OutlinedButton(onClick = {
                                stopService(Intent(this@MainActivity, OverlayService::class.java))
                            }, modifier = Modifier.fillMaxWidth()) { Text("Detener panel") }
                            Text("El servicio muestra un panel compacto y una notificación persistente.", color = Color.LightGray)
                        }
                        else -> {
                            Text("Herramientas", style = MaterialTheme.typography.titleLarge)
                            Text("Resolución y pantalla", color = Accent)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(width, { width = it.filter(Char::isDigit) }, label = { Text("Ancho") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(height, { height = it.filter(Char::isDigit) }, label = { Text("Alto") }, modifier = Modifier.weight(1f))
                            }
                            Button(onClick = { runAction("apply_resolution.sh", width, height) { output = it } { output = it } }, modifier = Modifier.fillMaxWidth()) {
                                Text("Aplicar resolución")
                            }
                            OutlinedButton(onClick = { runAction("reset_resolution.sh") { output = it } { output = it } }, modifier = Modifier.fillMaxWidth()) {
                                Text("Restaurar resolución/DPI")
                            }
                            OutlinedButton(onClick = { runAction("get_display_info.sh") { output = it } { output = it } }, modifier = Modifier.fillMaxWidth()) {
                                Text("Consultar pantalla")
                            }
                            Divider(color = Color.DarkGray)
                            Text("Rendimiento", color = Accent)
                            Button(onClick = { runAction("trim_background_memory.sh") { output = it } { output = it } }, modifier = Modifier.fillMaxWidth()) {
                                Text("Solicitar liberación de memoria")
                            }
                            OutlinedButton(onClick = { runAction("get_foreground_app.sh") { output = it } { output = it } }, modifier = Modifier.fillMaxWidth()) {
                                Text("Detectar app en primer plano")
                            }
                            OutlinedButton(onClick = {
                                val game = selected
                                if (game != null) runAction("apply_graphics_driver.sh", game.packageName, "game") { output = it } { output = it }
                                else output = "Selecciona un juego en la pestaña Biblioteca."
                            }, modifier = Modifier.fillMaxWidth()) { Text("Preferir driver de juego seleccionado") }
                        }
                    }
                    if (output.isNotBlank()) {
                        Surface(color = Card, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(output, modifier = Modifier.padding(12.dp), color = Color(0xFFD7D1E0))
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun InfoCard(message: String) {
        Surface(color = Card, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Text(message, modifier = Modifier.padding(14.dp), color = Color.White)
        }
    }

    private fun runAction(script: String, vararg args: String, onResult: (String) -> Unit) {
        lifecycleScope.launch {
            val result = scripts.runScript(script, *args)
            onResult(result.fold(
                onSuccess = { it },
                onFailure = { "Error: ${it.message ?: "No se pudo ejecutar la acción."}" }
            ))
        }
    }
}
