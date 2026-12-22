package consumer.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import consumer.core.Counter

@Composable
fun CounterText(counter: Counter, modifier: Modifier = Modifier) {
    Label { Text(text = "Count: ${counter.increment()}", modifier = modifier) }
}

// Internal, so it must not show up in api/ui.api.
@Composable
internal fun Label(content: @Composable () -> Unit) {
    content()
}
