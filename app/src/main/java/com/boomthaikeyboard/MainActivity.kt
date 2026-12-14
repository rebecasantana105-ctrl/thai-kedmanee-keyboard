
package com.boomthaikeyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }

        box.addView(TextView(this).apply {
            text = "Thai Kedmanee ♡\n\n" +
                "Teclado tailandês com romanização para estudar enquanto digita.\n\n" +
                "1. Ative o teclado nas configurações.\n" +
                "2. Escolha-o pelo seletor de teclado do Android.\n\n" +
                "A disposição das teclas segue o Kedmanee."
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
                val manager = getSystemService(
                    Context.INPUT_METHOD_SERVICE
                ) as InputMethodManager

                manager.showInputMethodPicker()
            }
        })

        setContentView(box)
    }
}
