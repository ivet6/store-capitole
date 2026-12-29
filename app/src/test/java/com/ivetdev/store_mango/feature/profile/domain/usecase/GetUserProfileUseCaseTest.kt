package com.ivetdev.store_mango.feature.profile.domain.usecase

import com.ivetdev.store_mango.feature.profile.domain.model.User
import com.ivetdev.store_mango.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetUserProfileUseCaseTest {

    @Test
    fun `invoke returns user from repository`() = runTest {
        // Arrange
        val expectedUser = User(
            id = 8,
            email = "test@example.com",
            username = "johndoe",
            firstName = "John",
            lastName = "Doe",
            phone = "123456789",
            city = "Barcelona",
            street = "Carrer Major",
            streetNumber = 25,
            zipcode = "08001"
        )

        val fakeRepository = FakeProfileRepository(expectedUser)
        val useCase = GetUserProfileUseCase(fakeRepository)

        // Act
        val result = useCase()

        // Assert
        assertEquals(expectedUser, result)
    }

    private class FakeProfileRepository(
        private val user: User
    ) : ProfileRepository {

        override suspend fun getUserProfile(): User {
            return user
        }
    }
}