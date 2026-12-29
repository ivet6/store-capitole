package com.ivetdev.store_mango.feature.profile.data.repository

import com.ivetdev.store_mango.core.network.NetworkModule
import com.ivetdev.store_mango.feature.profile.data.mapper.toDomain
import com.ivetdev.store_mango.feature.profile.data.remote.ProfileApi
import com.ivetdev.store_mango.feature.profile.domain.model.User
import com.ivetdev.store_mango.feature.profile.domain.repository.ProfileRepository

class ProfileRepositoryImpl(
    private val api: ProfileApi = NetworkModule.profileApi
) : ProfileRepository {

    override suspend fun getUserProfile(): User {
        return api.getUserProfile().toDomain()
    }
}