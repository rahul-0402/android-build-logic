package dev.rahulghag.sample.greeting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun GreetingRoute(viewModel: GreetingViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsState()
    GreetingScreen(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}

@Composable
fun GreetingScreen(state: GreetingUiState, onIntent: (GreetingIntent) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OutlinedTextField(
            value = state.name,
            onValueChange = { onIntent(GreetingIntent.NameChanged(it)) },
            label = { Text("Your name") },
            isError = state.error != null,
            supportingText = state.error?.let { error -> { Text(error) } },
            singleLine = true,
        )
        Button(onClick = { onIntent(GreetingIntent.Submit) }, enabled = !state.isLoading) {
            Text("Greet me")
        }
        when {
            state.isLoading -> CircularProgressIndicator()
            state.message != null -> Text(state.message, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingScreenPreview() {
    MaterialTheme {
        GreetingScreen(state = GreetingUiState(name = "Rahul", message = "Good morning, Rahul"), onIntent = {})
    }
}
