package dev.rahulghag.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.rahulghag.sample.greeting.GreetingRoute
import dev.rahulghag.sample.greeting.GreetingViewModel
import java.time.LocalTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                val viewModel: GreetingViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer { GreetingViewModel(currentHour = { LocalTime.now().hour }) }
                    },
                )
                GreetingRoute(viewModel)
            }
        }
    }
}
