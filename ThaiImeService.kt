package com.boomthaikeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View
import android.view.MotionEvent
import android.view.inputmethod.EditorInfo
import kotlin.math.min

class ThaiImeService : InputMethodService() {
    override fun onCreateInputView(): View = KedmaneeView()

    private inner class KedmaneeView : View(this@ThaiImeService) {
        private val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF211A2B.toInt() }
        private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF7F4FA.toInt() }
        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF241C2D.toInt(); typeface = Typeface.create("sans-serif", Typeface.NORMAL); textAlign = Paint.Align.CENTER }
        private val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF8C6685.toInt(); typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL); textAlign = Paint.Align.CENTER }
        private val specialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFDCC7E8.toInt() }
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
        private val consonantClass = mapOf(
            "ก" to "กลาง", "จ" to "กลาง", "ฎ" to "กลาง", "ฏ" to "กลาง", "ด" to "กลาง", "ต" to "กลาง", "บ" to "กลาง", "ป" to "กลาง", "อ" to "กลาง",
            "ข" to "สูง", "ฃ" to "สูง", "ฉ" to "สูง", "ฐ" to "สูง", "ถ" to "สูง", "ผ" to "สูง", "ฝ" to "สูง", "ศ" to "สูง", "ษ" to "สูง", "ส" to "สูง", "ห" to "สูง",
            "ค" to "ต่ำ", "ฅ" to "ต่ำ", "ฆ" to "ต่ำ", "ง" to "ต่ำ", "ช" to "ต่ำ", "ซ" to "ต่ำ", "ฌ" to "ต่ำ", "ญ" to "ต่ำ", "ฑ" to "ต่ำ", "ฒ" to "ต่ำ", "ณ" to "ต่ำ", "ท" to "ต่ำ", "ธ" to "ต่ำ", "น" to "ต่ำ", "พ" to "ต่ำ", "ฟ" to "ต่ำ", "ภ" to "ต่ำ", "ม" to "ต่ำ", "ย" to "ต่ำ", "ร" to "ต่ำ", "ล" to "ต่ำ", "ว" to "ต่ำ", "ฬ" to "ต่ำ", "ฮ" to "ต่ำ"
        )
        private val roman = mapOf(
            "ก" to "k", "ข" to "kh", "ฃ" to "kh", "ค" to "kh", "ฅ" to "kh", "ฆ" to "kh", "ง" to "ng",
            "จ" to "ch", "ฉ" to "ch", "ช" to "ch", "ซ" to "s", "ฌ" to "ch", "ญ" to "y",
            "ฎ" to "d", "ฏ" to "t", "ฐ" to "th", "ฑ" to "th", "ฒ" to "th", "ณ" to "n",
            "ด" to "d", "ต" to "t", "ถ" to "th", "ท" to "th", "ธ" to "th", "น" to "n",
            "บ" to "b", "ป" to "p", "ผ" to "ph", "ฝ" to "f", "พ" to "ph", "ฟ" to "f", "ภ" to "ph", "ม" to "m",
            "ย" to "y", "ร" to "r", "ล" to "l", "ว" to "w", "ศ" to "s", "ษ" to "s", "ส" to "s", "ห" to "h", "ฬ" to "l", "อ" to "ʔ", "ฮ" to "h",
            "ะ" to "a", "ั" to "a", "า" to "aa", "ำ" to "am", "ิ" to "i", "ี" to "ii", "ึ" to "ue", "ื" to "uee", "ุ" to "u", "ู" to "uu", "เ" to "e", "แ" to "ae", "โ" to "o", "ใ" to "ai", "ไ" to "ai", "็" to "short", "่" to "tone", "้" to "tone", "๊" to "tone", "๋" to "tone", "ํ" to "n", "์" to "silent"
        )
        private var rowRects = mutableListOf<List<RectF>>()
        private val gap = 5f
        private fun dp(v: Float) = v * resources.displayMetrics.density

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val w = MeasureSpec.getSize(widthMeasureSpec)
            val desired = dp(286f).toInt()
            setMeasuredDimension(w, resolveSize(desired, heightMeasureSpec))
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            canvas.drawColor(0xFF211A2B.toInt())
            rowRects.clear()
            val pad = dp(4f)
            val rowH = (height - pad * 2) / 5.15f
            val topH = rowH * 0.96f
            val keyGap = dp(gap)
            val allRows = rows
            for (r in allRows.indices) {
                val row = allRows[r]
                val offset = when (r) { 1 -> dp(5f); 2 -> dp(15f); 3 -> dp(28f); else -> 0f }
                val usable = width - pad * 2 - offset
                val kw = (usable - keyGap * (row.size - 1)) / row.size
                val y = pad + r * rowH
                val rects = mutableListOf<RectF>()
                for (c in row.indices) {
                    val rect = RectF(pad + offset + c * (kw + keyGap), y, pad + offset + c * (kw + keyGap) + kw, y + topH)
                    rects.add(rect)
                    canvas.drawRoundRect(rect, dp(6f), dp(6f), keyPaint)
                    val value = if (english) row[c] else if (shifted) shiftedChars[r][c] else base[r][c]
                    val label = if (english) "" else roman[value].orEmpty()
                    smallPaint.textSize = dp(9f)
                    textPaint.textSize = dp(if (value.length > 1) 15f else 21f)
                    if (label.isNotEmpty()) {
                        smallPaint.color = when (consonantClass[value]) {
                            "alta" -> 0xFF8B5CF6.toInt()
                            "média" -> 0xFF2563EB.toInt()
                            "baixa" -> 0xFFDB2777.toInt()
                            "สูง" -> 0xFF8B5CF6.toInt()
                            "กลาง" -> 0xFF2563EB.toInt()
                            "ต่ำ" -> 0xFFDB2777.toInt()
                            else -> 0xFF8C6685.toInt()
                        }
                        canvas.drawText(label, rect.centerX(), rect.top + dp(13f), smallPaint)
                    }
                    canvas.drawText(value, rect.centerX(), rect.top + (if (label.isNotEmpty()) dp(35f) else dp(29f)), textPaint)
                }
                rowRects.add(rects)
            }
            val y = pad + 4 * rowH
            val h = height - y - pad
            drawSpecial(canvas, RectF(pad, y, pad + width * .17f, y + h), if (shifted) "⇧" else "⇧", "shift")
            drawSpecial(canvas, RectF(pad + width * .18f, y, pad + width * .31f, y + h), "⌫", "delete")
            drawSpecial(canvas, RectF(pad + width * .32f, y, pad + width * .48f, y + h), if (english) "EN" else "TH", "mode")
            drawSpecial(canvas, RectF(pad + width * .49f, y, pad + width * .83f, y + h), "espaço", "space")
            drawSpecial(canvas, RectF(pad + width * .84f, y, width - pad, y + h), "↵", "enter")
        }

        private fun drawSpecial(canvas: Canvas, rect: RectF, label: String, tag: String) {
            canvas.drawRoundRect(rect, dp(6f), dp(6f), specialPaint)
            textPaint.textSize = dp(if (label == "espaço") 12f else 17f)
            canvas.drawText(label, rect.centerX(), rect.centerY() + dp(6f), textPaint)
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (event.action != MotionEvent.ACTION_UP) return true
            val x = event.x; val y = event.y
            val pad = dp(4f); val rowH = (height - pad * 2) / 5.15f
            if (y >= pad + 4 * rowH) {
                val frac = x / width
                when {
                    frac < .18f -> shifted = !shifted
                    frac < .32f -> currentInputConnection?.deleteSurroundingText(1, 0)
                    frac < .49f -> english = !english
                    frac < .84f -> currentInputConnection?.commitText(" ", 1)
                    else -> currentInputConnection?.commitText("\n", 1)
                }
                invalidate(); return true
            }
            val r = ((y - pad) / rowH).toInt().coerceIn(0, 3)
            val row = rows[r]
            val offset = when (r) { 1 -> dp(5f); 2 -> dp(15f); 3 -> dp(28f); else -> 0f }
            val usable = width - pad * 2 - offset
            val kw = (usable - dp(gap) * (row.size - 1)) / row.size
            val c = ((x - pad - offset) / (kw + dp(gap))).toInt()
            if (c in row.indices) {
                val output = if (english) row[c] else if (shifted) shiftedChars[r][c] else base[r][c]
                currentInputConnection?.commitText(output, 1)
                if (shifted) shifted = false
                invalidate()
            }
            return true
        }
    }
}
