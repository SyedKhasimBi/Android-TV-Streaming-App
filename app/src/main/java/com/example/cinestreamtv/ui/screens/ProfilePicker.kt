package com.example.cinestreamtv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.Card
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.example.cinestreamtv.data.local.RoomProfileRepository
import com.example.cinestreamtv.domain.model.Profile
import com.example.cinestreamtv.ui.UiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ProfilePicker(
    profileRepository: RoomProfileRepository,
    onProfileSelected: (Profile) -> Unit
) {
    var profilesState by remember { mutableStateOf<UiState<List<Profile>>>(UiState.Loading) }
    var showAddForm by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var selectedAvatar by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    val avatarColors = listOf(
        Color(0xFF7C4DFF),
        Color(0xFF00BFA5),
        Color(0xFFFF6D00),
        Color(0xFF2979FF)
    )

    suspend fun loadProfiles() {
        profilesState = UiState.Loading
        val result = profileRepository.getAllProfiles()
        if (result is UiState.Empty) {
            profileRepository.addProfile("Rahul", 0)
            profileRepository.addProfile("Guest", 1)
            profilesState = profileRepository.getAllProfiles()
        } else {
            profilesState = result
        }
    }

    LaunchedEffect(Unit) {
        loadProfiles()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0E17)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "Who's Watching?",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(32.dp))

            when (val state = profilesState) {
                is UiState.Loading -> CircularProgressIndicator(color = Color(0xFF7C4DFF))
                is UiState.Error -> Text(text = state.message, color = Color.Red)
                is UiState.Empty -> Text(text = "No profiles found", color = Color.Gray)
                is UiState.Success -> {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        items(state.data) { profile ->
                            Card(
                                onClick = { onProfileSelected(profile) },
                                modifier = Modifier.size(width = 160.dp, height = 200.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFF161B29))
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(84.dp)
                                            .background(
                                                avatarColors[profile.avatarId % avatarColors.size],
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = profile.name.take(1).uppercase(),
                                            fontSize = 32.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = profile.name,
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (!showAddForm) {
                Button(onClick = { showAddForm = true }) {
                    Text(text = "+ Add Profile")
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        singleLine = true,
                        placeholder = { Text("Enter profile name", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (newName.isNotBlank()) {
                                scope.launch {
                                    profileRepository.addProfile(
                                        newName.trim(),
                                        (selectedAvatar + 1) % avatarColors.size
                                    )
                                    selectedAvatar++
                                    newName = ""
                                    showAddForm = false
                                    loadProfiles()
                                }
                            }
                        }
                    ) {
                        Text(text = "Save Profile")
                    }
                }
            }
        }
    }
}