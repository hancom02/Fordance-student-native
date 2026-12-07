package com.fordance.student.features.catalog.presentation

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.fordance.student.core.components.ClassCard
import com.fordance.student.core.components.InstructorCard
import com.fordance.student.core.components.PagingEmptyState
import com.fordance.student.core.components.PagingErrorState
import com.fordance.student.core.components.SessionCard
import com.fordance.student.core.components.TagChip
import com.fordance.student.core.components.pagingAppendFooter
import com.fordance.student.core.theme.FordancePrimary
import com.fordance.student.core.theme.TextPrimary
import com.fordance.student.features.catalog.domain.usecase.CatalogTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    onNavigateToSessionDetail: (Long) -> Unit = {},
    onNavigateToClassDetail: (Long) -> Unit = {},
    onNavigateToInstructorDetail: (String) -> Unit = {},
    viewModel: CatalogViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sessionsPagingItems = viewModel.sessionsPagingFlow.collectAsLazyPagingItems()
    val classesPagingItems = viewModel.classesPagingFlow.collectAsLazyPagingItems()
    val instructorsPagingItems = viewModel.instructorsPagingFlow.collectAsLazyPagingItems()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 16.dp)
    ) {
        // Title
        Text(
            text = "HOME",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                fontSize = 24.sp
            ),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )

        // Tab Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CatalogTab.entries.forEach { tab ->
                val isSelected = uiState.selectedTab == tab
                TagChip(
                    text = tab.name,
                    selected = isSelected,
                    onClick = { viewModel.onEvent(CatalogUiEvent.TabSelected(tab)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Search Input Bar
        SearchInputBar(
            query = uiState.searchQuery,
            onQueryChange = { query -> viewModel.onEvent(CatalogUiEvent.SearchQueryChanged(query)) },
            placeholder = when (uiState.selectedTab) {
                CatalogTab.SESSIONS -> "Search sessions..."
                CatalogTab.CLASSES -> "Search classes..."
                CatalogTab.INSTRUCTORS -> "Search instructors..."
            },
            onFilterClick = if (uiState.selectedTab != CatalogTab.INSTRUCTORS) {
                { viewModel.onEvent(CatalogUiEvent.FilterSheetToggled) }
            } else null,
            hasActiveFilter = !uiState.filter.isEmpty
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Content Area
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            when (uiState.selectedTab) {
                CatalogTab.SESSIONS -> {
                    PaginatedCatalogList(
                        pagingItems = sessionsPagingItems,
                        emptyMessage = "No sessions found matching your search or filters.",
                        itemKeySelector = { it.id }
                    ) { session ->
                        SessionCard(
                            session = session,
                            onClick = { onNavigateToSessionDetail(session.id) }
                        )
                    }
                }
                CatalogTab.CLASSES -> {
                    PaginatedCatalogList(
                        pagingItems = classesPagingItems,
                        emptyMessage = "No dance classes found matching your search or filters.",
                        itemKeySelector = { it.id }
                    ) { danceClass ->
                        ClassCard(
                            danceClass = danceClass,
                            onClick = { onNavigateToClassDetail(danceClass.id) }
                        )
                    }
                }
                CatalogTab.INSTRUCTORS -> {
                    PaginatedCatalogList(
                        pagingItems = instructorsPagingItems,
                        emptyMessage = "No instructors found.",
                        itemKeySelector = { it.id }
                    ) { instructor ->
                        InstructorCard(
                            instructor = instructor,
                            onClick = { onNavigateToInstructorDetail(instructor.id) }
                        )
                    }
                }
            }
        }
    }

    // Filter Bottom Sheet
    if (uiState.isFilterSheetOpen) {
        FilterBottomSheet(
            initialFilter = uiState.filter,
            instructors = uiState.availableInstructors,
            onDismissRequest = { viewModel.onEvent(CatalogUiEvent.FilterSheetToggled) },
            onApplyFilter = { newFilter -> viewModel.onEvent(CatalogUiEvent.FilterApplied(newFilter)) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T : Any> PaginatedCatalogList(
    pagingItems: LazyPagingItems<T>,
    emptyMessage: String,
    itemKeySelector: (T) -> Any,
    itemContent: @Composable (T) -> Unit
) {
    val refreshState = pagingItems.loadState.refresh
    val pullRefreshState = rememberPullToRefreshState()
    val isRefreshing = refreshState is LoadState.Loading && pagingItems.itemCount > 0

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { pagingItems.refresh() },
        state = pullRefreshState,
        modifier = Modifier.fillMaxSize()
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
                    message = refreshState.error.localizedMessage ?: "Failed to load catalog.",
                    onRetry = { pagingItems.retry() }
                )
            }
            refreshState is LoadState.NotLoading && pagingItems.itemCount == 0 -> {
                PagingEmptyState(message = emptyMessage)
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    items(
                        count = pagingItems.itemCount,
                        key = pagingItems.itemKey(itemKeySelector)
                    ) { index ->
                        val item = pagingItems[index]
                        if (item != null) {
                            itemContent(item)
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
