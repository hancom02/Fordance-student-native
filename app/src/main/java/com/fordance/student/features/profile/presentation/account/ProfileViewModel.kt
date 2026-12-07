package com.fordance.student.features.profile.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fordance.student.core.common.ContentSyncBus
import com.fordance.student.core.common.ContentSyncEvent
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.core.datastore.UserPreferencesDataStore
import com.fordance.student.features.profile.domain.usecase.GetMyProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AccountUiState(
    val displayName: String = "Student",
    val email: String = "",
    val avatarUrl: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getMyProfileUseCase: GetMyProfileUseCase,
    private val dataStore: UserPreferencesDataStore,
    private val contentSyncBus: ContentSyncBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    init {
        observeCachedSession()
        observeSyncEvents()
        refreshProfile()
    }

    private fun observeCachedSession() {
        viewModelScope.launch {
            dataStore.userSessionFlow.collect { session ->
                if (session.isLoggedIn) {
                    _uiState.update { current ->
                        val fallbackName = session.name?.takeIf { it.isNotBlank() }
                            ?: session.username?.takeIf { it.isNotBlank() }
                            ?: session.email?.substringBefore("@")
                            ?: current.displayName
                        current.copy(
                            displayName = fallbackName,
                            email = session.email ?: current.email,
                            avatarUrl = session.avatarUrl ?: current.avatarUrl
                        )
                    }
                }
            }
        }
    }

    private fun observeSyncEvents() {
        viewModelScope.launch {
            contentSyncBus.events.collect { event ->
                if (event is ContentSyncEvent.ProfileUpdated) {
                    refreshProfile()
                }
            }
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = getMyProfileUseCase()) {
                is ResultWrapper.Success -> {
                    val user = result.data
                    _uiState.update {
                        it.copy(
                            displayName = user.displayName,
                            email = user.email,
                            avatarUrl = user.avatarUrl,
                            isLoading = false
                        )
                    }
                }
                is ResultWrapper.Error, is ResultWrapper.Loading -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }
}
