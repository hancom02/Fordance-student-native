package com.fordance.student.features.instructor.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.core.domain.model.DanceClass
import com.fordance.student.core.domain.model.Session
import com.fordance.student.features.instructor.domain.usecase.GetInstructorClassesPagingUseCase
import com.fordance.student.features.instructor.domain.usecase.GetInstructorDetailUseCase
import com.fordance.student.features.instructor.domain.usecase.GetInstructorSessionsPagingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InstructorProfileViewModel @Inject constructor(
    private val getInstructorDetailUseCase: GetInstructorDetailUseCase,
    getInstructorSessionsPagingUseCase: GetInstructorSessionsPagingUseCase,
    getInstructorClassesPagingUseCase: GetInstructorClassesPagingUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val instructorId: String = checkNotNull(savedStateHandle["instructorId"])

    private val _uiState = MutableStateFlow<InstructorProfileUiState>(InstructorProfileUiState.Loading)
    val uiState: StateFlow<InstructorProfileUiState> = _uiState.asStateFlow()

    val sessionsPagingFlow: Flow<PagingData<Session>> =
        getInstructorSessionsPagingUseCase(instructorId).cachedIn(viewModelScope)

    val classesPagingFlow: Flow<PagingData<DanceClass>> =
        getInstructorClassesPagingUseCase(instructorId).cachedIn(viewModelScope)

    init {
        loadInstructorDetail()
    }

    fun loadInstructorDetail() {
        viewModelScope.launch {
            _uiState.value = InstructorProfileUiState.Loading
            when (val result = getInstructorDetailUseCase(instructorId)) {
                is ResultWrapper.Success -> {
                    _uiState.value = InstructorProfileUiState.Success(instructor = result.data)
                }
                is ResultWrapper.Error -> {
                    _uiState.value = InstructorProfileUiState.Error(result.message)
                }
                is ResultWrapper.Loading -> Unit
            }
        }
    }

    fun onTabSelected(tab: InstructorTab) {
        _uiState.update { state ->
            if (state is InstructorProfileUiState.Success) {
                state.copy(selectedTab = tab)
            } else {
                state
            }
        }
    }
}
