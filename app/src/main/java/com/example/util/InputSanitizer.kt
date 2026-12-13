package com.example.util

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * Guards Compose numeric/phone/DOB TextFields against duplicate character echoes caused by
 * soft/hardware IME double-commits or rapid browser-emulator touch/key forwarding.
 */
class NumericInputGuard(
    private val maxLength: Int,
    private val allowDateSeparators: Boolean = false,
    private val dedupeWindowMs: Long = 90L
) {
    private var lastAcceptedAtMs: Long = 0L
    private var lastInsertedChar: Char? = null
    private var lastInsertionIndex: Int = -1

    fun reset() {
        lastAcceptedAtMs = 0L
        lastInsertedChar = null
        lastInsertionIndex = -1
    }

    fun sanitize(
        previous: TextFieldValue,
        incoming: TextFieldValue,
        nowMs: Long = System.currentTimeMillis()
    ): TextFieldValue {
        val allowedPredicate: (Char) -> Boolean = { ch ->
            ch.isDigit() || (allowDateSeparators && (ch == '/' || ch == '-'))
        }

        val rawFiltered = buildString(incoming.text.length) {
            for (ch in incoming.text) {
                if (allowedPredicate(ch)) append(ch)
            }
        }.take(maxLength)

        val clampedSelection = TextRange(
            incoming.selection.start.coerceIn(0, rawFiltered.length),
            incoming.selection.end.coerceIn(0, rawFiltered.length)
        )

        if (rawFiltered == previous.text) {
            val safeComp = incoming.composition?.let { comp ->
                if (comp.start in 0..rawFiltered.length && comp.end in 0..rawFiltered.length) comp else null
            }
            return TextFieldValue(
                text = rawFiltered,
                selection = clampedSelection,
                composition = safeComp
            )
        }

        val prevText = previous.text

        // Deletion / backspace always passes through immediately
        if (rawFiltered.length < prevText.length) {
            reset()
            return TextFieldValue(text = rawFiltered, selection = clampedSelection)
        }

        // Compute common prefix & suffix to isolate exact inserted characters
        var prefix = 0
        val minLen = minOf(prevText.length, rawFiltered.length)
        while (prefix < minLen && prevText[prefix] == rawFiltered[prefix]) {
            prefix++
        }
        var suffix = 0
        while (
            suffix < (prevText.length - prefix) &&
            suffix < (rawFiltered.length - prefix) &&
            prevText[prevText.length - 1 - suffix] == rawFiltered[rawFiltered.length - 1 - suffix]
        ) {
            suffix++
        }

        val insertedLen = rawFiltered.length - prefix - suffix

        // Case 1: Atomic double-character insertion in a single IME/Key callback (e.g., "9" -> "988")
        if (insertedLen == 2 && (prefix + suffix) == prevText.length) {
            val first = rawFiltered[prefix]
            val second = rawFiltered[prefix + 1]
            if (first == second && first.isDigit()) {
                val collapsed = rawFiltered.removeRange(prefix + 1, prefix + 2)
                val adjustedCursor = (prefix + 1).coerceIn(0, collapsed.length)
                lastAcceptedAtMs = nowMs
                lastInsertedChar = first
                lastInsertionIndex = prefix
                return TextFieldValue(
                    text = collapsed,
                    selection = TextRange(adjustedCursor)
                )
            }
        }

        // Case 2: Rapid duplicate echo across two callbacks within dedupeWindowMs
        if (insertedLen == 1 && (prefix + suffix) == prevText.length) {
            val insertedChar = rawFiltered[prefix]
            val elapsed = nowMs - lastAcceptedAtMs
            if (
                insertedChar.isDigit() &&
                elapsed in 0 until dedupeWindowMs &&
                insertedChar == lastInsertedChar &&
                (prefix == lastInsertionIndex + 1 || prefix == lastInsertionIndex)
            ) {
                return previous.copy(composition = null)
            }
            lastAcceptedAtMs = nowMs
            lastInsertedChar = insertedChar
            lastInsertionIndex = prefix
            return TextFieldValue(text = rawFiltered, selection = clampedSelection)
        }

        // Case 3: Multi-digit paste or bulk replacement
        reset()
        return TextFieldValue(text = rawFiltered, selection = clampedSelection)
    }
}
