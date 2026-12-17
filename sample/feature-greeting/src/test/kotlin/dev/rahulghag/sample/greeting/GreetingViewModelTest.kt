package dev.rahulghag.sample.greeting

import app.cash.turbine.test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class GreetingViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcher = MainDispatcherExtension()

    @Test
    fun `submit shows loading, then the greeting for the current hour`() = runTest(mainDispatcher.dispatcher) {
        val hour = CompletableDeferred<Int>()
        val viewModel = GreetingViewModel(currentHour = { hour.await() })

        viewModel.state.test {
            assertEquals(GreetingUiState(), awaitItem())

            viewModel.onIntent(GreetingIntent.NameChanged("Rahul"))
            assertEquals("Rahul", awaitItem().name)

            viewModel.onIntent(GreetingIntent.Submit)
            assertTrue(awaitItem().isLoading)

            hour.complete(9)
            val done = awaitItem()
            assertEquals(false, done.isLoading)
            assertEquals("Good morning, Rahul", done.message)
        }
    }

    @Test
    fun `submitting a blank name shows an error and never asks for the hour`() = runTest(mainDispatcher.dispatcher) {
        var hourRequested = false
        val viewModel = GreetingViewModel(currentHour = {
            hourRequested = true
            9
        })

        viewModel.onIntent(GreetingIntent.NameChanged("   "))
        viewModel.onIntent(GreetingIntent.Submit)

        assertEquals("Enter a name", viewModel.state.value.error)
        assertEquals(false, hourRequested)
    }

    @Test
    fun `editing the name clears a previous error`() = runTest(mainDispatcher.dispatcher) {
        val viewModel = GreetingViewModel(currentHour = { 9 })
        viewModel.onIntent(GreetingIntent.Submit)

        viewModel.onIntent(GreetingIntent.NameChanged("R"))

        assertEquals(null, viewModel.state.value.error)
    }
}
