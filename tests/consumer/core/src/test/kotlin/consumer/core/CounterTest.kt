package consumer.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CounterTest {
    @Test
    fun `increments from zero`() {
        val counter = Counter()
        counter.increment()
        assertEquals(2, counter.increment())
    }
}
