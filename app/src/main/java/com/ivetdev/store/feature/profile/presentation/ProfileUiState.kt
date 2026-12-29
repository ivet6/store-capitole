package com.ivetdev.store.feature.profile.presentation

import com.ivetdev.store.feature.profile.domain.model.User

sealed interface ProfileUiState {

    data object Loading : ProfileUiState

    data class Success(
        val user: User
    ) : ProfileUiState

    data object Error : ProfileUiState
}