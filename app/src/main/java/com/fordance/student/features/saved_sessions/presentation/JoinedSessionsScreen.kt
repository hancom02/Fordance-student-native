package com.fordance.student.features.saved_sessions.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.collectAsLazyPagingItems

@Composable
fun JoinedSessionsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSessionDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: JoinedSessionsViewModel = hiltViewModel()
) {
    val pagingItems = viewModel.sessionsPagingFlow.collectAsLazyPagingItems()
    SavedSessionsListScaffold(
        title = "Buổi học đã tham gia",
        emptyMessage = "Bạn chưa tham gia buổi học nào. Hãy khám phá và đăng ký ngay!",
        pagingItems = pagingItems,
        onNavigateBack = onNavigateBack,
        onNavigateToSessionDetail = onNavigateToSessionDetail,
        modifier = modifier
    )
}
