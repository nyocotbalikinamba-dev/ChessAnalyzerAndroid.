package com.example.chessanalyzer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.View

class ChessBoardView(context: Context) : View(context) {
    private val light = Color.rgb(238, 216, 181)
    private val dark = Color.rgb(181, 136, 99)
    private val squarePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val piecePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("serif", Typeface.NORMAL)
    }
    private var squares = Array(8) { CharArray(8) { ' ' } }

    fun setFen(fen: String) {
        val placement = fen.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
        val rows = placement.split("/")
        if (rows.size != 8) {
            squares = Array(8) { CharArray(8) { ' ' } }
            invalidate()
            return
        }
        val next = Array(8) { CharArray(8) { ' ' } }
        try {
            rows.forEachIndexed { r, row ->
                var c = 0
                row.forEach { ch ->
                    if (ch in '1'..'8') c += ch.digitToInt()
                    else if (c < 8) next[r][c++] = ch
                }
            }
            squares = next
        } catch (_: Exception) {
            squares = Array(8) { CharArray(8) { ' ' } }
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat()
        val cell = size / 8f
        val left = (width - size) / 2f
        val top = (height - size) / 2f
        val symbols = mapOf(
            'K' to "♔", 'Q' to "♕", 'R' to "♖", 'B' to "♗", 'N' to "♘", 'P' to "♙",
            'k' to "♚", 'q' to "♛", 'r' to "♜", 'b' to "♝", 'n' to "♞", 'p' to "♟"
        )
        for (r in 0..7) for (c in 0..7) {
            squarePaint.color = if ((r + c) % 2 == 0) light else dark
            val x = left + c * cell
            val y = top + r * cell
            canvas.drawRect(x, y, x + cell, y + cell, squarePaint)
            val piece = squares[r][c]
            if (piece != ' ') {
                piecePaint.textSize = cell * 0.72f
                piecePaint.color = if (piece.isUpperCase()) Color.WHITE else Color.rgb(25, 25, 25)
                canvas.drawText(symbols[piece] ?: "", x + cell / 2f, y + cell * 0.78f, piecePaint)
            }
        }
    }
}
