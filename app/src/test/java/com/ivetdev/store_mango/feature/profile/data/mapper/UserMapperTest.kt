package com.ivetdev.store_mango.feature.profile.data.mapper

import com.ivetdev.store_mango.feature.profile.data.remote.dto.AddressDto
import com.ivetdev.store_mango.feature.profile.data.remote.dto.NameDto
import com.ivetdev.store_mango.feature.profile.data.remote.dto.UserDto
import org.junit.Assert.assertEquals
import org.junit.Test

class UserMapperTest {

    @Test
    fun `toDomain maps UserDto to User correctly`() {
        // Arrange
        val userDto = UserDto(
            id = 8,
            email = "test@example.com",
            username = "johndoe",
            name = NameDto(
                firstname = "John",
                lastname = "Doe"
            ),
            phone = "123456789",
            address = AddressDto(
                city = "Barcelona",
                street = "Carrer Major",
                number = 25,
                zipcode = "08001"
            )
        )

        // Act
        val result = userDto.toDomain()

        // Assert
        assertEquals(8, result.id)
        assertEquals("test@example.com", result.email)
        assertEquals("johndoe", result.username)
        assertEquals("John", result.firstName)
        assertEquals("Doe", result.lastName)
        assertEquals("John Doe", result.fullName)
        assertEquals("123456789", result.phone)
        assertEquals("Barcelona", result.city)
        assertEquals("Carrer Major", result.street)
        assertEquals(25, result.streetNumber)
        assertEquals("08001", result.zipcode)
    }
}