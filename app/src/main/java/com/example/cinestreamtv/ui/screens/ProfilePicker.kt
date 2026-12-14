package com.example.cinestreamtv.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.tv.material3.Border
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.example.cinestreamtv.R
import com.example.cinestreamtv.data.local.RoomProfileRepository
import com.example.cinestreamtv.domain.model.Profile
import com.example.cinestreamtv.ui.UiState
import com.example.cinestreamtv.ui.components.AppButton
import com.example.cinestreamtv.ui.components.AvatarCatalog
import com.example.cinestreamtv.ui.components.EmptyState
import com.example.cinestreamtv.ui.components.ErrorState
import com.example.cinestreamtv.ui.components.LoadingState
import com.example.cinestreamtv.ui.theme.AppAccent
import com.example.cinestreamtv.ui.theme.AppAccentLight
import com.example.cinestreamtv.ui.theme.AppAccentTwo
import com.example.cinestreamtv.ui.theme.AppBackground
import com.example.cinestreamtv.ui.theme.AppBorder
import com.example.cinestreamtv.ui.theme.AppError
import com.example.cinestreamtv.ui.theme.AppSilver
import com.example.cinestreamtv.ui.theme.AppSurface
import com.example.cinestreamtv.ui.theme.AppSurfaceVariant
import com.example.cinestreamtv.ui.theme.TextHint
import com.example.cinestreamtv.ui.theme.TextMuted
import com.example.cinestreamtv.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val FrameWidth = 4.dp
private val PreviewRingBrush = Brush.linearGradient(listOf(AppAccent, AppAccentLight, AppAccentTwo))

/**
 * Round avatar that can be focused and clicked.
 *
 * The frame is the Card's own border, so it is part of the surface that gets scaled on focus
 * and always grows together with the avatar.
 *  - Focused: silver frame, avatar zooms.
 *  - Selected (not focused): white frame.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun AvatarCard(
    avatarId: Int,
    diameter: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    name: String? = null,
    selected: Boolean = false,
    focusedScale: Float = 1.1f
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Card(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = CardDefaults.shape(CircleShape),
            scale = CardDefaults.scale(focusedScale = focusedScale),
            border = CardDefaults.border(
                border = if (selected) {
                    Border(BorderStroke(FrameWidth, TextPrimary), shape = CircleShape)
                } else {
                    Border.None
                },
                focusedBorder = Border(BorderStroke(FrameWidth, AppSilver), shape = CircleShape)
            ),
            modifier = modifier.size(diameter)
        ) {
            Image(
                painter = painterResource(AvatarCatalog.forId(avatarId)),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppSurfaceVariant)
            )
        }

        if (name != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = name,
                color = if (focused) TextPrimary else TextMuted,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (focused) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1
            )
        }
    }
}

/**
 * Confirmation shown in its own window, so it can never end up off-screen
 * and D-pad focus stays inside it. Focus starts on Cancel (the safe choice).
 */
@Composable
private fun DeleteProfileDialog(
    profileName: String,
    error: String?,
    isDeleting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        val cancelFocus = remember { FocusRequester() }
        LaunchedEffect(Unit) {
            delay(100)
            runCatching { cancelFocus.requestFocus() }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(AppSurface)
                .padding(horizontal = 32.dp, vertical = 24.dp)
        ) {
            Text(
                text = "Delete $profileName?",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "This also removes their list and watch progress.",
                color = TextMuted
            )
            error?.let {
                Spacer(Modifier.height(8.dp))
                Text(text = it, color = AppError)
            }
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                AppButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    modifier = Modifier.focusRequester(cancelFocus)
                )
                AppButton(
                    text = if (isDeleting) "Deleting..." else "Delete",
                    onClick = onConfirm
                )
            }
        }
    }
}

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
    var isSaving by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var manageMode by remember { mutableStateOf(false) }
    var profileToDelete by remember { mutableStateOf<Profile?>(null) }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val firstProfileFocus = remember { FocusRequester() }
    val nameFieldFocus = remember { FocusRequester() }
    val avatarFocus = remember { FocusRequester() }

    suspend fun loadProfiles() {
        profilesState = UiState.Loading
        val result = profileRepository.getAllProfiles()
        profilesState = result
        if (result is UiState.Empty) showAddForm = true
    }

    fun submitProfile() {
        if (isSaving) return
        val name = newName.trim()
        val existing = (profilesState as? UiState.Success)?.data.orEmpty()
        if (name.isBlank()) {
            formError = "Please enter a name"
            return
        }
        if (existing.any { it.name.equals(name, ignoreCase = true) }) {
            formError = "That name is already used"
            return
        }

        scope.launch {
            isSaving = true
            formError = null
            keyboardController?.hide()
            when (val result = profileRepository.addProfile(name, selectedAvatar)) {
                is UiState.Success<*> -> {
                    newName = ""
                    showAddForm = false
                    loadProfiles()
                }
                is UiState.Error -> formError = result.message
                else -> formError = "Could not save the profile"
            }
            isSaving = false
        }
    }

    fun confirmDelete(profile: Profile) {
        if (isDeleting) return
        scope.launch {
            isDeleting = true
            formError = null
            when (val r = profileRepository.deleteProfile(profile.id)) {
                is UiState.Error -> formError = r.message
                else -> {
                    profileToDelete = null
                    manageMode = false
                    loadProfiles()
                }
            }
            isDeleting = false
        }
    }

    LaunchedEffect(Unit) { loadProfiles() }

    LaunchedEffect(profilesState, showAddForm) {
        delay(100)
        runCatching {
            if (showAddForm) {
                nameFieldFocus.requestFocus()
            } else if (profilesState is UiState.Success) {
                firstProfileFocus.requestFocus()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
        contentAlignment = Alignment.Center
    ) {
        // Soft glow behind the content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(AppAccentLight.copy(alpha = 0.12f), Color.Transparent)
                    )
                )
        )

        // verticalScroll: if the content is taller than the screen (e.g. the keyboard is open),
        // D-pad focus scrolls the focused item into view instead of pushing it off-screen.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp)
        ) {
            // Logo is hidden on the form to keep everything (incl. Save) on screen
            if (!showAddForm) {
                Image(
                    painter = painterResource(R.drawable.tv_logo),
                    contentDescription = null,
                    modifier = Modifier
                        .height(56.dp)
                        .aspectRatio(425f / 351f)
                )
                Spacer(Modifier.height(16.dp))
            }
            Text(
                text = if (showAddForm) "Create a Profile" else "Who's Watching?",
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = when {
                    showAddForm -> "Pick a name and an avatar"
                    manageMode -> "Choose a profile to delete"
                    else -> "Choose a profile to continue"
                },
                color = TextMuted,
                fontSize = 16.sp
            )
            Spacer(Modifier.height(if (showAddForm) 16.dp else 24.dp))

            if (!showAddForm) {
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
                        // Vertical padding leaves room for the focus zoom
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(28.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            itemsIndexed(state.data, key = { _, p -> p.id }) { index, profile ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    AvatarCard(
                                        avatarId = profile.avatarId,
                                        diameter = 150.dp,
                                        name = profile.name,
                                        onClick = {
                                            if (manageMode) {
                                                formError = null
                                                profileToDelete = profile
                                            } else {
                                                onProfileSelected(profile)
                                            }
                                        },
                                        modifier = if (index == 0) Modifier.focusRequester(firstProfileFocus)
                                        else Modifier
                                    )

                                    if (manageMode) {
                                        Spacer(Modifier.height(12.dp))
                                        AppButton(
                                            text = "Delete",
                                            onClick = {
                                                formError = null
                                                profileToDelete = profile
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    AppButton(
                        text = "+  Add Profile",
                        onClick = {
                            formError = null
                            manageMode = false
                            showAddForm = true
                        }
                    )
                    if (profilesState is UiState.Success) {
                        AppButton(
                            text = if (manageMode) "Done" else "Manage Profiles",
                            onClick = { manageMode = !manageMode }
                        )
                    }
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Live preview of the chosen avatar
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .border(4.dp, PreviewRingBrush, CircleShape)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(AppSurfaceVariant)
                    ) {
                        Image(
                            painter = painterResource(AvatarCatalog.forId(selectedAvatar)),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = newName,
                        onValueChange = {
                            newName = it
                            if (formError != null) formError = null
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        placeholder = { Text("Enter profile name", color = TextHint) },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                keyboardController?.hide()
                                avatarFocus.requestFocus()
                            }
                        ),
                        modifier = Modifier
                            .width(360.dp)
                            .focusRequester(nameFieldFocus)
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionDown) {
                                    keyboardController?.hide()
                                    focusManager.moveFocus(FocusDirection.Down)
                                    true
                                } else false
                            },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = AppAccentLight,
                            unfocusedBorderColor = AppBorder,
                            cursorColor = AppAccentLight,
                            focusedContainerColor = AppSurface,
                            unfocusedContainerColor = AppSurface
                        )
                    )

                    Spacer(Modifier.height(12.dp))
                    Text(text = "Choose an avatar", color = TextMuted, fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(vertical = 6.dp)
                    ) {
                        (0 until AvatarCatalog.count).forEach { index ->
                            AvatarCard(
                                avatarId = index,
                                diameter = 64.dp,
                                selected = index == selectedAvatar,
                                onClick = { selectedAvatar = index },
                                modifier = if (index == selectedAvatar) Modifier.focusRequester(avatarFocus)
                                else Modifier
                            )
                        }
                    }

                    formError?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(text = it, color = AppError)
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        AppButton(
                            text = if (isSaving) "Saving..." else "Save Profile",
                            onClick = { submitProfile() },
                        )
                        if (profilesState is UiState.Success) {
                            AppButton(
                                text = "Cancel",
                                onClick = {
                                    formError = null
                                    newName = ""
                                    showAddForm = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    profileToDelete?.let { p ->
        DeleteProfileDialog(
            profileName = p.name,
            error = formError,
            isDeleting = isDeleting,
            onConfirm = { confirmDelete(p) },
            onDismiss = {
                profileToDelete = null
                formError = null
            }
        )
    }
}