package com.example.widget

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.example.playback.NytheriaPlaybackManager

class QuickSearchActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NytheriaPlaybackManager.init(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xF0110A24.toInt())
            val p = (16 * resources.displayMetrics.density).toInt()
            setPadding(p, p, p, p)
        }

        val header = TextView(this).apply {
            text = "Búsqueda rápida en Widget 4×3"
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
        }
        val input = EditText(this).apply {
            hint = "Ej. EV 1001, Angel, Blinding..."
            setHintTextColor(0x88FFFFFF.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setText(NytheriaPlaybackManager.state.value.widgetSearchQuery)
            setSingleLine(true)
        }
        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                NytheriaPlaybackManager.setWidgetSearchQuery(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        val done = Button(this).apply {
            text = "Aplicar al widget"
            setOnClickListener {
                NytheriaPlaybackManager.setWidgetSearchQuery(input.text?.toString().orEmpty())
                finish()
            }
        }
        val clear = Button(this).apply {
            text = "Mostrar cola completa"
            setOnClickListener {
                NytheriaPlaybackManager.setWidgetSearchQuery("")
                NytheriaPlaybackManager.setWidgetTabSearch(false)
                finish()
            }
        }

        root.addView(header)
        root.addView(input)
        root.addView(done)
        root.addView(clear)
        setContentView(root)
    }
}
