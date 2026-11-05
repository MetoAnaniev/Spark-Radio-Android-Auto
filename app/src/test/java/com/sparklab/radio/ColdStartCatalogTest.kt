package com.sparklab.radio

import com.sparklab.radio.data.repository.RemoteStationSource
import com.sparklab.radio.data.remote.RemoteStationApi
import com.sparklab.radio.domain.model.Genre
import com.sparklab.radio.domain.model.Station
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ColdStartCatalogTest {
    private val saved = Station("rb_saved", "Saved radio", "https://example.com/live")

    private fun offlineApi(cached: List<Station>) = object : RemoteStationApi {
        override suspend fun getStations(genre: Genre?): List<Station> =
            error("Network must not be called during cached car browsing")
        override suspend fun cachedStations(): List<Station> = cached
        override suspend fun createStation(station: Station): Station = station
    }

    @Test
    fun `car cache read returns station without network refresh`() = runBlocking {
        val source = RemoteStationSource(offlineApi(listOf(saved)))
        assertEquals(listOf(saved), source.getCachedStations())
    }

    @Test
    fun `first launch without directory cache returns immediately`() = runBlocking {
        val source = RemoteStationSource(offlineApi(emptyList()))
        assertEquals(emptyList<Station>(), source.getCachedStations())
    }

    @Test
    fun `saved streams remain available after failed directory request`() = runBlocking {
        val source = RemoteStationSource(offlineApi(listOf(saved)))
        runCatching { source.getStations() }
        assertEquals(saved.streamUrl, source.getCachedStations().single().streamUrl)
    }
}
