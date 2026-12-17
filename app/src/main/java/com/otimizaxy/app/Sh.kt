
package com.otimizaxy.app

import rikka.shizuku.Shizuku

object Sh {

    fun run(cmd: String): String {
        return try {
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )

            method.isAccessible = true

            val process = method.invoke(
                null,
                arrayOf("sh", "-c", cmd),
                null,
                null
            ) as Process

            val output = process.inputStream.bufferedReader().readText()
            val error = process.errorStream.bufferedReader().readText()

            process.waitFor()

            (output + error).trim().ifEmpty { "OK" }

        } catch (e: Exception) {
            "Erro: ${e.message}"
        }
    }
}
