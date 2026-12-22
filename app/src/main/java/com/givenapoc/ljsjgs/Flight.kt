package com.givenapoc.ljsjgs

import kotlin.math.min
import kotlin.random.Random

internal const val FIELD_TOP = 116f
internal const val FIELD_BOTTOM = 486f
internal const val DIVIDER_Y = 301f
internal const val CRAFT_X = 254f
internal const val GATE_WIDTH = 70f
internal const val GATES_PER_SECTOR = 5

internal enum class Track(val y: Float) {
    UPPER(205f),
    LOWER(397f);

    fun opposite() = if (this == UPPER) LOWER else UPPER
}

internal data class Gate(val position: Float, val blocked: Track, val reach: Float, var cleared: Boolean = false) {
    val end get() = if (blocked == Track.UPPER) DIVIDER_Y + reach else DIVIDER_Y - reach
}

internal enum class FlightEvent { NONE, CLEAR, IMPACT }

internal class Flight(seed: Int) {
    private val random = Random(seed)
    private var gateNumber = 0
    private var nextGate = 895f
    private var previousTrack = Track.UPPER

    val gates = ArrayDeque<Gate>()
    var track = Track.LOWER
        private set
    var y = track.y
        private set
    var distance = 0f
        private set
    var score = 0
        private set
    var impact: Gate? = null
        private set

    val sector get() = score / GATES_PER_SECTOR
    val speed get() = min(400f, 240f + sector * 20f + score * 1.5f)

    init {
        prepareGates()
    }

    fun flip() {
        track = track.opposite()
        y = track.y
    }

    fun advance(step: Float): FlightEvent {
        distance += speed * step

        var event = FlightEvent.NONE
        for (gate in gates) {
            val x = gate.position - distance
            val overlaps = x < CRAFT_X + 18f && x + GATE_WIDTH > CRAFT_X - 18f
            val blocked = when (gate.blocked) {
                Track.UPPER -> y - 14f < gate.end
                Track.LOWER -> y + 14f > gate.end
            }
            if (overlaps && blocked) {
                impact = gate
                return FlightEvent.IMPACT
            }
            if (!gate.cleared && x + GATE_WIDTH < CRAFT_X - 18f) {
                gate.cleared = true
                score++
                event = FlightEvent.CLEAR
            }
        }
        while (gates.isNotEmpty() && gates.first().position < distance - 160f) {
            gates.removeFirst()
        }
        prepareGates()
        return event
    }

    private fun prepareGates() {
        while (nextGate <= distance + 1560f) {
            val track = when (gateNumber) {
                0 -> Track.UPPER
                1 -> Track.LOWER
                2 -> Track.UPPER
                3 -> Track.UPPER
                4 -> Track.LOWER
                else -> if (random.nextInt(5) < 3) previousTrack.opposite() else previousTrack
            }
            val level = gateNumber / GATES_PER_SECTOR
            val reach = min(31f, level * 4f + if (gateNumber < 4) 0f else random.nextInt(0, 10).toFloat())
            gates.addLast(Gate(nextGate, track, reach))
            previousTrack = track
            gateNumber++
            nextGate += 500f - min(40f, level * 6f) + random.nextInt(-18, 19)
        }
    }

}
