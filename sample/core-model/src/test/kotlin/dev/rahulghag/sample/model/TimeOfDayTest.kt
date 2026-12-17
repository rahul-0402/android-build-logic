package dev.rahulghag.sample.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

class TimeOfDayTest {

    @ParameterizedTest(name = "{0}:00 is {1}")
    @CsvSource(
        "0, EVENING",
        "4, EVENING",
        "5, MORNING",
        "11, MORNING",
        "12, AFTERNOON",
        "16, AFTERNOON",
        "17, EVENING",
        "23, EVENING",
    )
    fun `hour maps to the expected part of the day`(hour: Int, expected: TimeOfDay) {
        assertEquals(expected, TimeOfDay.fromHour(hour))
    }

    @ParameterizedTest
    @ValueSource(ints = [-1, 24, 100])
    fun `hour outside 0 to 23 is rejected`(hour: Int) {
        assertThrows<IllegalArgumentException> { TimeOfDay.fromHour(hour) }
    }

    @Test
    fun `greeting message combines time of day and name`() {
        val greeting = Greeting(UserName("Rahul"), TimeOfDay.MORNING)
        assertEquals("Good morning, Rahul", greeting.message)
    }

    @Test
    fun `blank user name is rejected`() {
        assertThrows<IllegalArgumentException> { UserName("  ") }
    }
}
