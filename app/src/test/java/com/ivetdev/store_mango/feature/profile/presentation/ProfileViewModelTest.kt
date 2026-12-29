package com.ivetdev.store_mango.feature.profile.presentation

import com.ivetdev.store_mango.feature.profile.domain.model.User
import com.ivetdev.store_mango.feature.profile.domain.repository.ProfileRepository
import com.ivetdev.store_mango.feature.profile.domain.usecase.GetUserProfileUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Replaces the Main dispatcher with a test dispatcher.
 */
class ProfileMainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

/**
 * Unit tests for ProfileViewModel.
 */
class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = ProfileMainDispatcherRule()

    private class FakeProfileRepository(
        private val user: User,
        var shouldFail: Boolean = false
    ) : ProfileRepository {

        override suspend fun getUserProfile(): User {
            if (shouldFail) {
                throw RuntimeException("Repository error")
            }
            return user
        }
    }

    private val sampleUser = User(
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

    private fun createViewModel(
        repository: ProfileRepository = FakeProfileRepository(sampleUser)
    ): ProfileViewModel {
        return ProfileViewModel(
            getUserProfileUseCase = GetUserProfileUseCase(repository)
        )
    }

    @Test
    fun `initial state is Loading`() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val viewModel = createViewModel()

            // Assert
            assertEquals(
                ProfileUiState.Loading,
                viewModel.uiState.value
            )
        }

    @Test
    fun `loadProfile updates state to Success when user is returned`() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val viewModel = createViewModel()

            // Act
            runCurrent()

            // Assert
            assertEquals(
                ProfileUiState.Success(sampleUser),
                viewModel.uiState.value
            )
        }

    @Test
    fun `loadProfile updates state to Error when repository fails`() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val repository = FakeProfileRepository(
                user = sampleUser,
                shouldFail = true
            )
            val viewModel = createViewModel(repository)

            // Act
            runCurrent()

            // Assert
            assertEquals(
                ProfileUiState.Error,
                viewModel.uiState.value
            )
        }

    @Test
    fun `loadProfile retries successfully after an error`() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val repository = FakeProfileRepository(
                user = sampleUser,
                shouldFail = true
            )
            val viewModel = createViewModel(repository)

            // First attempt
            runCurrent()

            assertEquals(
                ProfileUiState.Error,
                viewModel.uiState.value
            )

            // Act: retry
            repository.shouldFail = false
            viewModel.loadProfile()
            runCurrent()

            // Assert
            assertEquals(
                ProfileUiState.Success(sampleUser),
                viewModel.uiState.value
            )
        }
}