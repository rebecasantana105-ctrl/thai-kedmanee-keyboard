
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
import android.widget.Toast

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
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        })

        box.addView(Button(this).apply {
            text = "2 · Selecionar teclado"
            setOnClickListener {
                val manager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                manager.showInputMethodPicker()
            }
        })

        box.addView(TextView(this).apply {
            text = "\nPersonalizar o fundo do teclado"
            textSize = 16f
        })

        box.addView(Button(this).apply {
            text = "Escolher imagem da galeria"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "image/*"
                    addFlags(
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                    )
                }
                startActivityForResult(intent, requestImage)
            }
        })

        box.addView(Button(this).apply {
            text = "Remover imagem de fundo"
            setOnClickListener {
                prefs.edit().remove("background_uri").apply()
                Toast.makeText(
                    this@MainActivity,
                    "Imagem de fundo removida!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })

        box.addView(TextView(this).apply {
            text = "\nEscurecer imagem de fundo (menor = foto mais visível)"
        })

        val seek = SeekBar(this).apply {
            max = 45
            progress = prefs.getInt("overlay_alpha", 18).coerceIn(0, 45)

            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    bar: SeekBar?,
                    value: Int,
                    fromUser: Boolean
                ) {
                    prefs.edit().putInt("overlay_alpha", value).apply()
                }

                override fun onStartTrackingTouch(bar: SeekBar?) {}

                override fun onStopTrackingTouch(bar: SeekBar?) {}
            })
        }

        box.addView(seek)
        setContentView(box)
    }

    @Deprecated("Deprecated in Android API; retained for broad device compatibility")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == requestImage && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return

            try {
                val permissionFlags = data.flags and
                    Intent.FLAG_GRANT_READ_URI_PERMISSION

                contentResolver.takePersistableUriPermission(
                    uri,
                    permissionFlags
                )

                getSharedPreferences("keyboard_settings", Context.MODE_PRIVATE)
                    .edit()
                    .putString("background_uri", uri.toString())
                    .apply()

                Toast.makeText(
                    this,
                    "Foto salva! Abra novamente o teclado 💗",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "Não foi possível salvar a foto: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
