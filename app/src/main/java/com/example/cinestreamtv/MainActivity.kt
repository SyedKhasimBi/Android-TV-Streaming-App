package com.example.cinestreamtv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.tv.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import com.example.cinestreamtv.ui.screens.SplashScreen
import com.example.cinestreamtv.ui.theme.CineStreamTVTheme
import com.example.cinestreamtv.ui.theme.Dimension

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CineStreamTVTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RectangleShape
                ) {
                    SplashScreen(onNext = {})
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier.padding(horizontal = Dimension.HorizontalPadding, vertical = Dimension.VerticalPadding),
        style = MaterialTheme.typography.displayMedium
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CineStreamTVTheme {
        Greeting("Android")
    }
}