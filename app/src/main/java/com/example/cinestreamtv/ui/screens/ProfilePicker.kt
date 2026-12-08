package com.example.cinestreamtv.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import com.example.cinestreamtv.domain.model.Profile
import com.example.cinestreamtv.data.local.RoomProfileRepository
import com.example.cinestreamtv.ui.UiState
import com.example.cinestreamtv.ui.components.EmptyState
import com.example.cinestreamtv.ui.components.ErrorState
import com.example.cinestreamtv.ui.components.LoadingState
import kotlinx.coroutines.launch
import androidx.activity.compose.BackHandler

private val ScreenBackground = Color(0xFF0B0E17)
private val CardBackground = Color(0xFF161B29)
private val Accent = Color(0xFF7C4DFF)
private val AvatarColors = listOf(
    Color(0xFF7C4DFF),
    Color(0xFF00BFA5),
    Color(0xFFFF6D00),
    Color(0xFF2979FF)
)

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
    var formError by remember { mutableStateOf<String?>(null) }
    var manageMode by remember { mutableStateOf(false) }
    var profileToDelete by remember { mutableStateOf<Profile?>(null) }
    val scope = rememberCoroutineScope()

    val firstProfileFocus = remember { FocusRequester() }
    val nameFieldFocus = remember { FocusRequester() }

    suspend fun loadProfiles() {
        profilesState = UiState.Loading
        val result = profileRepository.getAllProfiles()
        profilesState = result
        if (result is UiState.Empty) showAddForm = true
    }

    LaunchedEffect(Unit) { loadProfiles() }

    LaunchedEffect(profilesState, showAddForm) {
        runCatching {
            if (showAddForm) nameFieldFocus.requestFocus()
            else if (profilesState is UiState.Success) firstProfileFocus.requestFocus()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = if (showAddForm) "Create a Profile" else "Who's Watching?",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(32.dp))

            when (val state = profilesState) {
                is UiState.Loading -> LoadingState()
                is UiState.Error -> ErrorState(
                    message = state.message,
                    onRetry = { scope.launch { loadProfiles() } },
                    requestFocus = true
                )
                is UiState.Empty -> EmptyState(
                    message = "Create your first profile to get started"
                )
                is UiState.Success -> {
                    if (!showAddForm) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            itemsIndexed(state.data, key = { _, p -> p.id }) { index, profile ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Card(
                                        onClick = {
                                            if (manageMode) {
                                                formError = null
                                                profileToDelete = profile
                                            } else {
                                                onProfileSelected(profile)
                                            }
                                        },
                                        modifier = Modifier
                                            .size(width = 160.dp, height = 200.dp)
                                            .then(
                                                if (index == 0) Modifier.focusRequester(firstProfileFocus)
                                                else Modifier
                                            )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(CardBackground)
                                                .padding(16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(84.dp)
                                                    .background(
                                                        AvatarColors[profile.avatarId % AvatarColors.size],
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

                                    if (manageMode) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        OutlinedButton(onClick = {
                                            formError = null
                                            profileToDelete = profile
                                        }) {
                                            Text("Delete")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            profileToDelete?.let { p ->
                BackHandler { profileToDelete = null }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Delete ${p.name}? This also removes their list and progress.",
                    color = Color.White
                )
                formError?.let { Text(text = it, color = Color(0xFFFF6B6B)) }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(onClick = {
                        scope.launch {
                            when (val r = profileRepository.deleteProfile(p.id)) {
                                is UiState.Error -> formError = r.message
                                else -> {
                                    profileToDelete = null
                                    manageMode = false
                                    formError = null
                                    loadProfiles()
                                }
                            }
                        }
                    }) { Text("Delete") }
                    OutlinedButton(onClick = { profileToDelete = null }) { Text("Cancel") }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (!showAddForm) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(onClick = {
                        formError = null
                        manageMode = false
                        showAddForm = true
                    }) {
                        Text(text = "+ Add Profile")
                    }
                    if (profilesState is UiState.Success) {
                        OutlinedButton(onClick = { manageMode = !manageMode }) {
                            Text(text = if (manageMode) "Done" else "Manage Profiles")
                        }
                    }
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        singleLine = true,
                        placeholder = { Text("Enter profile name", color = Color.Gray) },
                        modifier = Modifier.focusRequester(nameFieldFocus),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Choose an avatar", color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        AvatarColors.forEachIndexed { index, color ->
                            val isChosen = index == selectedAvatar
                            Box(
                                modifier = Modifier
                                    .border(
                                        width = 3.dp,
                                        color = if (isChosen) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .padding(4.dp)
                            ) {
                                Card(
                                    onClick = { selectedAvatar = index },
                                    modifier = Modifier.size(56.dp),
                                    shape = CardDefaults.shape(CircleShape)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(color)
                                    )
                                }
                            }
                        }
                    }

                    formError?.let {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = it, color = Color(0xFFFF6B6B))
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Button(
                            onClick = {
                                val name = newName.trim()
                                val existing = (profilesState as? UiState.Success)?.data.orEmpty()
                                if (name.isBlank()) {
                                    formError = "Please enter a name"
                                } else if (existing.any { it.name.equals(name, ignoreCase = true) }) {
                                    formError = "That name is already used"
                                } else {
                                    scope.launch {
                                        when (val result = profileRepository.addProfile(name, selectedAvatar)) {
                                            is UiState.Success<*> -> {
                                                newName = ""
                                                formError = null
                                                showAddForm = false
                                                loadProfiles()
                                            }
                                            is UiState.Error -> formError = result.message
                                            else -> formError = "Could not save the profile"
                                        }
                                    }
                                }
                            }
                        ) {
                            Text(text = "Save Profile")
                        }

                        if (profilesState is UiState.Success) {
                            OutlinedButton(onClick = {
                                formError = null
                                newName = ""
                                showAddForm = false
                            }) {
                                Text(text = "Cancel")
                            }
                        }
                    }
                }
            }
        }
    }
}

