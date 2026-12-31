package com.elfilosofo.widget

import android.graphics.*
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object MascotRenderer {

    fun render(
        widthPx: Int,
        heightPx: Int,
        quote: PhilosophyQuote,
        showBubble: Boolean,
        isWide: Boolean,
        woodCount: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Bitmap {
        val w = widthPx.coerceAtLeast(360)
        val h = heightPx.coerceAtLeast(320)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val hour = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0
        val isDay = hour in 6.0..18.75
        val moon = MoonPhaseHelper.currentMoonInfo(nowMillis)

        val logicalW = if (isWide) 460f else 360f
        val logicalH = if (isWide) 250f else 320f
        val scale = minOf(w / logicalW, h / logicalH)
        val offsetX = (w - logicalW * scale) / 2f
        val offsetY = (h - logicalH * scale) / 2f

        canvas.save()
        canvas.translate(offsetX, offsetY)
        canvas.scale(scale, scale)

        val p = Paint(Paint.ANTI_ALIAS_FLAG)

        // 1. Stars / Real Moon (Night) or Sun Arc (Day)
        if (isDay) {
            val prog = ((hour - 6.0) / 12.75).coerceIn(0.0, 1.0)
            val sunX = (if (isWide) 55f else 50f) + (prog * (logicalW - 110f)).toFloat()
            val sunY = (if (isWide) 110f else 128f) - (sin(prog * PI) * 65f).toFloat()
            p.shader = RadialGradient(
                sunX, sunY, 44f,
                intArrayOf(Color.parseColor("#FFFBEB"), Color.parseColor("#FDE047"), Color.TRANSPARENT),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(sunX, sunY, 44f, p)
            p.shader = null
            p.color = Color.parseColor("#FEF08A")
            canvas.drawCircle(sunX, sunY, 17f, p)
        } else {
            p.color = Color.WHITE
            listOf(30f to 28f, 92f to 18f, 170f to 30f, 240f to 16f, 310f to 26f, 390f to 20f).forEach { (sx, sy) ->
                if (sx < logicalW - 15f) canvas.drawCircle(sx, sy, 1.7f, p)
            }
            val moonX = logicalW - 62f
            val moonY = 58f
            val r = 22f
            p.shader = RadialGradient(
                moonX, moonY, 38f,
                intArrayOf(Color.argb(120, 254, 249, 195), Color.TRANSPARENT),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(moonX, moonY, 38f, p)
            p.shader = null
            p.color = Color.argb(190, 23, 37, 84)
            canvas.drawCircle(moonX, moonY, r, p)

            val litRect = RectF(moonX - r, moonY - r, moonX + r, moonY + r)
            val moonPath = Path()
            val angle = moon.phase * 2.0 * PI
            val rx = (abs(cos(angle)) * r).toFloat()
            val innerRect = RectF(moonX - rx, moonY - r, moonX + rx, moonY + r)
            if (moon.phase > 0.485 && moon.phase < 0.515) {
                moonPath.addCircle(moonX, moonY, r, Path.Direction.CW)
            } else if (moon.phase >= 0.015 && moon.phase <= 0.985) {
                val waxing = moon.phase < 0.5
                moonPath.arcTo(litRect, if (waxing) -90f else 90f, 180f, true)
                val sweep = if (waxing) {
                    if (cos(angle) > 0) -180f else 180f
                } else {
                    if (cos(angle) < 0) -180f else 180f
                }
                moonPath.arcTo(innerRect, if (waxing) 90f else -90f, sweep, false)
                moonPath.close()
            }
            p.color = Color.parseColor("#FEF9C3")
            canvas.drawPath(moonPath, p)
        }

        val groundY = if (isWide) 216f else 284f
        val charX = if (isWide) 128f else 125f

        // 2. Floating ground shadow
        p.color = Color.argb(150, 124, 45, 18)
        canvas.drawOval(RectF(18f, groundY - 12f, logicalW - 18f, groundY + 24f), p)
        p.color = Color.argb(165, 180, 83, 9)
        canvas.drawOval(RectF(36f, groundY - 9f, logicalW - 36f, groundY + 18f), p)

        // 3. Saguaro cactus
        p.color = Color.parseColor("#183226")
        val cX = charX - 84f
        canvas.drawRoundRect(RectF(cX, groundY - 140f, cX + 20f, groundY + 4f), 10f, 10f, p)
        canvas.drawRoundRect(RectF(cX + 16f, groundY - 82f, cX + 42f, groundY - 68f), 6f, 6f, p)
        canvas.drawRoundRect(RectF(cX + 30f, groundY - 110f, cX + 42f, groundY - 70f), 6f, 6f, p)

        // 4. Campfire logs / smoke (day) / flame (night)
        val fireX = charX + 162f
        val fireY = groundY + 2f
        p.color = Color.argb(140, 28, 25, 23)
        canvas.drawOval(RectF(fireX - 30f, fireY - 7f, fireX + 30f, fireY + 7f), p)
        p.strokeWidth = 6.5f
        p.strokeCap = Paint.Cap.ROUND
        p.color = Color.parseColor("#451A03")
        canvas.drawLine(fireX - 24f, fireY, fireX + 22f, fireY - 7f, p)
        p.color = Color.parseColor("#3B1502")
        canvas.drawLine(fireX - 20f, fireY - 7f, fireX + 20f, fireY + 2f, p)

        val extraCount = woodCount.coerceAtMost(6)
        p.strokeWidth = 3.8f
        p.color = Color.parseColor("#92400E")
        for (i in 0 until extraCount) {
            val dx = (i % 3 - 1) * 8f
            val dy = (i / 3) * -6f - 8f
            canvas.drawLine(fireX - 18f + dx, fireY + dy, fireX + 16f + dx, fireY + dy - 5f, p)
        }

        if (isDay) {
            p.style = Paint.Style.FILL
            p.color = Color.argb(110, 226, 232, 240)
            canvas.drawCircle(fireX, fireY - 22f, 6f, p)
            p.color = Color.argb(75, 203, 213, 225)
            canvas.drawCircle(fireX + 6f, fireY - 36f, 8f, p)
        } else {
            p.shader = RadialGradient(
                fireX, fireY - 20f, 82f,
                intArrayOf(Color.argb(180, 254, 240, 138), Color.argb(110, 251, 146, 60), Color.TRANSPARENT),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(fireX, fireY - 20f, 82f, p)
            p.shader = null
            p.style = Paint.Style.FILL
            val flameOuter = Path().apply {
                moveTo(fireX, fireY)
                cubicTo(fireX - 22f, fireY - 8f, fireX - 24f, fireY - 34f, fireX, fireY - 68f)
                cubicTo(fireX + 24f, fireY - 34f, fireX + 22f, fireY - 8f, fireX, fireY)
                close()
            }
            p.color = Color.parseColor("#DC2626")
            canvas.drawPath(flameOuter, p)
            val flameCore = Path().apply {
                moveTo(fireX, fireY - 2f)
                cubicTo(fireX - 12f, fireY - 8f, fireX - 12f, fireY - 24f, fireX, fireY - 42f)
                cubicTo(fireX + 12f, fireY - 24f, fireX + 12f, fireY - 8f, fireX, fireY - 2f)
                close()
            }
            p.color = Color.parseColor("#FEF08A")
            canvas.drawPath(flameCore, p)
        }

        // 5. Jarrito de Barro con Espuma de Pulque
        val cupX = charX + 94f
        val cupY = groundY - 26f
        p.color = Color.argb(110, 0, 0, 0)
        canvas.drawOval(RectF(cupX - 2f, cupY + 26f, cupX + 26f, cupY + 34f), p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 3.2f
        p.color = Color.parseColor("#9A3412")
        canvas.drawOval(RectF(cupX + 20f, cupY + 8f, cupX + 30f, cupY + 22f), p)
        p.style = Paint.Style.FILL
        p.color = Color.parseColor("#C2410C")
        canvas.drawRoundRect(RectF(cupX, cupY + 6f, cupX + 24f, cupY + 30f), 8f, 8f, p)
        p.color = Color.parseColor("#FEF3C7")
        canvas.drawCircle(cupX + 6f, cupY + 18f, 1.3f, p)
        canvas.drawCircle(cupX + 12f, cupY + 19f, 1.3f, p)
        canvas.drawCircle(cupX + 18f, cupY + 18f, 1.3f, p)
        p.color = Color.WHITE
        canvas.drawCircle(cupX + 7f, cupY + 4f, 4f, p)
        canvas.drawCircle(cupX + 12f, cupY + 2f, 4.6f, p)
        canvas.drawCircle(cupX + 17f, cupY + 4f, 3.8f, p)

        // 6. Character (Poncho, zigzag, sneakers, Mexican sombrero)
        val poncho = Path().apply {
            moveTo(charX - 58f, groundY + 4f)
            quadTo(charX - 38f, groundY - 62f, charX - 10f, groundY - 82f)
            quadTo(charX + 20f, groundY - 84f, charX + 42f, groundY - 12f)
            quadTo(charX + 28f, groundY + 12f, charX - 58f, groundY + 4f)
            close()
        }
        p.color = Color.parseColor("#111827")
        canvas.drawPath(poncho, p)

        p.color = Color.parseColor("#EAB308")
        canvas.drawRect(charX - 18f, groundY - 26f, charX + 38f, groundY - 6f, p)
        p.color = Color.parseColor("#111827")
        canvas.drawRect(charX - 16f, groundY - 22f, charX + 36f, groundY - 10f, p)
        p.color = Color.parseColor("#DC2626")
        val zig = Path().apply {
            moveTo(charX - 14f, groundY - 11f)
            for (i in 0 until 5) {
                val zx = charX - 14f + i * 10f
                lineTo(zx + 5f, groundY - 22f)
                lineTo(zx + 10f, groundY - 11f)
            }
            close()
        }
        canvas.drawPath(zig, p)

        // Red Converse Sneakers
        p.color = Color.parseColor("#DC2626")
        canvas.drawRoundRect(RectF(charX + 4f, groundY - 10f, charX + 66f, groundY + 12f), 8f, 8f, p)
        p.color = Color.WHITE
        canvas.drawRect(charX + 4f, groundY + 6f, charX + 64f, groundY + 12f, p)
        canvas.drawCircle(charX + 60f, groundY + 2f, 8f, p)
        canvas.drawCircle(charX + 20f, groundY + 1f, 4.8f, p)
        p.color = Color.parseColor("#1E293B")
        canvas.drawCircle(charX + 20f, groundY + 1f, 1.8f, p)

        // Classic Mexican Sombrero
        canvas.save()
        canvas.translate(charX + 2f, groundY - 82f)
        canvas.rotate(10f)
        p.color = Color.parseColor("#991B1B")
        canvas.drawOval(RectF(-60f, -10f, 60f, 22f), p)
        p.color = Color.parseColor("#DC2626")
        canvas.drawOval(RectF(-58f, -12f, 58f, 18f), p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2.2f
        p.color = Color.parseColor("#FDE047")
        p.pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f)
        canvas.drawArc(RectF(-55f, -8f, 55f, 16f), 10f, 160f, false, p)
        p.pathEffect = null
        p.style = Paint.Style.FILL
        val crown = Path().apply {
            moveTo(-26f, 2f)
            cubicTo(-26f, -34f, -10f, -36f, 0f, -36f)
            cubicTo(10f, -36f, 26f, -34f, 26f, 2f)
            close()
        }
        p.color = Color.parseColor("#B91C1C")
        canvas.drawPath(crown, p)
        p.color = Color.parseColor("#F59E0B")
        canvas.drawRect(-26f, -5f, 26f, 1f, p)
        canvas.restore()

        // 7. Thought Bubble
        if (showBubble) {
            val bubbleLeft = if (isWide) 186f else 18f
            val bubbleRight = logicalW - 16f
            val bubbleTop = if (isWide) 24f else 18f
            val bubbleBottom = if (isWide) 120f else 128f

            p.color = Color.argb(245, 255, 253, 247)
            if (isWide) {
                canvas.drawCircle(charX + 46f, groundY - 112f, 5f, p)
                canvas.drawCircle(charX + 58f, groundY - 126f, 7.5f, p)
                canvas.drawCircle(charX + 74f, groundY - 138f, 10f, p)
            } else {
                canvas.drawCircle(charX + 8f, groundY - 126f, 5f, p)
                canvas.drawCircle(charX + 16f, groundY - 140f, 8f, p)
                canvas.drawCircle(charX + 26f, groundY - 154f, 10.5f, p)
            }

            p.setShadowLayer(8f, 0f, 4f, Color.argb(90, 0, 0, 0))
            canvas.drawRoundRect(RectF(bubbleLeft, bubbleTop, bubbleRight, bubbleBottom), 28f, 28f, p)
            p.clearShadowLayer()

            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1E293B")
                textSize = if (isWide) 14.5f else 15f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val authorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#B45309")
                textSize = 11.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }

            val cx = (bubbleLeft + bubbleRight) / 2f
            val maxLineWidth = (bubbleRight - bubbleLeft) - 24f
            val lines = wrapText("“${quote.text}”", textPaint, maxLineWidth, if (isWide) 3 else 4)
            var ty = bubbleTop + 26f
            for (line in lines) {
                canvas.drawText(line, cx, ty, textPaint)
                ty += 18f
            }
            canvas.drawText("${quote.author} · ${quote.id}/100", cx, bubbleBottom - 12f, authorPaint)
        }

        canvas.restore()
        return bitmap
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float, maxLines: Int): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val test = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(test) <= maxWidth) {
                current = StringBuilder(test)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(word)
                if (lines.size == maxLines - 1) break
            }
        }
        if (current.isNotEmpty() && lines.size < maxLines) {
            lines.add(current.toString())
        }
        return lines
    }
}
