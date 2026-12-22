package com.givenapoc.ljsjgs

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Build
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.FrameLayout
import kotlin.math.roundToInt
import kotlin.random.Random

internal const val STAGE_WIDTH = 576f
internal const val STAGE_HEIGHT = 1024f

internal enum class Screen { HOME, GUIDE, FLIGHT, PAUSE, RESULT }
internal enum class Cue { CHANGE, CLEAR, IMPACT }
internal enum class Control { PLAY, GUIDE, SOUND, PAUSE, RESUME, HOME, RETRY }

internal data class GameButton(val action: Control, val label: String, val bounds: RectF, val primary: Boolean = false)

@SuppressLint("ViewConstructor")
internal class GameLayout(context: Context, private val playSound: (Cue) -> Unit) : FrameLayout(context) {
    private val preferences = context.getSharedPreferences("flight_records", Context.MODE_PRIVATE)
    private val art = FlightArt()
    private val surface = FlightView(context)
    private val controls = mutableListOf<Button>()
    private var safeLeft = 0
    private var safeTop = 0
    private var safeRight = 0
    private var safeBottom = 0
    private var stageScaleX = 1f
    private var stageScaleY = 1f
    private var stageX = 0f
    private var stageY = 0f
    private var frameActive = false
    private var lastFrame = 0L
    private var accumulator = 0f

    private var screen = Screen.HOME
    private var flight = Flight(0)
    private var best = preferences.getInt("best", 0)
    private var muted = preferences.getBoolean("muted", false)
    private var record = false
    private var buttons = emptyList<GameButton>()

    val isFlying get() = screen == Screen.FLIGHT

    init {
        addView(surface)
        setOnApplyWindowInsetsListener { _, insets ->
            applySafeArea(insets)
            insets
        }
        show(Screen.HOME)
    }

    private fun applySafeArea(insets: WindowInsets) {
        if (Build.VERSION.SDK_INT >= 28) {
            val cutout = insets.displayCutout
            safeLeft = cutout?.safeInsetLeft ?: 0
            safeTop = cutout?.safeInsetTop ?: 0
            safeRight = cutout?.safeInsetRight ?: 0
            safeBottom = cutout?.safeInsetBottom ?: 0
            requestLayout()
        }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        val safeWidth = width - safeLeft - safeRight
        val safeHeight = height - safeTop - safeBottom
        stageScaleX = safeWidth / STAGE_WIDTH
        stageScaleY = safeHeight / STAGE_HEIGHT
        stageX = safeLeft.toFloat()
        stageY = safeTop.toFloat()
        surface.layout(0, 0, width, height)
        for ((index, control) in controls.withIndex()) {
            val bounds = buttons[index].bounds
            control.layout(
                (stageX + bounds.left * stageScaleX).roundToInt(),
                (stageY + bounds.top * stageScaleY).roundToInt(),
                (stageX + bounds.right * stageScaleX).roundToInt(),
                (stageY + bounds.bottom * stageScaleY).roundToInt()
            )
        }
    }

    fun setForeground(active: Boolean) {
        frameActive = active
        lastFrame = 0L
        if (!active && isFlying) show(Screen.PAUSE)
        if (active) surface.invalidate()
    }

    fun back() {
        when (screen) {
            Screen.FLIGHT -> show(Screen.PAUSE)
            Screen.PAUSE -> show(Screen.FLIGHT)
            Screen.GUIDE, Screen.RESULT -> show(Screen.HOME)
            Screen.HOME -> Unit
        }
    }

    fun flip() {
        if (!isFlying) return
        flight.flip()
        sound(Cue.CHANGE)
    }

    private fun sound(cue: Cue) {
        if (!muted) playSound(cue)
    }

    private fun start() {
        flight = Flight(Random.nextInt())
        record = false
        show(Screen.FLIGHT)
    }

    private fun activate(action: Control) {
        when (action) {
            Control.PLAY, Control.RETRY -> start()
            Control.GUIDE -> show(Screen.GUIDE)
            Control.SOUND -> {
                muted = !muted
                preferences.edit().putBoolean("muted", muted).apply()
                sound(Cue.CHANGE)
                show(Screen.HOME)
            }
            Control.PAUSE -> show(Screen.PAUSE)
            Control.RESUME -> show(Screen.FLIGHT)
            Control.HOME -> show(Screen.HOME)
        }
    }

    private fun show(next: Screen) {
        screen = next
        accumulator = 0f
        lastFrame = 0L
        buttons = when (screen) {
            Screen.HOME -> listOf(
                button(Control.PLAY, "Start run", 48f, 758f, 528f, 832f, true),
                button(Control.GUIDE, "How to play", 48f, 846f, 528f, 914f),
                button(Control.SOUND, if (muted) "Sound off" else "Sound on", 390f, 42f, 528f, 96f)
            )
            Screen.GUIDE -> listOf(
                button(Control.PLAY, "Start run", 48f, 826f, 528f, 900f, true),
                button(Control.HOME, "Back", 48f, 914f, 528f, 982f)
            )
            Screen.FLIGHT -> listOf(button(Control.PAUSE, "Pause", 414f, 40f, 534f, 96f))
            Screen.PAUSE -> listOf(
                button(Control.RESUME, "Resume", 82f, 545f, 494f, 613f, true),
                button(Control.HOME, "Main menu", 82f, 627f, 494f, 695f)
            )
            Screen.RESULT -> listOf(
                button(Control.RETRY, "Try again", 82f, 589f, 494f, 657f, true),
                button(Control.HOME, "Main menu", 82f, 671f, 494f, 739f)
            )
        }
        controls.forEach(::removeView)
        controls.clear()
        for (spec in buttons) {
            val button = Button(context).apply {
                text = spec.label
                setTextColor(Color.TRANSPARENT)
                elevation = 0f
                stateListAnimator = null
                val mask = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = 14f
                }
                background = RippleDrawable(ColorStateList.valueOf(0x55FFFFFF), null, mask)
                setOnClickListener { activate(spec.action) }
            }
            controls.add(button)
            addView(button)
        }
        surface.isClickable = isFlying
        surface.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        surface.contentDescription = when (screen) {
            Screen.HOME -> "Givenapoc. Best score $best."
            Screen.GUIDE -> "Tap anywhere during flight to swap tracks. Fly through the open track to clear each gate."
            Screen.FLIGHT -> "Flight. Tap to swap tracks."
            Screen.PAUSE -> "Run paused. Gates cleared: ${flight.score}."
            Screen.RESULT -> "Run over. Gates cleared: ${flight.score}. Best score: $best."
        }
        requestLayout()
        surface.invalidate()
    }

    private fun button(action: Control, label: String, l: Float, t: Float, r: Float, b: Float, primary: Boolean = false) =
        GameButton(action, label, RectF(l, t, r, b), primary)

    private fun tick() {
        val now = System.nanoTime()
        val delta = if (lastFrame == 0L) 0f else ((now - lastFrame) / 1e9f).coerceIn(0f, 0.05f)
        lastFrame = now
        if (!isFlying) return

        accumulator += delta
        while (accumulator >= STEP) {
            accumulator -= STEP
            when (flight.advance(STEP)) {
                FlightEvent.CLEAR -> {
                    if (flight.score > best) {
                        best = flight.score
                        record = true
                        preferences.edit().putInt("best", best).apply()
                    }
                    sound(Cue.CLEAR)
                }
                FlightEvent.IMPACT -> {
                    sound(Cue.IMPACT)
                    show(Screen.RESULT)
                    return
                }
                FlightEvent.NONE -> Unit
            }
        }
    }

    private inner class FlightView(context: Context) : View(context) {
        init {
            setOnClickListener { flip() }
        }

        override fun onDraw(canvas: Canvas) {
            if (frameActive) tick()
            canvas.drawColor(FlightArt.BACKGROUND)
            canvas.save()
            canvas.translate(stageX, stageY)
            canvas.scale(stageScaleX, stageScaleY)
            art.contentScaleY = stageScaleX / stageScaleY
            art.draw(canvas, screen, flight, best, record, buttons)
            canvas.restore()
            if (frameActive && isFlying) postInvalidateOnAnimation()
        }
    }

    private companion object {
        const val STEP = 1f / 120f
    }
}
