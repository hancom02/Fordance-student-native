package com.fordance.student.features.saved_sessions.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.fordance.student.core.components.PagingEmptyState
import com.fordance.student.core.components.PagingErrorState
import com.fordance.student.core.components.SessionCard
import com.fordance.student.core.components.pagingAppendFooter
import com.fordance.student.core.domain.model.Session
import com.fordance.student.core.theme.FordancePrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedSessionsListScaffold(
    title: String,
    emptyMessage: String,
    pagingItems: LazyPagingItems<Session>,
    onNavigateBack: () -> Unit,
    onNavigateToSessionDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val refreshState = pagingItems.loadState.refresh
    val pullRefreshState = rememberPullToRefreshState()
    val isRefreshing = refreshState is LoadState.Loading && pagingItems.itemCount > 0

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title,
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
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { pagingItems.refresh() },
            state = pullRefreshState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                refreshState is LoadState.Loading && pagingItems.itemCount == 0 -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = FordancePrimary)
                    }
                }
                refreshState is LoadState.Error && pagingItems.itemCount == 0 -> {
                    PagingErrorState(
                        message = refreshState.error.localizedMessage
                            ?: "Không thể tải danh sách buổi học.",
                        onRetry = { pagingItems.retry() }
                    )
                }
                refreshState is LoadState.NotLoading && pagingItems.itemCount == 0 -> {
                    PagingEmptyState(message = emptyMessage)
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            count = pagingItems.itemCount,
                            key = pagingItems.itemKey { it.id }
                        ) { index ->
                            val session = pagingItems[index]
                            if (session != null) {
                                SessionCard(
                                    session = session,
                                    onClick = { onNavigateToSessionDetail(session.id) }
                                )
                            }
                        }

                        pagingAppendFooter(
                            appendState = pagingItems.loadState.append,
                            onRetry = { pagingItems.retry() }
                        )
                    }
                }
            }
        }
    }
}
