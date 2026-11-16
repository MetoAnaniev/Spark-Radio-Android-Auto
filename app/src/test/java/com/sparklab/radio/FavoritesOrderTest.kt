package com.sparklab.radio

import com.sparklab.radio.domain.model.Station
import com.sparklab.radio.domain.usecase.orderedFavorites
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoritesOrderTest {
    private fun station(id: String, order: Int, played: Long = 0, favorite: Boolean = true) =
        Station(id, id, "https://example.com/$id", isFavorite = favorite, sortOrder = order, lastPlayedAt = played)

    @Test fun `manual order overrides alphabetical catalog and recent playback`() {
        assertEquals(listOf("z", "a", "m"), orderedFavorites(listOf(
            station("a", 2, 999), station("m", 3, 2000), station("z", 1),
        )).map { it.id })
    }

    @Test fun `unarranged stations follow explicitly arranged stations`() {
        assertEquals(listOf("second", "first", "new"), orderedFavorites(listOf(
            station("new", 0, 9999), station("first", 2), station("second", 1),
        )).map { it.id })
    }

    @Test fun `non favorites are not restored from stale playback flags`() {
        assertEquals(listOf("kept"), orderedFavorites(listOf(
            station("removed", 1, favorite = false), station("kept", 2),
        )).map { it.id })
    }

    @Test fun `playing a manually arranged station does not change order`() {
        val original = listOf(station("a", 2), station("b", 1))
        val played = original.map { if (it.id == "a") it.copy(lastPlayedAt = 9999) else it }
        assertEquals(orderedFavorites(original).map { it.id }, orderedFavorites(played).map { it.id })
    }

    @Test fun `car and phone input order does not affect manual arrangement`() {
        val items = listOf(station("a", 3), station("b", 1), station("c", 2))
        assertEquals(orderedFavorites(items), orderedFavorites(items.reversed()))
    }
}
