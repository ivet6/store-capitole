package com.ivetdev.store_mango.feature.products.domain.usecase

import com.ivetdev.store_mango.feature.products.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveFavoriteIdsUseCaseTest {

    @Test
    fun `invoke returns favorite product ids`() = runTest {
        // Arrange
        val expectedIds = setOf(1, 2, 3)
        val repository = FakeFavoritesRepository(expectedIds)
        val useCase = ObserveFavoriteIdsUseCase(repository)

        // Act
        val result = useCase().first()

        // Assert
        assertEquals(expectedIds, result)
    }

    private class FakeFavoritesRepository(
        initialIds: Set<Int>
    ) : FavoritesRepository {

        private val favoriteIds = MutableStateFlow(initialIds)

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