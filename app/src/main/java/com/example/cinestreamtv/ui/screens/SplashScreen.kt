package com.example.cinestreamtv.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.tv.material3.Button
import androidx.tv.material3.Text
import com.example.cinestreamtv.ui.theme.Dimension
import androidx.tv.material3.ExperimentalTvMaterial3Api

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SplashScreen(onNext: () -> Unit) {
    Column(
        modifier = Modifier.padding(
            horizontal = Dimension.HorizontalPadding,
            vertical = Dimension.VerticalPadding
        )
    ) {
        Text(text = "Splash")
        Button(onClick = onNext) {
            Text(text = "next")
        }
        Button(onClick = onNext) {
            Text(text = "back")
        }
    }
}