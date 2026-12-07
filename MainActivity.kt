package com.example.chessanalyzer

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.*
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var fenInput: EditText
    private lateinit var board: ChessBoardView
    private lateinit var status: TextView
    private lateinit var analyze: Button
    private lateinit var depthLabel: TextView
    private lateinit var engine: StockfishEngine

    private val startFen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        engine = StockfishEngine(this)
        buildScreen()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 24)
            setBackgroundColor(Color.rgb(248, 248, 246))
        }
        scroll.addView(root)
        setContentView(scroll)

        val title = TextView(this).apply {
            text = "♟ Chess Analyzer"
            textSize = 26f
            setTextColor(Color.rgb(25, 35, 45))
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 16)
        }
        root.addView(title)

        root.addView(TextView(this).apply {
            text = "Posisi papan (FEN)"
            textSize = 16f
            setTextColor(Color.BLACK)
        })

        fenInput = EditText(this).apply {
            setText(startFen)
            textSize = 14f
            setTextColor(Color.BLACK)
            setHintTextColor(Color.GRAY)
            setPadding(12, 12, 12, 12)
            setBackgroundColor(Color.WHITE)
            minLines = 2
            maxLines = 3
            gravity = Gravity.TOP
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
        }
        root.addView(fenInput, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 12 })

        board = ChessBoardView(this)
        root.addView(board, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            height = resources.displayMetrics.widthPixels - 36
            bottomMargin = 12
        })
        board.setFen(startFen)

        fenInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                board.setFen(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        val presets = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val startButton = Button(this).apply {
            text = "Posisi awal"
            setOnClickListener { fenInput.setText(startFen) }
        }
        val clearButton = Button(this).apply {
            text = "Contoh kosong"
            setOnClickListener {
                fenInput.setText("4k3/8/8/8/8/8/8/4K3 w - - 0 1")
            }
        }
        presets.addView(startButton, LinearLayout.LayoutParams(0, -2, 1f))
        presets.addView(clearButton, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(presets)

        depthLabel = TextView(this).apply {
            text = "Analisis maksimum: 2 thread · Hash 256 MB · MultiPV 3 · 20 detik"
            textSize = 12f
            setTextColor(Color.DKGRAY)
            setPadding(0, 8, 0, 8)
        }
        root.addView(depthLabel)

        analyze = Button(this).apply {
            text = "ANALISIS DENGAN STOCKFISH"
            textSize = 16f
            setOnClickListener { runAnalysis() }
        }
        root.addView(analyze, LinearLayout.LayoutParams(-1, -2))

        status = TextView(this).apply {
            text = "Masukkan posisi FEN, lalu tekan Analisis."
            textSize = 15f
            setTextColor(Color.rgb(25, 35, 45))
            setPadding(4, 16, 4, 12)
        }
        root.addView(status)
    }

    private fun runAnalysis() {
        val fen = fenInput.text.toString().trim()
        if (!looksLikeFen(fen)) {
            status.text = "FEN belum valid. Isi 6 bagian FEN: posisi, giliran, rokade, en passant, halfmove, fullmove."
            return
        }
        analyze.isEnabled = false
        status.text = "Stockfish sedang menganalisis..."
        worker.execute {
            val result = try {
                engine.analyze(fen, 20_000)
            } catch (e: Exception) {
                AnalysisResult(error = e.message ?: "Gagal menjalankan Stockfish.")
            }
            runOnUiThread {
                analyze.isEnabled = true
                status.text = result.toDisplayText()
            }
        }
    }

    private fun looksLikeFen(fen: String): Boolean {
        val parts = fen.split(Regex("\\s+"))
        return parts.size == 6 && parts[0].count { it == '/' } == 7 &&
            (parts[1] == "w" || parts[1] == "b")
    }

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }
}
