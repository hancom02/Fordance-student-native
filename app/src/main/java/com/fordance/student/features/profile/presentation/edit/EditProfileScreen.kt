package com.fordance.student.features.profile.presentation.edit

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.fordance.student.core.components.FordancePrimaryButton
import com.fordance.student.core.components.PagingErrorState
import com.fordance.student.core.theme.ErrorColor
import com.fordance.student.core.theme.FordancePrimary
import com.fordance.student.core.theme.FordanceStroke
import com.fordance.student.core.theme.TextPrimary
import com.fordance.student.core.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { selectedUri ->
        if (selectedUri != null) {
            viewModel.onEvent(EditProfileUiEvent.AvatarPicked(selectedUri))
        }
    }

    LaunchedEffect(uiState.feedbackMessage) {
        val message = uiState.feedbackMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.onEvent(EditProfileUiEvent.FeedbackDismissed)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Chỉnh sửa hồ sơ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = FordancePrimary)
                    }
                }
                !uiState.loadError.isNullOrBlank() -> {
                    PagingErrorState(
                        message = uiState.loadError!!,
                        onRetry = { viewModel.onEvent(EditProfileUiEvent.RetryLoad) }
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Avatar Picker
                        val avatarModel: Any? = uiState.pendingAvatarPreviewUri
                            ?: uiState.avatarUrl.takeIf { it.isNotBlank() }

                        Box(
                            modifier = Modifier
                                .size(112.dp)
                                .clickable(enabled = !uiState.isUploadingAvatar) {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(108.dp)
                                    .clip(CircleShape)
                                    .background(FordancePrimary.copy(alpha = 0.14f))
                                    .border(2.dp, FordancePrimary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (avatarModel != null) {
                                    AsyncImage(
                                        model = avatarModel,
                                        contentDescription = "Ảnh đại diện",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Ảnh đại diện",
                                        tint = FordancePrimary,
                                        modifier = Modifier.size(52.dp)
                                    )
                                }

                                if (uiState.isUploadingAvatar) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.45f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            modifier = Modifier.size(32.dp),
                                            strokeWidth = 3.dp
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(FordancePrimary)
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Đổi ảnh đại diện",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (uiState.isUploadingAvatar) "Đang tải ảnh lên..." else "Chạm để đổi ảnh đại diện",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Name
                        ProfileTextField(
                            label = "Họ và tên *",
                            value = uiState.name,
                            onValueChange = { viewModel.onEvent(EditProfileUiEvent.NameChanged(it)) },
                            placeholder = "Nhập tên hiển thị",
                            isError = !uiState.nameError.isNullOrBlank(),
                            supportingText = uiState.nameError
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Email (Read-only)
                        ProfileTextField(
                            label = "Email",
                            value = uiState.email,
                            onValueChange = {},
                            placeholder = "",
                            enabled = false
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Phone
                        ProfileTextField(
                            label = "Số điện thoại",
                            value = uiState.phone,
                            onValueChange = { viewModel.onEvent(EditProfileUiEvent.PhoneChanged(it)) },
                            placeholder = "Nhập số điện thoại",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Prize
                        ProfileTextField(
                            label = "Thành tích / Giải thưởng",
                            value = uiState.prize,
                            onValueChange = { viewModel.onEvent(EditProfileUiEvent.PrizeChanged(it)) },
                            placeholder = "Chia sẻ thành tích vũ đạo của bạn",
                            singleLine = false,
                            minLines = 2
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Introduce
                        ProfileTextField(
                            label = "Giới thiệu bản thân",
                            value = uiState.introduce,
                            onValueChange = { viewModel.onEvent(EditProfileUiEvent.IntroduceChanged(it)) },
                            placeholder = "Viết đôi dòng về phong cách nhảy bạn yêu thích",
                            singleLine = false,
                            minLines = 3
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        FordancePrimaryButton(
                            text = "Lưu thay đổi",
                            onClick = { viewModel.onEvent(EditProfileUiEvent.SaveClicked) },
                            enabled = !uiState.isUploadingAvatar && !uiState.isSaving,
                            isLoading = uiState.isSaving
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minLines: Int = 1,
    isError: Boolean = false,
    supportingText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            ),
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(text = placeholder) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            isError = isError,
            supportingText = if (!supportingText.isNullOrBlank()) {
                { Text(text = supportingText, color = ErrorColor) }
            } else null,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FordancePrimary,
                unfocusedBorderColor = FordanceStroke,
                cursorColor = FordancePrimary
            )
        )
    }
}
