package dev.rahulghag.sample.greeting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.rahulghag.sample.model.Greeting
import dev.rahulghag.sample.model.TimeOfDay
import dev.rahulghag.sample.model.UserName
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GreetingUiState(
    val name: String = "",
    val isLoading: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

sealed interface GreetingIntent {
    data class NameChanged(val name: String) : GreetingIntent
    data object Submit : GreetingIntent
}

/**
 * Small MVI-style state holder: intents in, a single immutable state out.
 * [currentHour] is a suspend function so tests control both the value and the timing.
 */
class GreetingViewModel(private val currentHour: suspend () -> Int) : ViewModel() {

    private val _state = MutableStateFlow(GreetingUiState())
    val state: StateFlow<GreetingUiState> = _state.asStateFlow()

    fun onIntent(intent: GreetingIntent) {
        when (intent) {
            is GreetingIntent.NameChanged -> _state.update { it.copy(name = intent.name, error = null) }
            GreetingIntent.Submit -> submit()
        }
    }

    private fun submit() {
        val name = _state.value.name
        if (name.isBlank()) {
            _state.update { it.copy(error = "Enter a name", message = null) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val greeting = Greeting(UserName(name.trim()), TimeOfDay.fromHour(currentHour()))
            _state.update { it.copy(isLoading = false, message = greeting.message) }
        }
    }
}
