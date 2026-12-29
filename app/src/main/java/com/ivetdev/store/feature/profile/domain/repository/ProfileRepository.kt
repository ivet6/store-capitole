package com.ivetdev.store.feature.profile.domain.repository

import com.ivetdev.store.feature.profile.domain.model.User

interface ProfileRepository {

    suspend fun getUserProfile(): User
}