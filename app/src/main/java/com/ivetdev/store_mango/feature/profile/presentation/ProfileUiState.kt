package com.ivetdev.store_mango.feature.profile.presentation

import com.ivetdev.store_mango.feature.profile.domain.model.User

sealed interface ProfileUiState {

    data object Loading : ProfileUiState

    data class Success(
        val user: User
    ) : ProfileUiState

    data object Error : ProfileUiState
}