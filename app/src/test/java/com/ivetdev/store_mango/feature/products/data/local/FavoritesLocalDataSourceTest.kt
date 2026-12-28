package com.ivetdev.store_mango.feature.products.data.local

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class FavoritesLocalDataSourceTest {

    @Test
    fun `toggleFavorite adds and removes product ids`() = runTest {
        // Arrange
        val file = File.createTempFile("favorites_test", ".preferences_pb")
        file.deleteOnExit()
        file.delete()

        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { file }
        )

        val localDataSource = FavoritesLocalDataSource(dataStore)

        // Initially there are no favorites.
        assertEquals(emptySet<Int>(), localDataSource.observeFavoriteIds().first())

        // Act: add two products.
        localDataSource.toggleFavorite(1)
        localDataSource.toggleFavorite(2)

        // Assert: both products are favorites.
        assertEquals(
            setOf(1, 2),
            localDataSource.observeFavoriteIds().first()
        )

        // Act: remove the first product.
        localDataSource.toggleFavorite(1)

        // Assert: only the second product remains.
        assertEquals(
            setOf(2),
            localDataSource.observeFavoriteIds().first()
        )
    }
}