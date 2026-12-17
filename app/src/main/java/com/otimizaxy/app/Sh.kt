package com.otimizaxy.app

import rikka.shizuku.Shizuku

object Sh {
    fun run(cmd: String): String {
        return try {
            val process = Shizuku.newProcess(
                arrayOf("sh", "-c", cmd),
                null,
                null
            )
            process.inputStream.bufferedReader().readText()
        } catch (e: Exception) {
            "Erro: ${e.message}"
        }
    }
}
