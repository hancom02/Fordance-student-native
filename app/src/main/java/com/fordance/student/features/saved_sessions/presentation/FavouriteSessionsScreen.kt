package com.fordance.student.features.saved_sessions.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.collectAsLazyPagingItems

@Composable
fun FavouriteSessionsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSessionDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavouriteSessionsViewModel = hiltViewModel()
) {
    val pagingItems = viewModel.sessionsPagingFlow.collectAsLazyPagingItems()
    SavedSessionsListScaffold(
        title = "Buổi học yêu thích",
        emptyMessage = "Bạn chưa lưu buổi học yêu thích nào.",
        pagingItems = pagingItems,
        onNavigateBack = onNavigateBack,
        onNavigateToSessionDetail = onNavigateToSessionDetail,
        modifier = modifier
    )
}
