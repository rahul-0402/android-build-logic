package dev.rahulghag.sample.model

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeOfDayTest {

    @Test
    fun `boundary hours map to the expected part of the day`() {
        assertEquals(TimeOfDay.EVENING, TimeOfDay.fromHour(4))
        assertEquals(TimeOfDay.MORNING, TimeOfDay.fromHour(5))
        assertEquals(TimeOfDay.MORNING, TimeOfDay.fromHour(11))
        assertEquals(TimeOfDay.AFTERNOON, TimeOfDay.fromHour(12))
        assertEquals(TimeOfDay.AFTERNOON, TimeOfDay.fromHour(16))
        assertEquals(TimeOfDay.EVENING, TimeOfDay.fromHour(17))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `hour outside 0 to 23 is rejected`() {
        TimeOfDay.fromHour(24)
    }

    @Test
    fun `greeting message combines time of day and name`() {
        val greeting = Greeting(UserName("Rahul"), TimeOfDay.MORNING)
        assertEquals("Good morning, Rahul", greeting.message)
    }
}
