package com.ivetdev.store_mango.feature.profile.data.repository

import com.ivetdev.store_mango.core.network.NetworkModule
import com.ivetdev.store_mango.feature.profile.data.mapper.toDomain
import com.ivetdev.store_mango.feature.profile.domain.model.User
import com.ivetdev.store_mango.feature.profile.domain.repository.ProfileRepository

class ProfileRepositoryImpl : ProfileRepository {

    private val api = NetworkModule.profileApi

    override suspend fun getUserProfile(): User {
        return api.getUserProfile().toDomain()
    }
}