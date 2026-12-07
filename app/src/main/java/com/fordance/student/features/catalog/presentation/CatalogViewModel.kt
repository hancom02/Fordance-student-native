package com.fordance.student.features.catalog.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.core.domain.model.CatalogFilter
import com.fordance.student.core.domain.model.DanceClass
import com.fordance.student.core.domain.model.Instructor
import com.fordance.student.core.domain.model.Session
import com.fordance.student.features.catalog.domain.repository.CatalogRepository
import com.fordance.student.features.catalog.domain.usecase.CatalogTab
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")
    private val filterFlow = MutableStateFlow(CatalogFilter())

    private val debouncedQueryFlow = searchQueryFlow
        .debounce(300L)
        .distinctUntilChanged()

    val sessionsPagingFlow: Flow<PagingData<Session>> =
        combine(debouncedQueryFlow, filterFlow) { query, filter -> query to filter }
            .flatMapLatest { (query, filter) ->
                catalogRepository.getSessionsPagingFlow(query, filter)
            }
            .cachedIn(viewModelScope)

    val classesPagingFlow: Flow<PagingData<DanceClass>> =
        combine(debouncedQueryFlow, filterFlow) { query, filter -> query to filter }
            .flatMapLatest { (query, filter) ->
                catalogRepository.getClassesPagingFlow(query, filter)
            }
            .cachedIn(viewModelScope)

    val instructorsPagingFlow: Flow<PagingData<Instructor>> =
        debouncedQueryFlow
            .flatMapLatest { query ->
                catalogRepository.getInstructorsPagingFlow(query)
            }
            .cachedIn(viewModelScope)

    init {
        loadInstructors()
    }

    private fun loadInstructors() {
        viewModelScope.launch {
            when (val result = catalogRepository.getInstructors()) {
                is ResultWrapper.Success -> {
                    _uiState.update { it.copy(availableInstructors = result.data) }
                }
                else -> Unit
            }
        }
    }

    fun onEvent(event: CatalogUiEvent) {
        when (event) {
            is CatalogUiEvent.TabSelected -> {
                if (_uiState.value.selectedTab != event.tab) {
                    val emptyFilter = CatalogFilter()
                    _uiState.update {
                        it.copy(
                            selectedTab = event.tab,
                            searchQuery = "",
                            filter = emptyFilter
                        )
                    }
                    searchQueryFlow.value = ""
                    filterFlow.value = emptyFilter
                }
            }
            is CatalogUiEvent.SearchQueryChanged -> {
                _uiState.update { it.copy(searchQuery = event.query) }
                searchQueryFlow.value = event.query
            }
            is CatalogUiEvent.FilterApplied -> {
                _uiState.update { it.copy(filter = event.filter) }
                filterFlow.value = event.filter
            }
            is CatalogUiEvent.FilterSheetToggled -> {
                _uiState.update { it.copy(isFilterSheetOpen = !it.isFilterSheetOpen) }
            }
            is CatalogUiEvent.ResetFilter -> {
                val emptyFilter = CatalogFilter()
                _uiState.update { it.copy(filter = emptyFilter) }
                filterFlow.value = emptyFilter
            }
        }
    }
}
