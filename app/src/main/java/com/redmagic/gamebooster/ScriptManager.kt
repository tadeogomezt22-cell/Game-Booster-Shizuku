package com.redmagic.gamebooster

import android.content.Context
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import moe.shizuku.server.IShizukuService
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

class ScriptManager(private val context: Context) {

    data class CommandResult(
        val exitCode: Int,
        val output: String,
        val error: String
    ) {
        val isSuccess: Boolean get() = exitCode == 0
    }

    private val scriptsDir: File by lazy {
        File(context.filesDir, "scripts").apply {
            if (!exists()) mkdirs()
        }
    }

    fun ensureScriptsExtracted() {
        val assetManager = context.assets
        val scriptFiles = assetManager.list("scripts") ?: return
        for (fileName in scriptFiles) {
            val outFile = File(scriptsDir, fileName)
            assetManager.open("scripts/$fileName").use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            outFile.setExecutable(true)
        }
    }

    suspend fun runScript(scriptName: String, vararg args: String): CommandResult {
        ensureScriptsExtracted()
        val scriptFile = File(scriptsDir, scriptName)
        if (!scriptFile.exists()) {
            return CommandResult(-1, "", "Script no encontrado: $scriptName")
        }
        val scriptContent = scriptFile.readText()
        val escapedArgs = args.joinToString(" ") { "'${it.replace("'", "'\\''")}'" }
        return runShellCommand("sh -s -- $escapedArgs <<'EOF_SCRIPT'\n$scriptContent\nEOF_SCRIPT")
    }

    suspend fun runShellCommand(command: String): CommandResult = withContext(Dispatchers.IO) {
        try {
            val binder = Shizuku.getBinder()
                ?: return@withContext CommandResult(-1, "", "Servicio Shizuku no disponible")

            val service = IShizukuService.Stub.asInterface(binder)
            val process = service.newProcess(arrayOf("sh", "-c", command), null, null)

            val stdout = ParcelFileDescriptor.AutoCloseInputStream(process.inputStream).use { stream ->
                BufferedReader(InputStreamReader(stream)).readText()
            }
            val stderr = ParcelFileDescriptor.AutoCloseInputStream(process.errorStream).use { stream ->
                BufferedReader(InputStreamReader(stream)).readText()
            }
            val exitCode = process.waitFor()

            CommandResult(
                exitCode = exitCode,
                output = stdout.trim(),
                error = stderr.trim()
            )
        } catch (e: Exception) {
            CommandResult(-1, "", e.message ?: "Error desconocido ejecutando Shizuku")
        }
    }
}
