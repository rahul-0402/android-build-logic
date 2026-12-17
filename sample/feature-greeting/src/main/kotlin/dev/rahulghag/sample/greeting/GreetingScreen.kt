package dev.rahulghag.sample.greeting

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.rahulghag.sample.model.Greeting
import dev.rahulghag.sample.model.TimeOfDay
import dev.rahulghag.sample.model.UserName

@Composable
fun GreetingScreen(
    name: String,
    hourOfDay: Int,
    modifier: Modifier = Modifier,
) {
    val greeting = GreetingFactory.create(name, hourOfDay)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = greeting.message, style = MaterialTheme.typography.headlineSmall)
    }
}

internal object GreetingFactory {
    fun create(name: String, hourOfDay: Int): Greeting =
        Greeting(UserName(name), TimeOfDay.fromHour(hourOfDay))
}

@Preview(showBackground = true)
@Composable
private fun GreetingScreenPreview() {
    MaterialTheme {
        GreetingScreen(name = "Rahul", hourOfDay = 9)
    }
}
