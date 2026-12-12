package com.example.util

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.security.MessageDigest

/**
 * Generates a deterministic 25x25 2D verification QR-style bit matrix with finder patterns
 * and SHA-256 derived payload encoding for certificate verification URLs and IDs.
 */
object QrCodeGenerator {

    private const val GRID_SIZE = 25

    fun generateMatrix(payload: String): Array<BooleanArray> {
        val grid = Array(GRID_SIZE) { BooleanArray(GRID_SIZE) }
        val reserved = Array(GRID_SIZE) { BooleanArray(GRID_SIZE) }

        fun placeFinder(startR: Int, startC: Int) {
            for (r in -1..7) {
                for (c in -1..7) {
                    val rr = startR + r
                    val cc = startC + c
                    if (rr !in 0 until GRID_SIZE || cc !in 0 until GRID_SIZE) continue
                    reserved[rr][cc] = true
                    val inBox = r in 0..6 && c in 0..6
                    val isDark = inBox && (
                        r == 0 || r == 6 || c == 0 || c == 6 ||
                            (r in 2..4 && c in 2..4)
                        )
                    grid[rr][cc] = isDark
                }
            }
        }

        placeFinder(0, 0)
        placeFinder(0, GRID_SIZE - 7)
        placeFinder(GRID_SIZE - 7, 0)

        // Timing strips
        for (i in 8 until GRID_SIZE - 8) {
            reserved[6][i] = true
            grid[6][i] = i % 2 == 0
            reserved[i][6] = true
            grid[i][6] = i % 2 == 0
        }

        // Small alignment square at bottom-right
        val alignCenter = GRID_SIZE - 7
        for (r in alignCenter - 2..alignCenter + 2) {
            for (c in alignCenter - 2..alignCenter + 2) {
                reserved[r][c] = true
                val dr = kotlin.math.abs(r - alignCenter)
                val dc = kotlin.math.abs(c - alignCenter)
                grid[r][c] = (dr == 2 || dc == 2 || (dr == 0 && dc == 0))
            }
        }

        // Deterministic payload stream using SHA-256 chaining + payload bytes
        val digest = MessageDigest.getInstance("SHA-256")
        val rawBytes = payload.toByteArray(Charsets.UTF_8)
        val stream = ByteArray(128)
        var seed = digest.digest(rawBytes)
        var offset = 0
        while (offset < stream.size) {
            val copyLen = minOf(seed.size, stream.size - offset)
            System.arraycopy(seed, 0, stream, offset, copyLen)
            offset += copyLen
            seed = digest.digest(seed + rawBytes)
        }

        var bitIndex = 0
        for (r in 0 until GRID_SIZE) {
            for (c in 0 until GRID_SIZE) {
                if (!reserved[r][c]) {
                    val byteVal = stream[(bitIndex / 8) % stream.size].toInt() and 0xFF
                    val bit = (byteVal shr (7 - (bitIndex % 8))) and 1
                    grid[r][c] = bit == 1
                    bitIndex++
                }
            }
        }

        return grid
    }

    fun drawVerificationMatrix(
        canvas: android.graphics.Canvas,
        left: Float,
        top: Float,
        boxSize: Float,
        payload: String
    ) {
        val matrix = generateMatrix(payload)
        val bgPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            style = android.graphics.Paint.Style.FILL
        }
        val borderPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.rgb(7, 29, 78)
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        val darkPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.rgb(7, 29, 78)
            style = android.graphics.Paint.Style.FILL
        }

        canvas.drawRect(left, top, left + boxSize, top + boxSize, bgPaint)
        canvas.drawRect(left, top, left + boxSize, top + boxSize, borderPaint)

        val quiet = boxSize * 0.08f
        val cell = (boxSize - quiet * 2f) / GRID_SIZE.toFloat()
        for (r in 0 until GRID_SIZE) {
            for (c in 0 until GRID_SIZE) {
                if (matrix[r][c]) {
                    val x = left + quiet + c * cell
                    val y = top + quiet + r * cell
                    canvas.drawRect(x, y, x + cell + 0.35f, y + cell + 0.35f, darkPaint)
                }
            }
        }
    }
}

@Composable
fun CertificateQrCode(
    payload: String,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val matrix = remember(payload) { QrCodeGenerator.generateMatrix(payload) }
    Box(
        modifier = modifier
            .size(size)
            .background(Color.White)
            .border(1.dp, Color(0xFF071D4E))
            .padding(4.dp)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val grid = matrix.size
            val cellW = this.size.width / grid
            val cellH = this.size.height / grid
            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    if (matrix[r][c]) {
                        drawRect(
                            color = Color(0xFF071D4E),
                            topLeft = Offset(c * cellW, r * cellH),
                            size = Size(cellW + 0.5f, cellH + 0.5f)
                        )
                    }
                }
            }
        }
    }
}
