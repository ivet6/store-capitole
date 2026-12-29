package com.ivetdev.store_mango.feature.profile.presentation

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.ivetdev.store_mango.R
import com.ivetdev.store_mango.feature.profile.domain.model.User
import com.ivetdev.store_mango.feature.profile.domain.repository.ProfileRepository
import com.ivetdev.store_mango.feature.profile.domain.usecase.GetUserProfileUseCase
import com.ivetdev.store_mango.ui.theme.StoremangoTheme
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented UI tests for ProfileScreen.
 */
class ProfileScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class FakeProfileRepository(
        private val user: User,
        private val loadingGate: CompletableDeferred<Unit>? = null,
        var exception: Exception? = null
    ) : ProfileRepository {

        override suspend fun getUserProfile(): User {
            loadingGate?.await()
            exception?.let { throw it }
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
        repository: ProfileRepository
    ): ProfileViewModel {
        return ProfileViewModel(
            getUserProfileUseCase = GetUserProfileUseCase(repository)
        )
    }

    private fun setProfileScreen(
        viewModel: ProfileViewModel,
        favoriteCount: Int = 5,
        onFavoritesClick: () -> Unit = {}
    ) {
        composeRule.setContent {
            StoremangoTheme {
                ProfileScreen(
                    viewModel = viewModel,
                    favoriteCount = favoriteCount,
                    onFavoritesClick = onFavoritesClick
                )
            }
        }
    }

    private fun getString(resourceId: Int): String {
        return InstrumentationRegistry
            .getInstrumentation()
            .targetContext
            .getString(resourceId)
    }

    @Test
    fun displaysLoadingState() {
        // Arrange
        val loadingGate = CompletableDeferred<Unit>()

        val repository = FakeProfileRepository(
            user = sampleUser,
            loadingGate = loadingGate
        )

        val viewModel = createViewModel(repository)

        // Act
        setProfileScreen(viewModel)

        composeRule.waitForIdle()

        // Assert
        composeRule.onNodeWithText(
            getString(R.string.common_loading)
        ).assertIsDisplayed()

        // Release pending request
        loadingGate.complete(Unit)
        composeRule.waitForIdle()
    }

    @Test
    fun displaysUserProfile() {
        // Arrange
        val viewModel = createViewModel(
            FakeProfileRepository(sampleUser)
        )

        // Act
        setProfileScreen(viewModel)
        composeRule.waitForIdle()

        // Assert
        composeRule.onNodeWithText("John Doe")
            .assertIsDisplayed()

        composeRule
            .onAllNodesWithText("test@example.com")
            .assertCountEquals(2)

        composeRule.onNodeWithText("johndoe")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Barcelona")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Carrer Major, 25")
            .assertIsDisplayed()

        composeRule.onNodeWithText("08001")
            .assertIsDisplayed()

        composeRule.onNodeWithText(
            getString(R.string.profile_favorites)
        ).assertIsDisplayed()

        composeRule.onNodeWithText("5")
            .assertIsDisplayed()
    }

    @Test
    fun displaysErrorStateWhenRepositoryFails() {
        // Arrange
        val repository = FakeProfileRepository(
            user = sampleUser,
            exception = RuntimeException("Repository error")
        )

        val viewModel = createViewModel(repository)

        // Act
        setProfileScreen(viewModel)
        composeRule.waitForIdle()

        // Assert
        composeRule.onNodeWithText(
            getString(R.string.profile_error)
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            getString(R.string.common_retry)
        ).assertIsDisplayed()
    }

    @Test
    fun retryLoadsProfileAfterError() {
        // Arrange
        val repository = FakeProfileRepository(
            user = sampleUser,
            exception = RuntimeException("Repository error")
        )

        val viewModel = createViewModel(repository)

        setProfileScreen(viewModel)
        composeRule.waitForIdle()

        // Confirm error
        composeRule.onNodeWithText(
            getString(R.string.profile_error)
        ).assertIsDisplayed()

        // Act: remove error and retry
        repository.exception = null

        composeRule.onNodeWithText(
            getString(R.string.common_retry)
        ).performClick()

        composeRule.waitForIdle()

        // Assert
        composeRule.onNodeWithText("John Doe")
            .assertIsDisplayed()

        composeRule.onNodeWithText(
            getString(R.string.profile_error)
        ).assertDoesNotExist()
    }

    @Test
    fun clickingFavoritesCardTriggersCallback() {
        // Arrange
        val viewModel = createViewModel(
            FakeProfileRepository(sampleUser)
        )

        var favoritesClicked = false

        setProfileScreen(
            viewModel = viewModel,
            favoriteCount = 5,
            onFavoritesClick = {
                favoritesClicked = true
            }
        )

        composeRule.waitForIdle()

        // Act
        composeRule.onNodeWithText(
            getString(R.string.profile_favorites)
        ).performClick()

        // Assert
        composeRule.runOnIdle {
            assertEquals(true, favoritesClicked)
        }
    }
}