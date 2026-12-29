package com.ivetdev.store_mango.feature.profile.domain.usecase

import com.ivetdev.store_mango.feature.profile.domain.model.User
import com.ivetdev.store_mango.feature.profile.domain.repository.ProfileRepository

class GetUserProfileUseCase(
    private val repository: ProfileRepository
) {

    suspend operator fun invoke(): User {
        return repository.getUserProfile()
    }
}