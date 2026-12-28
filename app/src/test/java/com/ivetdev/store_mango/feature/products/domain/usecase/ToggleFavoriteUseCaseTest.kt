package com.ivetdev.store_mango.feature.products.domain.usecase

import com.ivetdev.store_mango.feature.products.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ToggleFavoriteUseCaseTest {

    @Test
    fun `invoke adds product to favorites`() = runTest {
        // Arrange
        val repository = FakeFavoritesRepository()
        val useCase = ToggleFavoriteUseCase(repository)

        // Act
        useCase(1)

        // Assert
        assertEquals(setOf(1), repository.favoriteIds.value)
    }

    @Test
    fun `invoke removes product from favorites`() = runTest {
        // Arrange
        val repository = FakeFavoritesRepository(setOf(1, 2))
        val useCase = ToggleFavoriteUseCase(repository)

        // Act
        useCase(1)

        // Assert
        assertEquals(setOf(2), repository.favoriteIds.value)
    }

    private class FakeFavoritesRepository(
        initialIds: Set<Int> = emptySet()
    ) : FavoritesRepository {

        val favoriteIds = MutableStateFlow(initialIds)

        override fun observeFavoriteIds(): Flow<Set<Int>> = favoriteIds

        override suspend fun toggleFavorite(productId: Int) {
            val currentIds = favoriteIds.value.toMutableSet()

            if (productId in currentIds) {
                currentIds.remove(productId)
            } else {
                currentIds.add(productId)
            }

            favoriteIds.value = currentIds
        }
    }
}