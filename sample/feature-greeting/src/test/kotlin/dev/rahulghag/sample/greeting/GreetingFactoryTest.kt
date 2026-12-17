package dev.rahulghag.sample.greeting

import org.junit.Assert.assertEquals
import org.junit.Test

class GreetingFactoryTest {

    @Test
    fun `creates an evening greeting late at night`() {
        val greeting = GreetingFactory.create(name = "Rahul", hourOfDay = 23)
        assertEquals("Good evening, Rahul", greeting.message)
    }
}
