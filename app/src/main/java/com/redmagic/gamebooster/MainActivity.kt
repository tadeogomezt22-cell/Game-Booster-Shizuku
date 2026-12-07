
package com.redmagic.gamebooster

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku

private val Bg = Color(0xFF101014)
private val Card = Color(0xFF1C1C24)
private val Accent = Color(0xFFB56CFF)

class MainActivity : ComponentActivity() {

    private lateinit var scripts: ScriptManager
    private lateinit var scanner: GameScannerRepository

    companion object {
        private const val SHIZUKU_PERMISSION_CODE = 1001
    }

    private fun hasShizukuPermission(): Boolean {
        return Shizuku.pingBinder() &&
            Shizuku.checkSelfPermission() ==
            PackageManager.PERMISSION_GRANTED
    }

    private fun requestShizukuPermission() {
        if (!Shizuku.pingBinder()) {
            return
        }

        if (
            Shizuku.checkSelfPermission() !=
            PackageManager.PERMISSION_GRANTED
        ) {
            Shizuku.requestPermission(SHIZUKU_PERMISSION_CODE)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        scripts = ScriptManager(this)
        scanner = GameScannerRepository(this)

        setContent {
            GameBoosterApp()
        }
    }

    @Composable
    private fun GameBoosterApp() {

        var games by remember {
            mutableStateOf(emptyList<GameInfo>())
        }

        var selected by remember {
            mutableStateOf<GameInfo?>(null)
        }

        var status by remember {
            mutableStateOf("")
        }

        var output by remember {
            mutableStateOf("")
        }

        var tab by remember {
            mutableIntStateOf(0)
        }

        var width by remember {
            mutableStateOf("1080")
        }

        var height by remember {
            mutableStateOf("2400")
        }

        val overlayPermissionLauncher =
            rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) {
                status = if (
                    Settings.canDrawOverlays(this@MainActivity)
                ) {
                    "Permiso de superposición concedido."
                } else {
                    "El permiso de superposición sigue desactivado."
                }
            }

        LaunchedEffect(Unit) {
            refreshGames { result ->
                games = result
            }
        }

        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = Accent,
                background = Bg,
                surface = Card,
                onBackground = Color.White,
                onSurface = Color.White
            )
        ) {

            Scaffold(
                containerColor = Bg,

                bottomBar = {
                    NavigationBar(
                        containerColor = Card
                    ) {

                        val labels = listOf(
                            "Juegos",
                            "Shizuku",
                            "Panel",
                            "Herramientas"
                        )

                        val icons = listOf(
                            Icons.Default.SportsEsports,
                            Icons.Default.Security,
                            Icons.Default.Dashboard,
                            Icons.Default.Tune
                        )

                        labels.forEachIndexed { index, label ->

                            NavigationBarItem(
                                selected = tab == index,

                                onClick = {
                                    tab = index
                                },

                                icon = {
                                    Icon(
                                        imageVector = icons[index],
                                        contentDescription = label
                                    )
                                },

                                label = {
                                    Text(label)
                                }
                            )
                        }
                    }
                }

            ) { padding ->

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(18.dp),

                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    // ENCABEZADO

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = "GAME BOOSTER",
                                color = Accent,
                                style = MaterialTheme.typography.labelMedium
                            )

                            Text(
                                text = "Control Center",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            color = Card,
                            shape = RoundedCornerShape(14.dp)
                        ) {

                            Text(
                                text = if (hasShizukuPermission()) {
                                    "Shizuku ✓"
                                } else {
                                    "Shizuku •"
                                },

                                modifier = Modifier.padding(10.dp),

                                color = if (hasShizukuPermission()) {
                                    Color(0xFF78D99A)
                                } else {
                                    Color.LightGray
                                }
                            )
                        }
                    }

                    when (tab) {

                        // BIBLIOTECA DE JUEGOS

                        0 -> {

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    text = "Biblioteca de juegos",
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleLarge
                                )

                                IconButton(
                                    onClick = {
                                        refreshGames { result ->
                                            games = result
                                        }
                                    }
                                ) {

                                    Icon(
                                        Icons.Default.Refresh,
                                        contentDescription = "Actualizar"
                                    )
                                }
                            }

                            Text(
                                text = "Selecciona un juego para ver sus opciones.",
                                color = Color.LightGray
                            )

                            LazyColumn(
                                modifier = Modifier.weight(1f, fill = false),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {

                                items(
                                    items = games,
                                    key = { it.packageName }
                                ) { game ->

                                    Surface(
                                        color = if (selected == game) {
                                            Color(0xFF352344)
                                        } else {
                                            Card
                                        },

                                        shape = RoundedCornerShape(16.dp),

                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selected = game
                                            }
                                    ) {

                                        Column(
                                            modifier = Modifier.padding(15.dp)
                                        ) {

                                            Text(
                                                text = game.label,
                                                fontWeight = FontWeight.SemiBold
                                            )

                                            Text(
                                                text = game.packageName,
                                                color = Color.LightGray,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }

                            selected?.let { game ->

                                Text(
                                    text = "Seleccionado: ${game.label}",
                                    color = Accent
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {

                                    Button(
                                        onClick = {
                                            runAction(
                                                script = "compile_game_aot.sh",
                                                args = listOf(game.packageName)
                                            ) { result ->
                                                output = result
                                            }
                                        }
                                    ) {
                                        Text("Optimizar AOT")
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            runAction(
                                                script = "detect_graphics_driver.sh",
                                                args = listOf(game.packageName)
                                            ) { result ->
                                                output = result
                                            }
                                        }
                                    ) {
                                        Text("Driver")
                                    }
                                }
                            }
                        }

                        // SHIZUKU

                        1 -> {

                            Text(
                                text = "Guía móvil de Shizuku",
                                style = MaterialTheme.typography.titleLarge
                            )

                            InfoCard(
                                "1. Instala Shizuku desde su fuente oficial y ábrelo."
                            )

                            InfoCard(
                                "2. Inicia el servicio mediante depuración inalámbrica o ADB."
                            )

                            InfoCard(
                                "3. Regresa aquí y concede el permiso cuando Shizuku lo solicite."
                            )

                            InfoCard(
                                "4. Si reinicias el teléfono, puede ser necesario iniciar Shizuku nuevamente."
                            )

                            Button(
                                onClick = {

                                    requestShizukuPermission()

                                    status = when {
                                        !Shizuku.pingBinder() ->
                                            "Shizuku no está iniciado."

                                        hasShizukuPermission() ->
                                            "Permiso concedido."

                                        else ->
                                            "Solicitud de permiso enviada."
                                    }
                                }
                            ) {
                                Text("Solicitar permiso Shizuku")
                            }

                            Text(
                                text = status,
                                color = Color.LightGray
                            )
                        }

                        // PANEL FLOTANTE

                        2 -> {

                            Text(
                                text = "Panel flotante",
                                style = MaterialTheme.typography.titleLarge
                            )

                            InfoCard(
                                "Activa el permiso para mostrar la burbuja sobre otras aplicaciones."
                            )

                            Button(
                                onClick = {

                                    if (
                                        !Settings.canDrawOverlays(
                                            this@MainActivity
                                        )
                                    ) {

                                        val intent = Intent(
                                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                            Uri.parse("package:$packageName")
                                        )

                                        overlayPermissionLauncher.launch(intent)

                                    } else {

                                        val serviceIntent = Intent(
                                            this@MainActivity,
                                            OverlayService::class.java
                                        )

                                        if (
                                            android.os.Build.VERSION.SDK_INT >= 26
                                        ) {
                                            startForegroundService(serviceIntent)
                                        } else {
                                            startService(serviceIntent)
                                        }

                                        status = "Panel flotante iniciado."
                                    }
                                },

                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Activar panel flotante")
                            }

                            OutlinedButton(
                                onClick = {

                                    stopService(
                                        Intent(
                                            this@MainActivity,
                                            OverlayService::class.java
                                        )
                                    )

                                    status = "Panel detenido."
                                },

                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Detener panel")
                            }

                            Text(
                                text = status,
                                color = Color.LightGray
                            )
                        }

                        // HERRAMIENTAS

                        else -> {

                            Text(
                                text = "Herramientas",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text(
                                text = "Resolución y pantalla",
                                color = Accent
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {

                                OutlinedTextField(
                                    value = width,
                                    onValueChange = {
                                        width = it.filter(Char::isDigit)
                                    },
                                    label = {
                                        Text("Ancho")
                                    },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = height,
                                    onValueChange = {
                                        height = it.filter(Char::isDigit)
                                    },
                                    label = {
                                        Text("Alto")
                                    },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }

                            Button(
                                onClick = {
                                    runAction(
                                        script = "apply_resolution.sh",
                                        args = listOf(width, height)
                                    ) { result ->
                                        output = result
                                    }
                                },

                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Aplicar resolución")
                            }

                            OutlinedButton(
                                onClick = {
                                    runAction(
                                        script = "reset_resolution.sh"
                                    ) { result ->
                                        output = result
                                    }
                                },

                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Restaurar resolución/DPI")
                            }

                            OutlinedButton(
                                onClick = {
                                    runAction(
                                        script = "get_display_info.sh"
                                    ) { result ->
                                        output = result
                                    }
                                },

                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Consultar pantalla")
                            }

                            HorizontalDivider(
                                color = Color.DarkGray
                            )

                            Text(
                                text = "Rendimiento",
                                color = Accent
                            )

                            Button(
                                onClick = {
                                    runAction(
                                        script = "trim_background_memory.sh"
                                    ) { result ->
                                        output = result
                                    }
                                },

                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Solicitar liberación de memoria")
                            }

                            OutlinedButton(
                                onClick = {
                                    runAction(
                                        script = "get_foreground_app.sh"
                                    ) { result ->
                                        output = result
                                    }
                                },

                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Detectar app en primer plano")
                            }

                            OutlinedButton(
                                onClick = {

                                    val game = selected

                                    if (game != null) {

                                        runAction(
                                            script = "apply_graphics_driver.sh",
                                            args = listOf(
                                                game.packageName,
                                                "game"
                                            )
                                        ) { result ->
                                            output = result
                                        }

                                    } else {

                                        output = "Selecciona un juego en la pestaña Biblioteca."
                                    }
                                },

                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Preferir driver de juego seleccionado")
                            }
                        }
                    }

                    // RESULTADO DE LAS OPERACIONES

                    if (output.isNotBlank()) {

                        Surface(
                            color = Card,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text = output,
                                modifier = Modifier.padding(12.dp),
                                color = Color(0xFFD7D1E0)
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun InfoCard(message: String) {

        Surface(
            color = Card,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                text = message,
                modifier = Modifier.padding(14.dp),
                color = Color.White
            )
        }
    }

    private fun refreshGames(
        onResult: (List<GameInfo>) -> Unit
    ) {

        lifecycleScope.launch {

            runCatching {
                scanner.scanGames()
            }.onSuccess { result ->

                onResult(result)

            }.onFailure { error ->

                Log.e(
                    "GameBooster",
                    "Error al escanear juegos",
                    error
                )
            }
        }
    }

    private fun runAction(
        script: String,
        args: List<String> = emptyList(),
        onResult: (String) -> Unit
    ) {

        lifecycleScope.launch {

            try {

                val result = scripts.runScript(
                    script,
                    *args.toTypedArray()
                )

                onResult(
                    if (result.isSuccess) {
                        result.output
                    } else {
                        result.error.ifBlank {
                            "No se pudo ejecutar la acción."
                        }
                    }
                )

            } catch (error: Exception) {

                onResult(
                    "Error: ${error.message ?: "Error desconocido."}"
                )
            }
        }
    }
}
