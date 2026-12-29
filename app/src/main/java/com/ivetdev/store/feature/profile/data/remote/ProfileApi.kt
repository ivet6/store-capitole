package com.ivetdev.store.feature.profile.data.remote

import com.ivetdev.store.feature.profile.data.remote.dto.UserDto
import retrofit2.http.GET

interface ProfileApi {

    @GET("users/8")
    suspend fun getUserProfile(): UserDto
}