package com.redmagic.gamebooster

import android.content.Context
import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import moe.shizuku.server.IShizukuService
import rikka.shizuku.Shizuku

class ScriptManager(
    private val context: Context
) {

    companion object {

        private const val REQUEST_CODE = 4107

        @Volatile
        private var permissionRequested = false
    }

    fun hasPermission(): Boolean {

        return Shizuku.pingBinder() &&
            Shizuku.checkSelfPermission() ==
            PackageManager.PERMISSION_GRANTED
    }

    fun requestPermission() {

        if (!Shizuku.pingBinder()) {
            return
        }

        if (
            Shizuku.checkSelfPermission() !=
            PackageManager.PERMISSION_GRANTED &&
            !permissionRequested
        ) {

            permissionRequested = true

            Shizuku.requestPermission(REQUEST_CODE)
        }
    }

    suspend fun runScript(
        scriptName: String,
        vararg args: String
    ): Result<String> = withContext(Dispatchers.IO) {

        runCatching {

            require(
                scriptName.matches(
                    Regex("[a-zA-Z0-9_]+\\.sh")
                )
            ) {
                "Nombre de script no válido."
            }

            check(Shizuku.pingBinder()) {
                "Shizuku no está iniciado."
            }

            check(hasPermission()) {
                "Concede el permiso de Shizuku primero."
            }

            val script = context.assets
                .open("scripts/$scriptName")
                .bufferedReader()
                .use { it.readText() }

            val command = arrayOf(
                "sh",
                "-c",
                script,
                "sh",
                *args
            )

            val binder = checkNotNull(Shizuku.getBinder()) {
                "No se pudo obtener el Binder de Shizuku."
            }

            val service = checkNotNull(
                IShizukuService.Stub.asInterface(binder)
            ) {
                "No se pudo conectar con el servicio Shizuku."
            }

            val process = service.newProcess(
                command,
                null,
                null
            )

            val stdout = process.inputStream
                .bufferedReader()
                .use { it.readText() }

            val stderr = process.errorStream
                .bufferedReader()
                .use { it.readText() }

            val exitCode = process.waitFor()

            check(exitCode == 0) {

                stderr.ifBlank {
                    stdout
                }.ifBlank {
                    "El comando terminó con código $exitCode."
                }
            }

            stdout.ifBlank {
                "Acción completada."
            }
        }
    }
}
