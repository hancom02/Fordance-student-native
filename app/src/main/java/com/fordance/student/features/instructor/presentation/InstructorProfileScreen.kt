package com.fordance.student.features.instructor.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import com.fordance.student.core.components.ClassCard
import com.fordance.student.core.components.PagingEmptyState
import com.fordance.student.core.components.PagingErrorState
import com.fordance.student.core.components.SessionCard
import com.fordance.student.core.components.pagingAppendFooter
import com.fordance.student.core.domain.model.InstructorDetail
import com.fordance.student.core.theme.FordancePrimary
import com.fordance.student.core.theme.FordancePrimaryDark
import com.fordance.student.core.theme.TextPrimary
import com.fordance.student.core.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstructorProfileScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSessionDetail: (Long) -> Unit,
    onNavigateToClassDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InstructorProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sessionsPagingItems = viewModel.sessionsPagingFlow.collectAsLazyPagingItems()
    val classesPagingItems = viewModel.classesPagingFlow.collectAsLazyPagingItems()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = (uiState as? InstructorProfileUiState.Success)?.instructor?.name
                            ?.ifBlank { "Hồ sơ giảng viên" } ?: "Hồ sơ giảng viên",
                        maxLines = 1,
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
            when (val state = uiState) {
                is InstructorProfileUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = FordancePrimary)
                    }
                }
                is InstructorProfileUiState.Error -> {
                    PagingErrorState(
                        message = state.message,
                        onRetry = { viewModel.loadInstructorDetail() }
                    )
                }
                is InstructorProfileUiState.Success -> {
                    val instructor = state.instructor
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 32.dp)
                    ) {
                        item(key = "instructor_header") {
                            InstructorHeaderSection(instructor = instructor)
                        }

                        if (instructor.introduce.isNotBlank()) {
                            item(key = "instructor_bio") {
                                InstructorInfoCard(
                                    title = "Giới thiệu",
                                    body = instructor.introduce
                                )
                            }
                        }

                        if (instructor.prize.isNotBlank()) {
                            item(key = "instructor_prize") {
                                InstructorInfoCard(
                                    title = "Thành tích & Giải thưởng",
                                    body = instructor.prize,
                                    showTrophy = true
                                )
                            }
                        }

                        item(key = "instructor_tabs") {
                            Spacer(modifier = Modifier.height(12.dp))
                            TabRow(
                                selectedTabIndex = state.selectedTab.ordinal,
                                containerColor = MaterialTheme.colorScheme.background,
                                contentColor = FordancePrimary
                            ) {
                                Tab(
                                    selected = state.selectedTab == InstructorTab.SESSIONS,
                                    onClick = { viewModel.onTabSelected(InstructorTab.SESSIONS) },
                                    text = {
                                        Text(
                                            text = "Sessions (${instructor.sessionsCount})",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                )
                                Tab(
                                    selected = state.selectedTab == InstructorTab.CLASSES,
                                    onClick = { viewModel.onTabSelected(InstructorTab.CLASSES) },
                                    text = {
                                        Text(
                                            text = "Classes (${instructor.classesCount})",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        when (state.selectedTab) {
                            InstructorTab.SESSIONS -> {
                                val refreshState = sessionsPagingItems.loadState.refresh
                                when {
                                    refreshState is LoadState.Loading && sessionsPagingItems.itemCount == 0 -> {
                                        item(key = "sessions_loading") {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 32.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(color = FordancePrimary)
                                            }
                                        }
                                    }
                                    refreshState is LoadState.Error && sessionsPagingItems.itemCount == 0 -> {
                                        item(key = "sessions_error") {
                                            PagingErrorState(
                                                message = refreshState.error.localizedMessage
                                                    ?: "Không thể tải buổi học.",
                                                onRetry = { sessionsPagingItems.retry() }
                                            )
                                        }
                                    }
                                    refreshState is LoadState.NotLoading && sessionsPagingItems.itemCount == 0 -> {
                                        item(key = "sessions_empty") {
                                            PagingEmptyState(
                                                message = "Giảng viên này chưa có buổi học nào."
                                            )
                                        }
                                    }
                                    else -> {
                                        items(
                                            count = sessionsPagingItems.itemCount,
                                            key = sessionsPagingItems.itemKey { "session_${it.id}" }
                                        ) { index ->
                                            val session = sessionsPagingItems[index]
                                            if (session != null) {
                                                SessionCard(
                                                    session = session,
                                                    onClick = { onNavigateToSessionDetail(session.id) },
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                        pagingAppendFooter(
                                            appendState = sessionsPagingItems.loadState.append,
                                            onRetry = { sessionsPagingItems.retry() }
                                        )
                                    }
                                }
                            }
                            InstructorTab.CLASSES -> {
                                val refreshState = classesPagingItems.loadState.refresh
                                when {
                                    refreshState is LoadState.Loading && classesPagingItems.itemCount == 0 -> {
                                        item(key = "classes_loading") {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 32.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(color = FordancePrimary)
                                            }
                                        }
                                    }
                                    refreshState is LoadState.Error && classesPagingItems.itemCount == 0 -> {
                                        item(key = "classes_error") {
                                            PagingErrorState(
                                                message = refreshState.error.localizedMessage
                                                    ?: "Không thể tải khóa học.",
                                                onRetry = { classesPagingItems.retry() }
                                            )
                                        }
                                    }
                                    refreshState is LoadState.NotLoading && classesPagingItems.itemCount == 0 -> {
                                        item(key = "classes_empty") {
                                            PagingEmptyState(
                                                message = "Giảng viên này chưa có khóa học nào."
                                            )
                                        }
                                    }
                                    else -> {
                                        items(
                                            count = classesPagingItems.itemCount,
                                            key = classesPagingItems.itemKey { "class_${it.id}" }
                                        ) { index ->
                                            val danceClass = classesPagingItems[index]
                                            if (danceClass != null) {
                                                ClassCard(
                                                    danceClass = danceClass,
                                                    onClick = { onNavigateToClassDetail(danceClass.id) },
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                        pagingAppendFooter(
                                            appendState = classesPagingItems.loadState.append,
                                            onRetry = { classesPagingItems.retry() }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InstructorHeaderSection(instructor: InstructorDetail) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(FordancePrimaryDark, FordancePrimary)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(3.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (instructor.avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = instructor.avatarUrl,
                        contentDescription = instructor.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = instructor.name,
                        tint = FordancePrimary,
                        modifier = Modifier.size(52.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = instructor.name.ifBlank { instructor.username },
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                fontSize = 22.sp
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        if (instructor.username.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "@${instructor.username}",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun InstructorInfoCard(
    title: String,
    body: String,
    showTrophy: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (showTrophy) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = FordancePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}
