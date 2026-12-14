
package com.boomthaikeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View
import android.view.MotionEvent

class ThaiImeService : InputMethodService() {

    override fun onCreateInputView(): View = KedmaneeView()

    private inner class KedmaneeView : View(this@ThaiImeService) {

        private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF7F4FA.toInt()
        }

        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF241C2D.toInt()
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }

        private val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF8C6685.toInt()
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }

        private val specialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFDCC7E8.toInt()
        }

        private var shifted = false
        private var english = false

        private val rows = listOf(
            listOf("`","1","2","3","4","5","6","7","8","9","0","-","="),
            listOf("q","w","e","r","t","y","u","i","o","p","[","]","\\"),
            listOf("a","s","d","f","g","h","j","k","l",";","'"),
            listOf("z","x","c","v","b","n","m",",",".","/")
        )

        private val base = listOf(
            listOf("_","ๅ","/","-","ภ","ถ","ุ","ึ","ค","ต","จ","ข","ช"),
            listOf("ๆ","ไ","ำ","พ","ะ","ั","ี","ร","น","ย","บ","ล","ฃ"),
            listOf("ฟ","ห","ก","ด","เ","้","่","า","ส","ว","ง"),
            listOf("ผ","ป","แ","อ","ิ","ื","ท","ม","ใ","ฝ")
        )

        private val shiftedChars = listOf(
            listOf("%","+","๑","๒","๓","๔","ู","฿","๕","๖","๗","๘","๙"),
            listOf("๐","\"","ฎ","ฑ","ธ","ํ","๊","ณ","ฯ","ญ","ฐ",",","ฅ"),
            listOf("ฤ","ฆ","ฏ","โ","ฌ","็","๋","ษ","ศ","ซ","."),
            listOf("(",")","ฉ","ฮ","ฺ","์","?","ฒ","ฬ","ฦ")
        )

        private val roman = mapOf(
            "ก" to "k", "ข" to "kh", "ฃ" to "kh",
            "ค" to "kh", "ฅ" to "kh", "ฆ" to "kh",
            "ง" to "ng", "จ" to "ch", "ฉ" to "ch",
            "ช" to "ch", "ซ" to "s", "ฌ" to "ch",
            "ญ" to "y", "ฎ" to "d", "ฏ" to "t",
            "ฐ" to "th", "ฑ" to "th", "ฒ" to "th",
            "ณ" to "n", "ด" to "d", "ต" to "t",
            "ถ" to "th", "ท" to "th", "ธ" to "th",
            "น" to "n", "บ" to "b", "ป" to "p",
            "ผ" to "ph", "ฝ" to "f", "พ" to "ph",
            "ฟ" to "f", "ภ" to "ph", "ม" to "m",
            "ย" to "y", "ร" to "r", "ล" to "l",
            "ว" to "w", "ศ" to "s", "ษ" to "s",
            "ส" to "s", "ห" to "h", "ฬ" to "l",
            "อ" to "ʔ", "ฮ" to "h",
            "ะ" to "a", "ั" to "a", "า" to "aa",
            "ำ" to "am", "ิ" to "i", "ี" to "ii",
            "ึ" to "ue", "ื" to "uee", "ุ" to "u",
            "ู" to "uu", "เ" to "e", "แ" to "ae",
            "โ" to "o", "ใ" to "ai", "ไ" to "ai",
            "็" to "short", "่" to "tone",
            "้" to "tone", "๊" to "tone",
            "๋" to "tone", "ํ" to "n", "์" to "silent"
        )

        private fun dp(value: Float) =
            value * resources.displayMetrics.density

        override fun onMeasure(
            widthMeasureSpec: Int,
            heightMeasureSpec: Int
        ) {
            val width = MeasureSpec.getSize(widthMeasureSpec)
            val desiredHeight = dp(286f).toInt()

            setMeasuredDimension(
                width,
                resolveSize(desiredHeight, heightMeasureSpec)
            )
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            canvas.drawColor(0xFF211A2B.toInt())

            val pad = dp(4f)
            val rowH = (height - pad * 2) / 5.15f
            val keyGap = dp(5f)

            for (r in rows.indices) {
                val row = rows[r]

                val offset = when (r) {
                    1 -> dp(5f)
                    2 -> dp(15f)
                    3 -> dp(28f)
                    else -> 0f
                }

                val usable = width - pad * 2 - offset
                val keyWidth =
                    (usable - keyGap * (row.size - 1)) / row.size

                for (c in row.indices) {
                    val left = pad + offset + c * (keyWidth + keyGap)
                    val rect = RectF(
                        left,
                        pad + r * rowH,
                        left + keyWidth,
                        pad + r * rowH + rowH * 0.96f
                    )

                    canvas.drawRoundRect(
                        rect, dp(6f), dp(6f), keyPaint
                    )

                    val value = if (english) {
                        row[c]
                    } else if (shifted) {
                        shiftedChars[r][c]
                    } else {
                        base[r][c]
                    }

                    val label = if (english) "" else roman[value].orEmpty()

                    smallPaint.textSize = dp(9f)
                    textPaint.textSize =
                        dp(if (value.length > 1) 15f else 21f)

                    if (label.isNotEmpty()) {
                        canvas.drawText(
                            label,
                            rect.centerX(),
                            rect.top + dp(13f),
                            smallPaint
                        )
                    }

                    canvas.drawText(
                        value,
                        rect.centerX(),
                        rect.top + if (label.isNotEmpty()) dp(35f) else dp(29f),
                        textPaint
                    )
                }
            }

            val y = pad + 4 * rowH
            val h = height - y - pad

            drawSpecial(
                canvas,
                RectF(pad, y, pad + width * .17f, y + h),
                "⇧"
            )

            drawSpecial(
                canvas,
                RectF(pad + width * .18f, y, pad + width * .31f, y + h),
                "⌫"
            )

            drawSpecial(
                canvas,
                RectF(pad + width * .32f, y, pad + width * .48f, y + h),
                if (english) "EN" else "TH"
            )

            drawSpecial(
                canvas,
                RectF(pad + width * .49f, y, pad + width * .83f, y + h),
                "espaço"
            )

            drawSpecial(
                canvas,
                RectF(pad + width * .84f, y, width - pad, y + h),
                "↵"
            )
        }

        private fun drawSpecial(
            canvas: Canvas,
            rect: RectF,
            label: String
        ) {
            canvas.drawRoundRect(
                rect, dp(6f), dp(6f), specialPaint
            )

            textPaint.textSize =
                dp(if (label == "espaço") 12f else 17f)

            canvas.drawText(
                label,
                rect.centerX(),
                rect.centerY() + dp(6f),
                textPaint
            )
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (event.action != MotionEvent.ACTION_UP) return true

            val x = event.x
            val y = event.y
            val pad = dp(4f)
            val rowH = (height - pad * 2) / 5.15f

            if (y >= pad + 4 * rowH) {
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

            val r = ((y - pad) / rowH).toInt().coerceIn(0, 3)
            val row = rows[r]

            val offset = when (r) {
                1 -> dp(5f)
                2 -> dp(15f)
                3 -> dp(28f)
                else -> 0f
            }

            val usable = width - pad * 2 - offset
            val keyGap = dp(5f)
            val keyWidth =
                (usable - keyGap * (row.size - 1)) / row.size

            val column =
                ((x - pad - offset) / (keyWidth + keyGap)).toInt()

            if (column in row.indices) {
                val output = if (english) {
                    row[column]
                } else if (shifted) {
                    shiftedChars[r][column]
                } else {
                    base[r][column]
                }

                currentInputConnection?.commitText(output, 1)

                if (shifted) shifted = false

                invalidate()
            }

            return true
        }
    }
}
