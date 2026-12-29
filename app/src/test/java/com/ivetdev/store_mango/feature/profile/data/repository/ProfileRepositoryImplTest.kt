package com.ivetdev.store_mango.feature.profile.data.repository

import com.ivetdev.store_mango.feature.profile.data.remote.ProfileApi
import com.ivetdev.store_mango.feature.profile.data.remote.dto.AddressDto
import com.ivetdev.store_mango.feature.profile.data.remote.dto.NameDto
import com.ivetdev.store_mango.feature.profile.data.remote.dto.UserDto
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileRepositoryImplTest {

    @Test
    fun `getUserProfile returns mapped user from api`() = runTest {
        // Arrange
        val expectedDto = UserDto(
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

        val fakeApi = FakeProfileApi(expectedDto)
        val repository = ProfileRepositoryImpl(fakeApi)

        // Act
        val result = repository.getUserProfile()

        // Assert
        assertEquals(8, result.id)
        assertEquals("John Doe", result.fullName)
        assertEquals("test@example.com", result.email)
        assertEquals("Barcelona", result.city)
    }

    private class FakeProfileApi(
        private val userDto: UserDto
    ) : ProfileApi {

        override suspend fun getUserProfile(): UserDto {
            return userDto
        }
    }
}