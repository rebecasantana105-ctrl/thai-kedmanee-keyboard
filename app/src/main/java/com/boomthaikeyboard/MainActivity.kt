package com.boomthaikeyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class MainActivity : Activity() {
    private val requestImage = 501
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("keyboard_settings", Context.MODE_PRIVATE)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }
        box.addView(TextView(this).apply {
            text = "Thai Kedmanee ♡\n\nTeclado tailandês com sugestões de palavras e personalização.\n\n1. Ative o teclado nas configurações.\n2. Escolha-o pelo seletor de teclado do Android."
            textSize = 18f
        })
        box.addView(Button(this).apply {
            text = "1 · Ativar teclado"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        })
        box.addView(Button(this).apply {
            text = "2 · Selecionar teclado"
            setOnClickListener {
                val manager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                manager.showInputMethodPicker()
            }
        })
        box.addView(TextView(this).apply { text = "\nPersonalizar o fundo do teclado"; textSize = 16f })
        box.addView(Button(this).apply {
            text = "Escolher imagem da galeria"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "image/*"
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                }
                startActivityForResult(intent, requestImage)
            }
        })
        box.addView(Button(this).apply {
            text = "Remover imagem de fundo"
            setOnClickListener { prefs.edit().remove("background_uri").apply() }
        })
        box.addView(TextView(this).apply { text = "\nEscurecer imagem de fundo (menor = foto mais visível)" })
        val seek = SeekBar(this).apply {
            max = 45
            progress = prefs.getInt("overlay_alpha", 18).coerceIn(0, 45)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar?, value: Int, fromUser: Boolean) {
                    prefs.edit().putInt("overlay_alpha", value).apply()
                }
                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            })
        }
        box.addView(seek)

        box.addView(TextView(this).apply {
            text = "\nEnquadramento da foto"
            textSize = 16f
        })

        val fitModeButton = Button(this).apply {
            fun updateLabel() {
                text = if (prefs.getBoolean("background_fit_whole", true)) {
                    "Modo atual: Foto inteira · tocar para preencher"
                } else {
                    "Modo atual: Preencher teclado · tocar para foto inteira"
                }
            }
            updateLabel()
            setOnClickListener {
                val next = !prefs.getBoolean("background_fit_whole", true)
                prefs.edit().putBoolean("background_fit_whole", next).apply()
                updateLabel()
            }
        }
        box.addView(fitModeButton)

        box.addView(TextView(this).apply {
            text = "Ajuste o zoom. Em Foto inteira, a imagem aparece completa sem ser esticada."
            textSize = 13f
        })

        val zoomSeek = SeekBar(this).apply {
            max = 175
            progress = (prefs.getInt("background_zoom", 100) - 25).coerceIn(0, 175)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar?, value: Int, fromUser: Boolean) {
                    if (fromUser) {
                        prefs.edit().putInt("background_zoom", value + 25).apply()
                    }
                }
                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            })
        }
        box.addView(zoomSeek)

        box.addView(TextView(this).apply {
            text = "25%  ·  Menor zoom                 Maior zoom  ·  200%"
            textSize = 12f
        })

        box.addView(TextView(this).apply {
            text = "\\nRecortar e posicionar a foto"
            textSize = 16f
        })

        box.addView(TextView(this).apply {
            text = "Posição horizontal (esquerda ↔ direita)"
            textSize = 13f
        })
        val horizontalSeek = SeekBar(this).apply {
            max = 200
            progress = prefs.getInt("background_offset_x", 0).coerceIn(-100, 100) + 100
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar?, value: Int, fromUser: Boolean) {
                    if (fromUser) prefs.edit().putInt("background_offset_x", value - 100).apply()
                }
                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            })
        }
        box.addView(horizontalSeek)

        box.addView(TextView(this).apply {
            text = "Posição vertical (cima ↕ baixo)"
            textSize = 13f
        })
        val verticalSeek = SeekBar(this).apply {
            max = 200
            progress = prefs.getInt("background_offset_y", 0).coerceIn(-100, 100) + 100
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar?, value: Int, fromUser: Boolean) {
                    if (fromUser) prefs.edit().putInt("background_offset_y", value - 100).apply()
                }
                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            })
        }
        box.addView(verticalSeek)

        box.addView(TextView(this).apply {
            text = "Use o zoom e as posições para escolher qual parte da foto aparece no teclado."
            textSize = 12f
        })

        setContentView(box)
    }

    @Deprecated("Deprecated in Android API; retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestImage && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                getSharedPreferences("keyboard_settings", Context.MODE_PRIVATE)
                    .edit().putString("background_uri", uri.toString()).apply()
            } catch (_: Exception) { }
        }
    }
}
