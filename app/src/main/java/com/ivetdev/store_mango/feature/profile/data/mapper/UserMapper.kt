package com.ivetdev.store_mango.feature.profile.data.mapper

import com.ivetdev.store_mango.feature.profile.data.remote.dto.UserDto
import com.ivetdev.store_mango.feature.profile.domain.model.User

fun UserDto.toDomain(): User {
    return User(
        id = id,
        email = email,
        username = username,
        firstName = name.firstname,
        lastName = name.lastname,
        phone = phone,
        city = address.city,
        street = address.street,
        streetNumber = address.number,
        zipcode = address.zipcode
    )
}