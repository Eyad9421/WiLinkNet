package com.wilink.net

import java.io.BufferedReader
import java.io.BufferedWriter
import java.util.concurrent.atomic.AtomicInteger

/** Single persistent su process. Never spawn su per command. */
class RootShell {
    private var proc: Process? = null
    private var out: BufferedWriter? = null
    private var reader: BufferedReader? = null
    private val id = AtomicInteger(0)

    fun hasRoot(): Boolean = runCatching {
        val p = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
        p.inputStream.bufferedReader().readText().contains("uid=0")
    }.getOrDefault(false)

    @Synchronized
    fun exec(cmd: String, timeoutMs: Long = 25_000): String? {
        if (proc?.isAlive != true) {
            proc = ProcessBuilder("su").redirectErrorStream(true).start()
            out = proc!!.outputStream.bufferedWriter()
            reader = proc!!.inputStream.bufferedReader()
        }
        val marker = "__E${id.incrementAndGet()}__"
        return runCatching {
            out!!.write("$cmd; echo $marker\n")
            out!!.flush()
            val sb = StringBuilder()
            val deadline = System.currentTimeMillis() + timeoutMs
            while (System.currentTimeMillis() < deadline) {
                if (reader!!.ready()) {
                    val line = reader!!.readLine() ?: break
                    if (line.trim() == marker) return sb.toString()
                    sb.appendLine(line)
                } else Thread.sleep(40)
            }
            sb.toString()
        }.getOrNull()
    }

    fun close() {
        runCatching { out?.write("exit\n"); out?.flush(); proc?.destroy() }
    }
}