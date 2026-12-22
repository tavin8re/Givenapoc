package com.givenapoc.ljsjgs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FlightTest {
    @Test
    fun stayingOnTheStartingTrackClearsTheFirstGateAndHitsTheSecond() {
        val flight = Flight(0)
        var event = FlightEvent.NONE
        repeat(1200) {
            if (event != FlightEvent.IMPACT) event = flight.advance(1f / 120f)
        }

        assertEquals(FlightEvent.IMPACT, event)
        assertEquals(1, flight.score)
        assertEquals(Track.LOWER, flight.impact?.blocked)
    }

    @Test
    fun generatedCoursesRemainTraversableAtTopSpeed() {
        for (seed in 0..15) {
            val flight = Flight(seed)
            var sectorSpeed = 0f
            repeat(18000) {
                val gate = flight.gates.first { !it.cleared }
                val timeToGate = (gate.position - flight.distance - CRAFT_X) / flight.speed
                if (gate.blocked == flight.track && timeToGate < 0.63f) flight.flip()
                assertNotEquals("Seed $seed at gate ${flight.score}", FlightEvent.IMPACT, flight.advance(1f / 120f))
                if (flight.score == 5) sectorSpeed = flight.speed
            }

            assertTrue(flight.score > 70)
            assertTrue(sectorSpeed > 240f)
            assertEquals(400f, flight.speed, 0f)
        }
    }
}
