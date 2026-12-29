package com.ivetdev.store_mango.feature.profile.domain.model

data class User(
    val id: Int,
    val email: String,
    val username: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val city: String,
    val street: String,
    val streetNumber: Int,
    val zipcode: String
) {
    val fullName: String
        get() = "$firstName $lastName"
}