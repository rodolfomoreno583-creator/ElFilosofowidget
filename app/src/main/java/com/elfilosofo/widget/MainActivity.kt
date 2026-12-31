package com.elfilosofo.widget

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {
    private var idx = 0
    private var showBubble = true
    private var isWide = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val preview = findViewById<ImageView>(R.id.previewImage)
        val status = findViewById<TextView>(R.id.statusText)
        val btnQuote = findViewById<Button>(R.id.btnToggleQuote)
        val btnSize = findViewById<Button>(R.id.btnSwitchSize)

        fun redraw() {
            val moon = MoonPhaseHelper.currentMoonInfo()
            status.text = "${moon.emoji} ${moon.name} · ${moon.illuminationPercent}% iluminada"
            val q = PhilosophyQuotes.ALL[idx]
            val bmp = MascotRenderer.render(
                widthPx = if (isWide) 840 else 520,
                heightPx = if (isWide) 460 else 480,
                quote = q,
                showBubble = showBubble,
                isWide = isWide,
                woodCount = 4
            )
            preview.setImageBitmap(bmp)
        }

        preview.setOnClickListener {
            if (showBubble) showBubble = false
            else { idx = Random.nextInt(PhilosophyQuotes.ALL.size); showBubble = true }
            redraw()
        }

        btnQuote.setOnClickListener {
            idx = (idx + 1) % PhilosophyQuotes.ALL.size
            showBubble = true
            redraw()
        }

        btnSize.setOnClickListener {
            isWide = !isWide
            redraw()
        }

        redraw()
    }
}
