
            if (y < pad + tabH + dp(5f)) {
                phraseMode = x >= pad + half + tabGap
                invalidate()
                return true
            }

            if (phraseMode && y < headerHeight) {
                val chipGap = dp(3f)
                val chipW =
                    (width - pad * 2 - chipGap * 3) / 4f

                val index =
                    ((x - pad) / (chipW + chipGap)).toInt()

                if (index in phrases.indices) {
                    currentInputConnection?.commitText(
                        phrases[index].thai,
                        1
                    )
                }

                return true
            }

            if (y >= height - bottomHeight) {
                val fraction = x / width

                when {
                    fraction < .18f -> shifted = !shifted
                    fraction < .32f ->
                        currentInputConnection?.deleteSurroundingText(1, 0)
                    fraction < .49f -> english = !english
                    fraction < .84f ->
                        currentInputConnection?.commitText(" ", 1)
                    else ->
                        currentInputConnection?.commitText("\n", 1)
                }

                invalidate()
                return true
            }

            val keyboardTop = headerHeight
            val keyboardBottom = height - bottomHeight - pad
            val rowH = (keyboardBottom - keyboardTop) / 4f

            val r = ((y - keyboardTop) / rowH)
                .toInt()
                .coerceIn(0, 3)

            val row = rows[r]

            val offset = when (r) {
                1 -> dp(5f)
                2 -> dp(15f)
                3 -> dp(28f)
                else -> 0f
            }

            val keyGap = dp(4f)
            val usable = width - pad * 2 - offset
            val keyWidth =
                (usable - keyGap * (row.size - 1)) / row.size

            val column =
                ((x - pad - offset) / (keyWidth + keyGap)).toInt()

            if (column in row.indices) {
                val output =
                    if (english) row[column]
                    else if (shifted) shiftedChars[r][column]
                    else base[r][column]

                if (!english) {
                    selectedCharacter = output
                }

                currentInputConnection?.commitText(output, 1)

                if (shifted) shifted = false

                invalidate()
            }

            return true
        }
    }
}
