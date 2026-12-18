package consumer.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import consumer.core.Counter

@Composable
fun CounterText(counter: Counter) {
    Text(text = "Count: ${counter.increment()}")
}
