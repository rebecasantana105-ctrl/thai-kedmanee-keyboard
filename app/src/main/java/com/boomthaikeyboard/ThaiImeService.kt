
package com.boomthaikeyboard

import android.view.WindowManager
import android.view.Gravity
import android.widget.PopupWindow
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View
import android.view.MotionEvent
import android.view.HapticFeedbackConstants
import android.os.Handler
import android.os.Looper
import android.net.Uri
import android.view.inputmethod.EditorInfo
import android.app.AlertDialog
import android.widget.EditText
import android.text.InputType

class ThaiImeService : InputMethodService() {
    private var keyboardView: KedmaneeView? = null

    override fun onCreateInputView(): View {
        return KedmaneeView().also { keyboardView = it }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        keyboardView?.refreshBackground()
    }

    private inner class KedmaneeView : View(this@ThaiImeService) {
        private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF1F3F4.toInt() }
        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF202124.toInt(); typeface = Typeface.create("sans-serif", Typeface.NORMAL); textAlign = Paint.Align.CENTER
        }
        private val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF5F6368.toInt(); typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL); textAlign = Paint.Align.CENTER
        }
        private val specialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD3D7DC.toInt() }
        private val selectedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE8EAED.toInt() }
        private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFDADCE0.toInt() }
        private val infoPanelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xB8000000.toInt() }

        private var shifted = false
        private var english = false
        private var selectedCharacter = "ก"
        private var typedWord = ""
        private var suggestions = listOf("สวัสดี", "ขอบคุณ", "ไม่เป็นไร")
        private var previousWord = ""
        private var emojiPanel = false
        private var emojiCategory = 0
        private var emojiSearch = ""
        private val emojiCategories = listOf("Recentes", "Rostos", "Animais", "Comida", "Atividades", "Viagens", "Objetos", "Símbolos", "Bandeiras")
        private val emojiSets = listOf(
            emptyList(),
            listOf("😀","😃","😄","😁","😆","😅","😂","🤣","🥹","😊","😇","🙂","🙃","😉","😍","🥰","😘","😗","😙","😚","😋","😛","😜","🤪","😎","🥳","😭","😢","🥺","😡","🤔","🤗","🙏","👏","👍","👎","🤝","💪"),
            listOf("🐶","🐱","🐭","🐹","🐰","🦊","🐻","🐼","🐨","🐯","🦁","🐮","🐷","🐸","🐵","🐔","🐧","🐦","🐤","🦄","🐝","🦋","🐢","🐬","🐳","🦖","🐙","🦀"),
            listOf("🍎","🍐","🍊","🍋","🍌","🍉","🍇","🍓","🫐","🍒","🍑","🥭","🍍","🥥","🥝","🍅","🥑","🥦","🥕","🌽","🍞","🧀","🍕","🍔","🍟","🌭","🍿","🍩","🍪","🎂","🍰","☕","🧋"),
            listOf("⚽","🏀","🏈","⚾","🎾","🏐","🎱","🏓","🏸","🥊","🥋","🎯","🎮","🕹️","🎲","🎸","🎹","🎤","🎧","🎨","🎬","🏆","🥇","🎉","🎊"),
            listOf("🚗","🚕","🚌","🚎","🏎️","🚓","🚑","🚒","🚲","🛵","✈️","🚀","🚁","🚂","🚆","🚢","⛵","🏖️","🏝️","🏕️","🗻","🌋","🌈","☀️","🌙","⭐","🌸","🌷"),
            listOf("⌚","📱","💻","⌨️","🖥️","📷","📸","🎥","📺","🔋","💡","🔦","📚","📖","✏️","🖊️","📎","✂️","🔑","🔒","🎁","💌","📦","🧸"),
            listOf("❤️","🧡","💛","💚","💙","💜","🖤","🤍","🤎","💔","❣️","💕","💞","💓","💗","💖","💘","💝","✨","🔥","💯","✅","❌","⚠️","⭐","➕","➖","❓","❗"),
            listOf("🇧🇷","🇹🇭","🇺🇸","🇬🇧","🇯🇵","🇰🇷","🇫🇷","🇩🇪","🇮🇹","🇪🇸","🇵🇹","🇨🇦","🇦🇺","🇲🇽","🇦🇷")
        )
        private val predictionPrefs by lazy {
            getSharedPreferences("keyboard_predictions", MODE_PRIVATE)
        }
        private var backgroundBitmap: Bitmap? = null

        // Controle real de toque longo para os acentos PT-BR.
        private val longPressHandler = Handler(Looper.getMainLooper())
        private var accentLongPressTriggered = false
        private var pendingAccentBase: String? = null
        private val accentLongPressRunnable = Runnable {
            val base = pendingAccentBase
            if (base != null && english) {
                accentLongPressTriggered = true
                showAccentPicker(base)
            }
        }

        private val photoPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x18000000.toInt() }
        private val thaiDictionary = listOf(
            "สวัสดี", "สบาย", "สบายดี", "สบายดีไหม", "ขอบคุณ", "ขอโทษ", "ไม่", "ไม่เป็นไร", "ใช่", "ไม่ใช่",
            "รัก", "รักคุณ", "คิดถึง", "กิน", "กินข้าว", "ข้าว", "น้ำ", "ไป", "มา", "อะไร", "ที่ไหน",
            "วันนี้", "พรุ่งนี้", "เมื่อวาน", "ฉัน", "คุณ", "เขา", "เรา", "คน", "ภาษาไทย", "ภาษา", "ไทย",
            "เรียน", "ทำงาน", "บ้าน", "เพื่อน", "ดี", "มาก", "ได้", "แล้ว", "ไหม", "ค่ะ", "ครับ",
            "สวัสดีครับ", "สวัสดีค่ะ", "ยินดี", "ยินดีที่ได้รู้จัก", "ชื่อ", "ชื่ออะไร", "มาจาก", "ประเทศ",
            "ประเทศไทย", "บราซิล", "ภาษาอังกฤษ", "ภาษาโปรตุเกส", "พูด", "ฟัง", "อ่าน", "เขียน", "เข้าใจ",
            "ไม่เข้าใจ", "ช่วย", "ช่วยด้วย", "หน่อย", "ขอ", "ได้ไหม", "เท่าไหร่", "ราคา", "วันนี้", "คืนนี้",
            "ตอนเช้า", "ตอนเย็น", "เวลา", "กี่โมง", "สวย", "น่ารัก", "หล่อ", "เก่ง", "สนุก", "เหนื่อย",
            "หิว", "อร่อย", "น้ำเปล่า", "กาแฟ", "ชา", "อาหาร", "ร้านอาหาร", "โรงแรม", "ห้องน้ำ",
            "สถานี", "รถไฟ", "รถเมล์", "สนามบิน", "กรุงเทพ", "ข้างหน้า", "ข้างหลัง", "ซ้าย", "ขวา",
            "ร้อน", "หนาว", "ฝน", "อากาศ", "ครอบครัว", "แม่", "พ่อ", "พี่", "น้อง", "ผู้ชาย", "ผู้หญิง",
            "เพลง", "หนัง", "นักแสดง", "ศิลปิน", "แฟน", "แฟนคลับ", "ถ่ายรูป", "รูปภาพ", "เจอกัน", "บาย",
            "ขอให้", "โชคดี", "สุขสันต์วันเกิด", "รักนะ", "รักมาก", "เป็นห่วง", "เก็บไว้", "รอ", "เร็ว",
            "ช้า", "เข้า", "ออก", "เปิด", "ปิด", "ซื้อ", "ขาย", "เงิน", "บัตร", "โทรศัพท์", "อินเทอร์เน็ต"
        )
        private val portugueseDictionary = listOf(
            "a", "agora", "ainda", "amanhã", "amor", "aqui", "bem", "bom", "boa", "casa", "com", "como",
            "coração", "de", "dia", "diva", "do", "ela", "ele", "em", "então", "está", "estou", "eu",
            "faz", "foi", "gosto", "hoje", "isso", "mais", "mas", "me", "mesmo", "minha", "muito",
            "não", "nao", "nós", "obrigada", "obrigado", "oi", "olá", "ola", "onde", "para", "porque",
            "por", "que", "queria", "quero", "se", "sempre", "sim", "sobre", "também", "tambem", "te",
            "tudo", "um", "uma", "vai", "você", "voces", "vocês", "vou",
            "aberto", "abrir", "acabar", "acontecer", "ajuda", "alguém", "alguma", "algum", "antes",
            "apesar", "aprender", "aquela", "aquele", "aqui", "assim", "atualmente", "através",
            "beleza", "bonito", "bonita", "buscar", "caminho", "cantar", "carinho", "certo", "certeza",
            "chegar", "coisa", "conseguir", "contigo", "continuar", "coragem", "dançar", "depois",
            "desculpa", "diferente", "difícil", "direito", "dizer", "encontrar", "enquanto", "entender",
            "escrever", "esperar", "especial", "feliz", "final", "ficar", "filme", "fazer", "gente",
            "grande", "guardar", "história", "hoje", "importante", "incrível", "junto", "juntos",
            "lembrar", "lindo", "linda", "longe", "melhor", "momento", "música", "nunca", "obrigada",
            "obrigado", "outra", "outro", "palavra", "pensar", "perto", "pessoa", "poder", "precisar",
            "primeiro", "próximo", "quando", "quanto", "querer", "realmente", "receber", "saudade",
            "sentir", "sempre", "talvez", "tentar", "trabalho", "verdade", "viagem", "vida", "viver"
        )
        private val nextWordHints = mapOf(
            "eu" to listOf("vou", "quero", "gosto"), "você" to listOf(" está", " pode", " vai"),
            "voce" to listOf(" está", " pode", " vai"), "muito" to listOf(" bom", " obrigada", " obrigada"),
            "สวัสดี" to listOf("ค่ะ", "ครับ", "คุณ"), "ขอบคุณ" to listOf("ค่ะ", "ครับ", "มาก")
        )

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

        private val consonants = mapOf(
            "ก" to "Ko Kai|k|Média", "ข" to "Kho Khai|kh|Alta", "ฃ" to "Kho Khuat|kh|Alta (obsoleta)",
            "ค" to "Kho Khwai|kh|Baixa", "ฅ" to "Kho Khon|kh|Baixa (obsoleta)", "ฆ" to "Kho Rakhang|kh|Baixa",
            "ง" to "Ngo Ngu|ng|Baixa", "จ" to "Cho Chan|ch|Média", "ฉ" to "Cho Ching|ch|Alta",
            "ช" to "Cho Chang|ch|Baixa", "ซ" to "So So|s|Baixa", "ฌ" to "Cho Choe|ch|Baixa",
            "ญ" to "Yo Ying|y|Baixa", "ฎ" to "Do Chada|d|Média", "ฏ" to "To Patak|t|Média",
            "ฐ" to "Tho Than|th|Alta", "ฑ" to "Tho Montho|th|Baixa", "ฒ" to "Tho Phuthao|th|Baixa",
            "ณ" to "No Nen|n|Baixa", "ด" to "Do Dek|d|Média", "ต" to "To Tao|t|Média",
            "ถ" to "Tho Thung|th|Alta", "ท" to "Tho Thahan|th|Baixa", "ธ" to "Tho Thong|th|Baixa",
            "น" to "No Nu|n|Baixa", "บ" to "Bo Baimai|b|Média", "ป" to "Po Pla|p|Média",
            "ผ" to "Pho Phueng|ph|Alta", "ฝ" to "Fo Fa|f|Alta", "พ" to "Pho Phan|ph|Baixa",
            "ฟ" to "Fo Fan|f|Baixa", "ภ" to "Pho Samphao|ph|Baixa", "ม" to "Mo Ma|m|Baixa",
            "ย" to "Yo Yak|y|Baixa", "ร" to "Ro Ruea|r|Baixa", "ล" to "Lo Ling|l|Baixa",
            "ว" to "Wo Waen|w|Baixa", "ศ" to "So Sala|s|Alta", "ษ" to "So Ruesi|s|Alta",
            "ส" to "So Suea|s|Alta", "ห" to "Ho Hip|h|Alta", "ฬ" to "Lo Chula|l|Baixa",
            "อ" to "O Ang|o|Média", "ฮ" to "Ho Nokhuk|h|Baixa"
        )
        private val roman = mapOf(
            "ก" to "k", "ข" to "kh", "ฃ" to "kh", "ค" to "kh", "ฅ" to "kh", "ฆ" to "kh", "ง" to "ng",
            "จ" to "ch", "ฉ" to "ch", "ช" to "ch", "ซ" to "s", "ฌ" to "ch", "ญ" to "y", "ฎ" to "d", "ฏ" to "t",
            "ฐ" to "th", "ฑ" to "th", "ฒ" to "th", "ณ" to "n", "ด" to "d", "ต" to "t", "ถ" to "th", "ท" to "th",
            "ธ" to "th", "น" to "n", "บ" to "b", "ป" to "p", "ผ" to "ph", "ฝ" to "f", "พ" to "ph", "ฟ" to "f",
            "ภ" to "ph", "ม" to "m", "ย" to "y", "ร" to "r", "ล" to "l", "ว" to "w", "ศ" to "s", "ษ" to "s",
            "ส" to "s", "ห" to "h", "ฬ" to "l", "อ" to "o", "ฮ" to "h",
            "ะ" to "a", "ั" to "a", "า" to "aa", "ำ" to "am", "ิ" to "i", "ี" to "ii", "ึ" to "ue", "ื" to "uee",
            "ุ" to "u", "ู" to "uu", "เ" to "e", "แ" to "ae", "โ" to "o", "ใ" to "ai", "ไ" to "ai",
            "็" to "curta", "่" to "ek", "้" to "tho", "๊" to "tri", "๋" to "chat", "ํ" to "n", "์" to "sil."
        )
        private val vowelInfo = mapOf(
            "ะ" to "a · curta", "ั" to "a · curta", "า" to "aa · longa", "ำ" to "am · vogal + m",
            "ิ" to "i · curta", "ี" to "ii · longa", "ึ" to "ue · curta", "ื" to "uee · longa",
            "ุ" to "u · curta", "ู" to "uu · longa", "เ" to "e · geralmente longa em เ-", "แ" to "ae · geralmente longa em แ-",
            "โ" to "o · geralmente longa em โ-", "ใ" to "ai · forma ใ-", "ไ" to "ai · forma ไ-"
        )

        private fun dp(v: Float) = v * resources.displayMetrics.density
        private val headerHeight get() = dp(100f)

        init {
            loadKeyboardBackground()
        }

        fun refreshBackground() {
            loadKeyboardBackground()
            invalidate()
        }

        private fun loadKeyboardBackground() {
            val uriText = getSharedPreferences("keyboard_settings", MODE_PRIVATE)
                .getString("background_uri", null) ?: return
            try {
                contentResolver.openInputStream(Uri.parse(uriText))?.use {
                    backgroundBitmap = BitmapFactory.decodeStream(it)
                }
            } catch (_: Exception) { backgroundBitmap = null }
        }

        private fun refreshSuggestions() {
            val dictionary = if (english) portugueseDictionary else thaiDictionary
            val typed = typedWord.trim()
            val emojiHints = if (english) mapOf("amor" to listOf("❤️", "🥰", "😍"), "feliz" to listOf("😊", "🥳", "✨"), "triste" to listOf("🥹", "😭", "💔"), "gato" to listOf("🐱", "😻", "🐾")) else mapOf("รัก" to listOf("❤️", "🥰", "😍"), "ดีใจ" to listOf("😊", "🥳", "✨"), "แมว" to listOf("🐱", "😻", "🐾"))
            val emojiMatch = emojiHints.entries.firstOrNull { typed.contains(it.key, true) }
            if (emojiMatch != null) { suggestions = emojiMatch.value; return }
            if (typed.isEmpty()) {
                val hints = nextWordHints[previousWord.lowercase()]
                suggestions = if (hints != null) hints else if (english) listOf("Olá", "Tudo", "Você") else listOf("สวัสดี", "ขอบคุณ", "ไม่เป็นไร")
                return
            }

            val learned = predictionPrefs.all
                .filterKeys { it.startsWith(if (english) "pt_word_" else "th_word_") }
                .mapKeys { it.key.substringAfter(if (english) "pt_word_" else "th_word_") }
            val prefixMatches = dictionary.filter { it.startsWith(typed, ignoreCase = true) && !it.equals(typed, true) }
            val fuzzyMatches = if (prefixMatches.size >= 3 || typed.length < 3) emptyList() else
                dictionary.filter { !it.equals(typed, true) && editDistance(it, typed) <= 1 }
            val ranked = (prefixMatches + fuzzyMatches).distinct().sortedWith(
                compareByDescending<String> { learned[it] as? Int ?: 0 }
                    .thenBy { if (it.startsWith(typed, true)) 0 else 1 }
                    .thenBy { it.length }
            )
            suggestions = ranked.take(3).let { if (it.isEmpty()) listOf("—", "—", "—") else it }
        }

        private fun editDistance(a: String, b: String): Int {
            if (kotlin.math.abs(a.length - b.length) > 1) return 2
            var previous = IntArray(b.length + 1) { it }
            for (i in a.indices) {
                val current = IntArray(b.length + 1)
                current[0] = i + 1
                for (j in b.indices) {
                    val cost = if (a[i].equals(b[j], true)) 0 else 1
                    current[j + 1] = minOf(current[j] + 1, previous[j + 1] + 1, previous[j] + cost)
                }
                previous = current
            }
            return previous[b.length]
        }

        private fun rememberWord(word: String) {
            val cleanWord = word.trim()
            if (cleanWord.isBlank()) return
            val prefix = if (english) "pt_word_" else "th_word_"
            val key = prefix + cleanWord
            val count = predictionPrefs.getInt(key, 0)
            predictionPrefs.edit().putInt(key, (count + 1).coerceAtMost(1000)).apply()
            previousWord = cleanWord.lowercase()
        }

        private fun acceptSuggestion(index: Int) {
            val suggestion = suggestions.getOrNull(index) ?: return
            if (suggestion == "—") return
            if (typedWord.isNotEmpty()) currentInputConnection?.deleteSurroundingText(typedWord.length, 0)
            currentInputConnection?.commitText(suggestion, 1)
            rememberWord(suggestion)
            typedWord = ""
            refreshSuggestions()
            invalidate()
        }

        private val bottomHeight get() = dp(48f)

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val width = MeasureSpec.getSize(widthMeasureSpec)
            setMeasuredDimension(width, resolveSize(dp(390f).toInt(), heightMeasureSpec))
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            canvas.drawColor(0xFFDADCE0.toInt())
            backgroundBitmap?.let { bitmap ->
                // Mantém a proporção original da foto: nunca estica nem achata.
                // O controle da tela inicial ajusta o zoom em torno do centro.
                val prefs = getSharedPreferences("keyboard_settings", MODE_PRIVATE)
                val zoom = prefs.getInt("background_zoom", 100).coerceIn(25, 200) / 100f
                val fitWholePhoto = prefs.getBoolean("background_fit_whole", true)
                val widthScale = width.toFloat() / bitmap.width.toFloat()
                val heightScale = height.toFloat() / bitmap.height.toFloat()
                // "Foto inteira" usa fit-center; "Preencher" usa center-crop.
                val baseScale = if (fitWholePhoto) {
                    minOf(widthScale, heightScale)
                } else {
                    maxOf(widthScale, heightScale)
                }
                val drawScale = baseScale * zoom
                val drawWidth = bitmap.width * drawScale
                val drawHeight = bitmap.height * drawScale
                val horizontal = prefs.getInt("background_offset_x", 0).coerceIn(-100, 100) / 100f
                val vertical = prefs.getInt("background_offset_y", 0).coerceIn(-100, 100) / 100f
                val overflowX = maxOf(0f, drawWidth - width)
                val overflowY = maxOf(0f, drawHeight - height)
                val left = (width - drawWidth) / 2f - horizontal * overflowX / 2f
                val top = (height - drawHeight) / 2f - vertical * overflowY / 2f
                val dst = RectF(left, top, left + drawWidth, top + drawHeight)

                canvas.save()
                canvas.clipRect(0f, 0f, width.toFloat(), height.toFloat())
                canvas.drawBitmap(bitmap, null, dst, photoPaint)
                canvas.restore()

                val keyboardBounds = RectF(0f, 0f, width.toFloat(), height.toFloat())
                val opacity = prefs.getInt("overlay_alpha", 18)
                overlayPaint.alpha = opacity.coerceIn(0, 45) * 255 / 100
                canvas.drawRect(keyboardBounds, overlayPaint)
            }

            // Teclas mais transparentes para a foto aparecer com maior destaque.
            val hasPhoto = backgroundBitmap != null
            keyPaint.color = if (hasPhoto) 0x80F1F3F4.toInt() else 0xFFF1F3F4.toInt()
            specialPaint.color = if (hasPhoto) 0x88D3D7DC.toInt() else 0xFFD3D7DC.toInt()
            selectedPaint.color = if (hasPhoto) 0x80E8EAED.toInt() else 0xFFE8EAED.toInt()

            val pad = dp(4f)
            if (emojiPanel) {
                drawEmojiPanel(canvas, pad)
                return
            }

            val suggestY = pad
            val gap = dp(4f)
            val itemW = (width - pad * 2 - gap * 2) / 3f
            suggestions.forEachIndexed { i, word ->
                val left = pad + i * (itemW + gap)
                val rect = RectF(left, suggestY, left + itemW, suggestY + dp(30f))
                canvas.drawRoundRect(rect, dp(6f), dp(6f), selectedPaint)
                textPaint.textSize = dp(12f)
                canvas.drawText(word, rect.centerX(), rect.centerY() + dp(4f), textPaint)
            }

            val detail = detailFor(selectedCharacter)
            val hasPhotoForInfo = backgroundBitmap != null
            if (hasPhotoForInfo) {
                val infoRect = RectF(dp(8f), pad + dp(31f), width - dp(8f), pad + dp(84f))
                canvas.drawRoundRect(infoRect, dp(8f), dp(8f), infoPanelPaint)
            }
            smallPaint.textSize = dp(9f)
            smallPaint.color = if (hasPhotoForInfo) 0xFFFFFFFF.toInt() else 0xFF303238.toInt()
            if (hasPhotoForInfo) smallPaint.setShadowLayer(dp(2f), 0f, dp(1f), 0xFF000000.toInt())
            drawWrappedDetail(canvas, detail, width / 2f, pad + dp(43f), width - dp(24f))

            // Legenda das classes com contraste reforçado sobre qualquer foto.
            smallPaint.textSize = dp(9f)
            smallPaint.color = if (hasPhotoForInfo) 0xFFFFFFFF.toInt() else 0xFF303238.toInt()
            canvas.drawText("Classes: Alta  •  Média  •  Baixa", width / 2f, pad + dp(76f), smallPaint)
            smallPaint.clearShadowLayer()

            val keyboardTop = headerHeight
            val keyboardBottom = height - bottomHeight - pad
            val rowH = (keyboardBottom - keyboardTop) / 4f
            val keyGap = dp(4f)

            for (r in rows.indices) {
                val row = rows[r]
                val offset = when (r) { 1 -> dp(5f); 2 -> dp(15f); 3 -> dp(28f); else -> 0f }
                val usable = width - pad * 2 - offset
                val keyWidth = (usable - keyGap * (row.size - 1)) / row.size

                for (c in row.indices) {
                    val left = pad + offset + c * (keyWidth + keyGap)
                    val rect = RectF(left, keyboardTop + r * rowH, left + keyWidth, keyboardTop + r * rowH + rowH * .96f)
                    canvas.drawRoundRect(rect, dp(6f), dp(6f), keyPaint)
                    val value = keyOutput(r, c)

                    canvas.save()
                    canvas.clipRect(rect.left + dp(2f), rect.top + dp(1f), rect.right - dp(2f), rect.bottom - dp(1f))

                    if (r == 0 && c in 1..10 && !english && shifted) {
                        smallPaint.textSize = dp(9f)
                        smallPaint.color = 0xFF5F6368.toInt()
                        canvas.drawText(rows[r][c], rect.centerX(), rect.top + dp(11f), smallPaint)
                    }

                    if (english) {
                        textPaint.textSize = dp(17f)
                        textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                        canvas.drawText(value, rect.centerX(), rect.centerY() + dp(6f), textPaint)
                    } else {
                        val romanLabel = roman[value] ?: shortSymbolLabels[value] ?: ""
                        if (romanLabel.isNotEmpty()) {
                            smallPaint.textSize = dp(8f)
                            smallPaint.color = 0xFF5F6368.toInt()
                            canvas.drawText(romanLabel, rect.centerX(), rect.top + dp(12f), smallPaint)
                        }
                        textPaint.textSize = dp(19f)
                        textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
                        canvas.drawText(value, rect.centerX(), rect.centerY() + dp(7f), textPaint)
                    }

                    textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
                    canvas.restore()
                }
            }

            val y = height - bottomHeight
            drawSpecial(canvas, RectF(pad, y, width * .14f, height - pad), "⇧")
            drawSpecial(canvas, RectF(width * .15f, y, width * .29f, height - pad), "⌫")
            drawSpecial(canvas, RectF(width * .30f, y, width * .44f, height - pad), if (english) "PT-BR" else "TH")
            drawSpecial(canvas, RectF(width * .45f, y, width * .59f, height - pad), "😊")
            drawSpecial(canvas, RectF(width * .60f, y, width * .83f, height - pad), "espaço")
            drawSpecial(canvas, RectF(width * .84f, y, width - pad, height - pad), "⌕")
        }

        private val thaiDigitByColumn = mapOf(
            1 to "๑", 2 to "๒", 3 to "๓", 4 to "๔", 5 to "๕",
            6 to "๖", 7 to "๗", 8 to "๘", 9 to "๙", 10 to "๐"
        )

        private val shortSymbolLabels = mapOf(
            "ๅ" to "aa", "ๆ" to "repeat", "ฯ" to "etc.", "ํ" to "n",
            "็" to "curta", "่" to "ek", "้" to "tho", "๊" to "tri",
            "๋" to "chat", "์" to "sil.", "ฺ" to "phinthu", "฿" to "baht",
            "ฤ" to "rue", "ฦ" to "lue"
        )

        private val portugueseAccents = mapOf(
            "a" to listOf("á", "à", "â", "ã", "ä"),
            "e" to listOf("é", "ê", "è", "ë"),
            "i" to listOf("í", "ì", "î", "ï"),
            "o" to listOf("ó", "ô", "ò", "õ", "ö"),
            "u" to listOf("ú", "ù", "û", "ü"),
            "c" to listOf("ç")
        )

        private fun showAccentPicker(base: String) {
            val options = portugueseAccents[base.lowercase()] ?: return
            val upper = base.firstOrNull()?.isUpperCase() == true
            val display = if (upper) options.map { it.uppercase() } else options

            val content = LinearLayout(this@ThaiImeService).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(dp(7f).toInt(), dp(6f).toInt(), dp(7f).toInt(), dp(6f).toInt())
                background = GradientDrawable().apply {
                    setColor(0xFF39474B.toInt())
                    cornerRadius = dp(22f)
                }
                elevation = dp(10f)
            }

            val popup = PopupWindow(
                content,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(62f).toInt(),
                true
            ).apply {
                isOutsideTouchable = true
                setBackgroundDrawable(GradientDrawable().apply {
                    setColor(0xFF39474B.toInt())
                    cornerRadius = dp(22f)
                })
                elevation = dp(10f)
            }

            display.forEachIndexed { index, accent ->
                val item = TextView(this@ThaiImeService).apply {
                    text = accent
                    textSize = 23f
                    gravity = Gravity.CENTER
                    setTextColor(0xFFFFFFFF.toInt())
                    minWidth = dp(43f).toInt()
                    layoutParams = LinearLayout.LayoutParams(dp(43f).toInt(), dp(50f).toInt())
                    setOnClickListener {
                        currentInputConnection?.commitText(accent, 1)
                        typedWord += accent
                        refreshSuggestions()
                        invalidate()
                        popup.dismiss()
                    }
                }
                content.addView(item)
            }

            val location = IntArray(2)
            getLocationOnScreen(location)
            val popupWidth = dp((display.size * 43 + 14).toFloat()).toInt()
            val x = (location[0] + (width - popupWidth) / 2).coerceAtLeast(0)
            val y = (location[1] + headerHeight + dp(8f)).toInt()
            popup.showAtLocation(this, Gravity.TOP or Gravity.START, x, y)
        }

        private fun keyOutput(rowIndex: Int, column: Int): String {
            if (english) return rows[rowIndex][column]
            if (shifted && rowIndex == 0) return thaiDigitByColumn[column] ?: shiftedChars[rowIndex][column]
            return if (shifted) shiftedChars[rowIndex][column] else base[rowIndex][column]
        }

        private fun keyLabel(rowIndex: Int, column: Int, output: String): String {
            if (english) return output
            if (shifted && rowIndex == 0 && column in 1..10) return output
            return roman[output] ?: shortSymbolLabels[output] ?: output
        }

        private fun drawWrappedDetail(canvas: Canvas, text: String, centerX: Float, firstBaseline: Float, maxWidth: Float) {
            smallPaint.textSize = dp(9f)
            smallPaint.textAlign = Paint.Align.CENTER
            val words = text.split(" ")
            val lines = mutableListOf<String>()
            var line = ""

            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (smallPaint.measureText(candidate) <= maxWidth || line.isEmpty()) {
                    line = candidate
                } else {
                    lines.add(line)
                    line = word
                }
            }

            if (line.isNotEmpty()) lines.add(line)

            lines.take(2).forEachIndexed { index, value ->
                var safeLine = value
                while (safeLine.isNotEmpty() && smallPaint.measureText("$safeLine…") > maxWidth) {
                    safeLine = safeLine.dropLast(1)
                }
                if (safeLine != value) safeLine += "…"
                canvas.drawText(safeLine, centerX, firstBaseline + index * dp(11f), smallPaint)
            }
        }

        private fun detailFor(char: String): String {
           val thaiDigits = mapOf(
    "๑" to "número 1",
    "๒" to "número 2",
    "๓" to "número 3",
    "๔" to "número 4",
    "๕" to "número 5",
    "๖" to "número 6",
    "๗" to "número 7",
    "๘" to "número 8",
    "๙" to "número 9",
    "๐" to "número 0"
)

thaiDigits[char]?.let { return "$char  ·  $it" }

            val consonant = consonants[char]
            if (consonant != null) {
                val p = consonant.split("|")
                return "$char  ·  ${p[0]}  ·  ${p[1]}  ·  classe ${p[2]}"
            }

            val vowel = vowelInfo[char]
            if (vowel != null) return "$char  ·  $vowel"

            val sign = when (char) {
                "่" -> "่ · mai ek (marca de tom)"
                "้" -> "้ · mai tho (marca de tom)"
                "๊" -> "๊ · mai tri (marca de tom)"
                "๋" -> "๋ · mai chattawa (marca de tom)"
                "์" -> "์ · thanthakhat (indica letra não pronunciada)"
                "็" -> "็ · mai taikhu (marca vogal curta em certas grafias)"
                else -> "$char · sinal / caractere auxiliar"
            }

            return sign
        }

        private fun drawSpecial(canvas: Canvas, rect: RectF, label: String) {
            canvas.drawRoundRect(rect, dp(6f), dp(6f), specialPaint)
            textPaint.textSize = dp(if (label == "espaço") 12f else 17f)
            canvas.drawText(label, rect.centerX(), rect.centerY() + dp(6f), textPaint)
        }

        private fun drawEmojiPanel(canvas: Canvas, pad: Float) {
            val headerY = pad
            textPaint.textSize = dp(15f)
            textPaint.textAlign = Paint.Align.LEFT
            canvas.drawText("Emojis", pad + dp(4f), headerY + dp(19f), textPaint)
            textPaint.textAlign = Paint.Align.CENTER

            val searchRect = RectF(width - dp(48f), pad, width - pad, pad + dp(30f))
            canvas.drawRoundRect(searchRect, dp(8f), dp(8f), selectedPaint)
            textPaint.textSize = dp(18f)
            canvas.drawText("⌕", searchRect.centerX(), searchRect.centerY() + dp(6f), textPaint)

            val tabsTop = pad + dp(38f)
            val tabW = (width - pad * 2) / emojiCategories.size
            emojiCategories.forEachIndexed { i, label ->
                val rect = RectF(pad + i * tabW, tabsTop, pad + (i + 1) * tabW, tabsTop + dp(34f))
                if (i == emojiCategory) canvas.drawRoundRect(rect, dp(6f), dp(6f), selectedPaint)
                textPaint.textSize = dp(10f)
                canvas.drawText(listOf("◷","☺","🐾","🍎","⚽","✈","💡","♡","旗")[i], rect.centerX(), rect.centerY() + dp(4f), textPaint)
            }

            val gridTop = tabsTop + dp(42f)
            val bottom = height - bottomHeight - pad
            val recent = predictionPrefs.getString("emoji_recent", "")!!.split("|").filter { it.isNotBlank() }
            val source = if (emojiCategory == 0) (recent.ifEmpty { listOf("😊","😂","❤️","🥹","😍","🙏","✨","😭","💜","👍","🎉","🐱") }) else emojiSets[emojiCategory]
            val filtered = if (emojiSearch.isNotBlank()) searchEmojis(emojiSearch) else source
            val cols = 8
            val cellW = (width - pad * 2) / cols
            val cellH = dp(42f)

            filtered.take(80).forEachIndexed { i, emoji ->
                val row = i / cols
                val col = i % cols
                val cx = pad + col * cellW + cellW / 2
                val cy = gridTop + row * cellH + cellH / 2
                if (cy + cellH / 2 < bottom) {
                    textPaint.textSize = dp(25f)
                    canvas.drawText(emoji, cx, cy + dp(9f), textPaint)
                }
            }

            drawSpecial(canvas, RectF(pad, height - bottomHeight, width * .30f, height - pad), "ABC")
            drawSpecial(canvas, RectF(width * .31f, height - bottomHeight, width - pad, height - pad), "😊")
        }

        private fun searchEmojis(query: String): List<String> {
            val q = query.lowercase().trim()
            val matches = mapOf(
                "amor" to listOf("❤️","🧡","💛","💚","💙","💜","🤍","💕","💞","😍","🥰","😘"),
                "coração" to listOf("❤️","🧡","💛","💚","💙","💜","🖤","🤍","🤎","💔","💕"),
                "feliz" to listOf("😀","😃","😄","😁","😊","🥰","😍","🥳","✨"),
                "triste" to listOf("🥹","😭","😢","🥺","💔"),
                "riso" to listOf("😂","🤣","😆","😅","😁"),
                "gato" to listOf("🐱","😺","😸","😹","😻","😼","😽","🙀","😿","😾"),
                "cachorro" to listOf("🐶","🐕","🦮","🐩","🐾"),
                "comida" to emojiSets[3], "fruta" to listOf("🍎","🍐","🍊","🍋","🍌","🍉","🍇","🍓","🫐","🍒","🍑","🥭","🍍"),
                "brasil" to listOf("🇧🇷"), "tailândia" to listOf("🇹🇭"), "festa" to listOf("🎉","🎊","🥳","🎂","🎁"),
                "obrigado" to listOf("🙏","❤️","🥰"), "oi" to listOf("👋","😊","😀")
            )

            return matches.entries.firstOrNull { q == it.key || it.key.startsWith(q) }?.value ?:
                emojiSets.flatten().distinct().filter { it.contains(q, true) }
        }

        private fun openEmojiSearch() {
            val input = EditText(this@ThaiImeService).apply {
                hint = "Pesquisar emojis"
                inputType = InputType.TYPE_CLASS_TEXT
                setSingleLine(true)
            }

            AlertDialog.Builder(this@ThaiImeService)
                .setTitle("Pesquisar emojis")
                .setView(input)
                .setPositiveButton("Pesquisar") { _, _ ->
                    emojiSearch = input.text.toString().trim()
                    invalidate()
                }
                .setNegativeButton("Limpar") { _, _ -> emojiSearch = ""; invalidate() }
                .show()
        }

        private fun insertEmoji(emoji: String) {
            currentInputConnection?.commitText(emoji, 1)
            val recent = predictionPrefs.getString("emoji_recent", "")!!.split("|").filter { it.isNotBlank() }
            val updated = (listOf(emoji) + recent.filterNot { it == emoji }).take(30)
            predictionPrefs.edit().putString("emoji_recent", updated.joinToString("|")).apply()
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (event.action == MotionEvent.ACTION_DOWN) {
                accentLongPressTriggered = false
                pendingAccentBase = null
                longPressHandler.removeCallbacks(accentLongPressRunnable)

                if (english && !emojiPanel) {
                    val pad = dp(4f)
                    val keyboardTop = headerHeight
                    val keyboardBottom = height - bottomHeight - pad

                    if (event.y >= keyboardTop && event.y < keyboardBottom) {
                        val rowH = (keyboardBottom - keyboardTop) / 4f
                        val r = ((event.y - keyboardTop) / rowH).toInt().coerceIn(0, 3)
                        val row = rows[r]
                        val offset = when (r) { 1 -> dp(5f); 2 -> dp(15f); 3 -> dp(28f); else -> 0f }
                        val keyGap = dp(4f)
                        val usable = width - pad * 2 - offset
                        val keyWidth = (usable - keyGap * (row.size - 1)) / row.size
                        val column = ((event.x - pad - offset) / (keyWidth + keyGap)).toInt()

                        if (column in row.indices) {
                            val output = keyOutput(r, column)
                            if (portugueseAccents.containsKey(output.lowercase())) {
                                pendingAccentBase = output
                                longPressHandler.postDelayed(accentLongPressRunnable, 450L)
                            }
                        }
                    }
                }

                return true
            }

            if (event.action == MotionEvent.ACTION_CANCEL) {
                longPressHandler.removeCallbacks(accentLongPressRunnable)
                pendingAccentBase = null
                accentLongPressTriggered = false
                return true
            }

            if (event.action != MotionEvent.ACTION_UP) return true

            longPressHandler.removeCallbacks(accentLongPressRunnable)
            pendingAccentBase = null

            if (accentLongPressTriggered) {
                accentLongPressTriggered = false
                return true
            }

            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            val x = event.x
            val y = event.y
            val pad = dp(4f)

            if (emojiPanel) {
                if (y >= height - bottomHeight) {
                    if (x < width * .30f) { emojiPanel = false; emojiSearch = "" }
                    else openEmojiSearch()
                    invalidate()
                    return true
                }

                val tabsTop = pad + dp(38f)
                if (y < pad + dp(34f) && x > width - dp(54f)) {
                    openEmojiSearch()
                    return true
                }

                if (y in tabsTop..(tabsTop + dp(34f))) {
                    emojiCategory = ((x - pad) / ((width - pad * 2) / emojiCategories.size)).toInt().coerceIn(0, emojiCategories.lastIndex)
                    emojiSearch = ""
                    invalidate()
                    return true
                }

                val recent = predictionPrefs.getString("emoji_recent", "")!!.split("|").filter { it.isNotBlank() }
                val source = if (emojiCategory == 0) (recent.ifEmpty { listOf("😊","😂","❤️","🥹","😍","🙏","✨","😭","💜","👍","🎉","🐱") }) else emojiSets[emojiCategory]
                val filtered = if (emojiSearch.isNotBlank()) searchEmojis(emojiSearch) else source
                val gridTop = tabsTop + dp(42f)
                val cellW = (width - pad * 2) / 8f
                val cellH = dp(42f)
                val col = ((x - pad) / cellW).toInt()
                val row = ((y - gridTop) / cellH).toInt()
                val index = row * 8 + col

                if (col in 0..7 && row >= 0 && index in filtered.indices) insertEmoji(filtered[index])
                invalidate()
                return true
            }

            if (y < pad + dp(34f)) {
                val gap = dp(4f)
                val itemW = (width - pad * 2 - gap * 2) / 3f
                val index = ((x - pad) / (itemW + gap)).toInt()
                if (index in 0..2) acceptSuggestion(index)
                return true
            }

            if (y >= height - bottomHeight) {
                val fraction = x / width

                when {
                    fraction < .15f -> shifted = !shifted
                    fraction < .30f -> {
                        currentInputConnection?.deleteSurroundingText(1, 0)
                        if (typedWord.isNotEmpty()) typedWord = typedWord.dropLast(1)
                        refreshSuggestions()
                    }
                    fraction < .45f -> {
                        english = !english
                        typedWord = ""
                        previousWord = ""
                        refreshSuggestions()
                    }
                    fraction < .60f -> {
                        emojiPanel = true
                        emojiCategory = 0
                        emojiSearch = ""
                    }
                    fraction < .84f -> {
                        rememberWord(typedWord)
                        currentInputConnection?.commitText(" ", 1)
                        typedWord = ""
                        refreshSuggestions()
                    }
                    else -> {
                        rememberWord(typedWord)
                        currentInputConnection?.performEditorAction(EditorInfo.IME_ACTION_SEARCH)
                        typedWord = ""
                        previousWord = ""
                        refreshSuggestions()
                    }
                }

                invalidate()
                return true
            }

            val keyboardTop = headerHeight
            val keyboardBottom = height - bottomHeight - pad
            val rowH = (keyboardBottom - keyboardTop) / 4f
            val r = ((y - keyboardTop) / rowH).toInt().coerceIn(0, 3)
            val row = rows[r]
            val offset = when (r) { 1 -> dp(5f); 2 -> dp(15f); 3 -> dp(28f); else -> 0f }
            val keyGap = dp(4f)
            val usable = width - pad * 2 - offset
            val keyWidth = (usable - keyGap * (row.size - 1)) / row.size
            val column = ((x - pad - offset) / (keyWidth + keyGap)).toInt()

            if (column in row.indices) {
                val output = keyOutput(r, column)

                if (!english) selectedCharacter = output

                currentInputConnection?.commitText(output, 1)

                if (output.any { it.isLetter() || it in '\u0E00'..'\u0E7F' }) {
                    typedWord += output
                    refreshSuggestions()
                } else if (output.isNotBlank()) {
                    rememberWord(typedWord)
                    typedWord = ""
                    refreshSuggestions()
                }

                if (shifted) shifted = false
                invalidate()
            }

            return true
        }
    }
}
