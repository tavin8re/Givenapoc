package com.givenapoc.ljsjgs

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface

internal class FlightArt {
    var contentScaleY = 1f
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val bold = Typeface.create("sans-serif-black", Typeface.NORMAL)
    private val medium = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    private val mono = Typeface.create("monospace", Typeface.BOLD)
    private val palettes = listOf(
        Palette("VERGE", 0xFFBDFEA8, 0xFFFF987B, 0xFF203D33),
        Palette("AFTERGLOW", 0xFFFFDAA2, 0xFFFF8B9F, 0xFF493038),
        Palette("UNDERTOW", 0xFFA8EEFF, 0xFF83A7FF, 0xFF163F51),
        Palette("ECLIPSE", 0xFFE5C1FF, 0xFFFB9AEA, 0xFF3C2B56)
    )

    fun draw(c: Canvas, screen: Screen, flight: Flight, best: Int, record: Boolean, buttons: List<GameButton>) {
        val p = if (screen == Screen.HOME || screen == Screen.GUIDE) palettes[0] else palettes[flight.sector % palettes.size]
        when (screen) {
            Screen.HOME -> home(c, best, p)
            Screen.GUIDE -> guide(c, p)
            else -> {
                field(c, flight, best, p)
                if (screen == Screen.PAUSE || screen == Screen.RESULT) panel(c, screen, flight, best, record, p)
            }
        }
        buttons.forEach { button(c, it, p.accent) }
    }

    private fun background(c: Canvas, p: Palette) {
        paint.shader = LinearGradient(0f, 0f, 576f, 1024f, BACKGROUND, p.tone, Shader.TileMode.CLAMP)
        c.drawRect(c.clipBounds, paint)
        paint.shader = null
    }

    private fun home(c: Canvas, best: Int, p: Palette) {
        background(c, p)
        diamond(c, 56f, 69f, 9f, p.accent)
        label(c, "GIVENAPOC", 77f, 76f, 15f, TEXT)
        label(c, "ONE TOUCH ARCADE", 48f, 164f, 14f, p.accent)
        text(c, "Givenapoc", 43f, 237f, 68f, TEXT, bold)
        text(c, "Two tracks. One tap.", 48f, 286f, 25f, TEXT, medium)
        text(c, "Find your path through the gates.", 48f, 320f, 19f, MUTED)
        val box = RectF(48f, 360f, 528f, 710f)
        round(c, box, 24f, 0xFF142820.toInt())
        stroke(c, box, 24f, 0xFF456552.toInt())
        c.save(); c.clipRect(box)
        for (x in 72..520 step 32) line(c, x.toFloat(), 360f, x.toFloat(), 710f, 0x224E9C75)
        for (y in 376..710 step 32) line(c, 48f, y.toFloat(), 528f, y.toFloat(), 0x224E9C75)
        line(c, 180f, 390f, 180f, 680f, 0x666EA585, 2f)
        line(c, 396f, 390f, 396f, 680f, 0x666EA585, 2f)
        gateShape(c, 48f, 425f, 288f, 472f, p.hazard)
        gateShape(c, 288f, 577f, 528f, 624f, p.hazard)
        line(c, 180f, 658f, 180f, 606f, p.accent, 3f)
        line(c, 180f, 606f, 396f, 531f, p.accent, 3f)
        line(c, 396f, 531f, 396f, 404f, p.accent, 3f)
        craft(c, 396f, 532f, p.accent)
        c.restore()
        label(c, "PERSONAL BEST", 48f, 961f, 13f, MUTED)
        text(c, score(best), 528f, 966f, 25f, TEXT, bold, Paint.Align.RIGHT)
    }

    private fun guide(c: Canvas, p: Palette) {
        background(c, p)
        label(c, "THE BASICS", 48f, 78f, 14f, p.accent)
        text(c, "How to play", 44f, 153f, 56f, TEXT, bold)
        text(c, "A little timing goes a long way.", 48f, 194f, 20f, MUTED)
        val box = RectF(48f, 228f, 528f, 526f)
        round(c, box, 22f, 0xFF142820.toInt()); stroke(c, box, 22f, 0xFF456552.toInt())
        line(c, 180f, 255f, 180f, 500f, 0x666EA585, 2f)
        line(c, 396f, 255f, 396f, 500f, 0x666EA585, 2f)
        gateShape(c, 48f, 290f, 288f, 337f, p.hazard)
        line(c, 180f, 478f, 180f, 420f, p.accent, 3f)
        line(c, 180f, 420f, 396f, 370f, p.accent, 3f)
        line(c, 396f, 370f, 396f, 270f, p.accent, 3f)
        craft(c, 180f, 455f, p.accent)
        instruction(c, "01", "Tap anywhere", "Switch between the two tracks.", 584f, p.accent)
        instruction(c, "02", "Find the opening", "Fly through the clear side of each gate.", 674f, p.accent)
        instruction(c, "03", "Keep going", "Clear gates and beat your best.", 764f, p.accent)
    }

    private fun instruction(c: Canvas, n: String, heading: String, detail: String, y: Float, color: Int) {
        label(c, n, 48f, y, 16f, color)
        text(c, heading, 100f, y, 24f, TEXT, medium)
        text(c, detail, 100f, y + 29f, 18f, MUTED)
    }

    private fun field(c: Canvas, f: Flight, best: Int, p: Palette) {
        background(c, p)
        label(c, "GATES", 42f, 57f, 13f, MUTED)
        text(c, score(f.score), 40f, 104f, 48f, TEXT, bold)
        label(c, "BEST ${score(best)}", 156f, 100f, 13f, MUTED)
        val top = 140f; val bottom = 895f
        c.save(); c.clipRect(34f, top, 542f, bottom)
        rect(c, 34f, top, 542f, bottom, 0x44202F2B)
        for (x in 58..542 step 44) line(c, x.toFloat(), top, x.toFloat(), bottom, alpha(p.accent, 20))
        for (i in 0..18) {
            val y = top + i * 46f
            line(c, 34f, y, 542f, y, alpha(p.accent, 20))
        }
        val leftTrack = trackX(Track.UPPER.y); val rightTrack = trackX(Track.LOWER.y)
        rect(c, trackX(f.track.y) - 46f, top, trackX(f.track.y) + 46f, bottom, alpha(p.accent, 12))
        line(c, leftTrack, top, leftTrack, bottom, alpha(p.accent, 65), 2f)
        line(c, rightTrack, top, rightTrack, bottom, alpha(p.accent, 65), 2f)
        line(c, 288f, top, 288f, bottom, alpha(p.accent, 35))
        for (gate in f.gates) {
            val y = gateY(gate.position - f.distance)
            if (y > top - 60f && y < bottom + 60f) {
                val l = if (gate.blocked == Track.UPPER) 34f else trackX(gate.end)
                val r = if (gate.blocked == Track.UPPER) trackX(gate.end) else 542f
                gateShape(c, l, y - 49f, r, y, p.hazard)
                if (!gate.cleared) diamond(c, trackX(gate.blocked.opposite().y), y - 24f, 9f, p.accent)
            }
        }
        craft(c, trackX(f.y), 745f, if (f.impact == null) p.accent else p.hazard)
        c.restore()
        line(c, 34f, top, 34f, bottom, alpha(p.accent, 100), 2f)
        line(c, 542f, top, 542f, bottom, alpha(p.accent, 100), 2f)
        label(c, "SECTOR ${score(f.sector + 1)}  /  ${p.name}", 42f, 940f, 13f, p.accent)
        text(c, "Tap anywhere to switch", 42f, 979f, 20f, TEXT, medium)
    }

    private fun trackX(y: Float) = 288f + (y - DIVIDER_Y) * 1.12f
    private fun gateY(x: Float) = 745f - (x - CRAFT_X) * .70f

    private fun gateShape(c: Canvas, l: Float, t: Float, r: Float, b: Float, color: Int) {
        rect(c, l, t, r, b, alpha(color, 42))
        line(c, l, t, r, t, alpha(color, 150), 2f)
        line(c, l, b, r, b, color, 5f)
        var x = l + 10f
        while (x < r - 10f) { line(c, x, b - 8f, (x + 25f).coerceAtMost(r - 3f), t + 8f, alpha(color, 85), 1.5f); x += 26f }
    }

    private fun panel(c: Canvas, screen: Screen, f: Flight, best: Int, record: Boolean, p: Palette) {
        rect(c, 0f, 0f, 576f, 1024f, 0xC5091118.toInt())
        val box = if (screen == Screen.PAUSE) RectF(54f, 300f, 522f, 730f) else RectF(54f, 268f, 522f, 773f)
        round(c, box, 24f, 0xFF14221F.toInt()); stroke(c, box, 24f, alpha(p.accent, 120))
        if (screen == Screen.PAUSE) {
            text(c, "TAKE A BREATH", 288f, 365f, 14f, p.accent, mono, Paint.Align.CENTER)
            text(c, "Run paused", 288f, 437f, 50f, TEXT, bold, Paint.Align.CENTER)
            text(c, "${score(f.score)} gates cleared", 288f, 484f, 22f, MUTED, medium, Paint.Align.CENTER)
        } else {
            text(c, if (record) "NEW PERSONAL BEST" else "GATE CONTACT", 288f, 331f, 14f, if (record) p.accent else p.hazard, mono, Paint.Align.CENTER)
            text(c, "Run over", 288f, 401f, 54f, TEXT, bold, Paint.Align.CENTER)
            text(c, "GATES", 190f, 464f, 14f, MUTED, mono, Paint.Align.CENTER)
            text(c, "BEST", 386f, 464f, 14f, MUTED, mono, Paint.Align.CENTER)
            text(c, score(f.score), 190f, 525f, 50f, p.accent, bold, Paint.Align.CENTER)
            text(c, score(best), 386f, 525f, 50f, TEXT, bold, Paint.Align.CENTER)
        }
    }

    private fun button(c: Canvas, b: GameButton, accent: Int) {
        round(c, b.bounds, 14f, if (b.primary) accent else 0xFF23332F.toInt())
        if (!b.primary) stroke(c, b.bounds, 14f, 0xFF526B5D.toInt())
        text(c, b.label, b.bounds.centerX(), b.bounds.centerY() + 7f, if (b.action == Control.SOUND || b.action == Control.PAUSE) 17f else 22f, if (b.primary) 0xFF12211A.toInt() else TEXT, medium, Paint.Align.CENTER)
    }

    private fun craft(c: Canvas, x: Float, y: Float, color: Int) {
        c.save()
        c.scale(1f, contentScaleY, x, y)
        paint.color = alpha(color, 70); paint.style = Paint.Style.STROKE; paint.strokeWidth = 2f; c.drawCircle(x, y, 31f, paint); paint.style = Paint.Style.FILL
        poly(c, color, x, y - 25f, x + 19f, y + 17f, x, y + 9f, x - 19f, y + 17f)
        poly(c, 0xFF243E39.toInt(), x, y - 13f, x + 9f, y + 9f, x, y + 4f, x - 9f, y + 9f)
        c.restore()
    }
    private fun diamond(c: Canvas, x: Float, y: Float, s: Float, color: Int) = poly(c, color, x, y - s, x + s, y, x, y + s, x - s, y)
    private fun poly(c: Canvas, color: Int, vararg points: Float) { paint.color = color; paint.style = Paint.Style.FILL; path.reset(); path.moveTo(points[0], points[1]); for (i in 2 until points.size step 2) path.lineTo(points[i], points[i+1]); path.close(); c.drawPath(path, paint) }
    private fun rect(c: Canvas, l: Float, t: Float, r: Float, b: Float, color: Int) { paint.color = color; paint.style = Paint.Style.FILL; c.drawRect(l,t,r,b,paint) }
    private fun round(c: Canvas, r: RectF, radius: Float, color: Int) { paint.color = color; paint.style = Paint.Style.FILL; c.drawRoundRect(r, radius, radius, paint) }
    private fun stroke(c: Canvas, r: RectF, radius: Float, color: Int) { paint.color = color; paint.style = Paint.Style.STROKE; paint.strokeWidth = 1.5f; c.drawRoundRect(r, radius, radius, paint); paint.style = Paint.Style.FILL }
    private fun line(c: Canvas, x: Float, y: Float, x2: Float, y2: Float, color: Int, width: Float = 1f) { paint.color = color; paint.style = Paint.Style.STROKE; paint.strokeWidth = width; c.drawLine(x,y,x2,y2,paint); paint.style = Paint.Style.FILL }
    private fun label(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int) = text(c, s, x, y, size, color, mono)
    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int, font: Typeface = Typeface.DEFAULT, align: Paint.Align = Paint.Align.LEFT) {
        paint.color = color; paint.style = Paint.Style.FILL; paint.typeface = font; paint.textSize = size; paint.textAlign = align
        c.save()
        c.scale(1f, contentScaleY, x, y)
        c.drawText(s, x, y, paint)
        c.restore()
    }
    private fun alpha(color: Int, a: Int) = (color and 0x00FFFFFF) or (a shl 24)
    private fun score(n: Int) = n.toString().padStart(2, '0')
    private class Palette(val name: String, accent: Long, hazard: Long, tone: Long) { val accent = accent.toInt(); val hazard = hazard.toInt(); val tone = tone.toInt() }
    companion object { const val BACKGROUND = 0xFF0C1118.toInt(); private const val TEXT = 0xFFF0F5E9.toInt(); private const val MUTED = 0xFFA7B8AF.toInt() }
}
