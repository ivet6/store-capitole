package com.ivetdev.store.feature.profile.data.repository

import com.ivetdev.store.core.network.NetworkModule
import com.ivetdev.store.feature.profile.data.mapper.toDomain
import com.ivetdev.store.feature.profile.data.remote.ProfileApi
import com.ivetdev.store.feature.profile.domain.model.User
import com.ivetdev.store.feature.profile.domain.repository.ProfileRepository

class ProfileRepositoryImpl(
    private val api: ProfileApi = NetworkModule.profileApi
) : ProfileRepository {

    override suspend fun getUserProfile(): User {
        return api.getUserProfile().toDomain()
    }
}