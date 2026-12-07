package com.example.chessanalyzer

import android.content.Context
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.concurrent.TimeUnit

data class AnalysisResult(
    val bestMove: String? = null,
    val lines: List<String> = emptyList(),
    val error: String? = null
) {
    fun toDisplayText(): String {
        if (error != null) return "ERROR\n$error\n\nPastikan file Stockfish ARM64 sudah dipasang sesuai README."
        if (bestMove == null) return "Stockfish tidak mengembalikan langkah. Periksa FEN dan file engine."
        return buildString {
            append("LANGKAH TERBAIK: $bestMove\n\n")
            append("Analisis:\n")
            if (lines.isEmpty()) append("Belum ada variasi yang terbaca.")
            else lines.forEachIndexed { i, line -> append("${i + 1}. $line\n") }
        }
    }
}

class StockfishEngine(private val context: Context) {
    private fun engineFile(): File {
        val assetPath = "stockfish/arm64-v8a/stockfish"
        val target = File(context.filesDir, "stockfish")
        if (!target.exists()) {
            context.assets.open(assetPath).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
            target.setExecutable(true, true)
        }
        if (!target.canExecute()) target.setExecutable(true, true)
        return target
    }

    fun analyze(fen: String, moveTimeMs: Int): AnalysisResult {
        val binary = engineFile()
        if (!binary.exists()) return AnalysisResult(error = "Binary Stockfish tidak ditemukan.")
        val process = ProcessBuilder(binary.absolutePath)
            .directory(context.filesDir)
            .redirectErrorStream(true)
            .start()
        val writer = OutputStreamWriter(process.outputStream)
        val reader = BufferedReader(InputStreamReader(process.inputStream))
        val output = mutableListOf<String>()

        fun send(command: String) {
            writer.write(command)
            writer.write("\n")
            writer.flush()
        }

        try {
            send("uci")
            waitForLine(reader, "uciok", 5_000)
            send("setoption name Threads value 2")
            send("setoption name Hash value 256")
            send("setoption name MultiPV value 3")
            send("isready")
            waitForLine(reader, "readyok", 5_000)
            send("position fen $fen")
            send("go movetime $moveTimeMs")
            val deadline = System.currentTimeMillis() + moveTimeMs + 8_000
            var best: String? = null
            while (System.currentTimeMillis() < deadline) {
                val line = reader.readLine() ?: break
                if (line.startsWith("info ") && line.contains(" pv ")) output.add(formatInfo(line))
                if (line.startsWith("bestmove ")) {
                    best = line.split(Regex("\\s+")).getOrNull(1)
                    break
                }
            }
            send("quit")
            process.waitFor(2, TimeUnit.SECONDS)
            return AnalysisResult(bestMove = best, lines = output.distinct().takeLast(3))
        } finally {
            try { process.destroyForcibly() } catch (_: Exception) {}
            try { reader.close() } catch (_: Exception) {}
            try { writer.close() } catch (_: Exception) {}
        }
    }

    private fun waitForLine(reader: BufferedReader, expected: String, timeoutMs: Long) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            val line = reader.readLine() ?: break
            if (line.trim() == expected) return
        }
        throw IllegalStateException("Waktu tunggu engine habis saat menunggu $expected.")
    }

    private fun formatInfo(line: String): String {
        val tokens = line.split(Regex("\\s+"))
        val depth = tokens.getOrNull(tokens.indexOf("depth") + 1) ?: "?"
        val scoreIndex = tokens.indexOf("score")
        val score = if (scoreIndex >= 0 && scoreIndex + 2 < tokens.size) {
            val type = tokens[scoreIndex + 1]
            val value = tokens[scoreIndex + 2]
            if (type == "cp") String.format("%.2f", value.toIntOrNull()?.div(100.0) ?: 0.0)
            else "mate $value"
        } else "?"
        val pvIndex = tokens.indexOf("pv")
        val pv = if (pvIndex >= 0) tokens.drop(pvIndex + 1).take(8).joinToString(" ") else ""
        return "Depth $depth · skor $score · $pv"
    }
}
