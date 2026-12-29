package com.ivetdev.store_mango.feature.profile.domain.repository

import com.ivetdev.store_mango.feature.profile.domain.model.User

interface ProfileRepository {

    suspend fun getUserProfile(): User
}