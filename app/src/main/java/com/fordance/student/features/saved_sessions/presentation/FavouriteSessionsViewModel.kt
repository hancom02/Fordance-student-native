package com.fordance.student.features.saved_sessions.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.fordance.student.core.common.ContentSyncBus
import com.fordance.student.core.common.ContentSyncEvent
import com.fordance.student.core.domain.model.Session
import com.fordance.student.features.saved_sessions.domain.usecase.GetFavouriteSessionsPagingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavouriteSessionsViewModel @Inject constructor(
    private val getFavouriteSessionsPagingUseCase: GetFavouriteSessionsPagingUseCase,
    private val contentSyncBus: ContentSyncBus
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val sessionsPagingFlow: Flow<PagingData<Session>> =
        refreshTrigger
            .flatMapLatest { getFavouriteSessionsPagingUseCase() }
            .cachedIn(viewModelScope)

    init {
        viewModelScope.launch {
            contentSyncBus.events.collect { event ->
                if (event is ContentSyncEvent.SessionFavoriteChanged) {
                    refreshTrigger.update { it + 1 }
                }
            }
        }
    }
}
