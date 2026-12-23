package com.composemediafeed.feature.creator

import app.cash.turbine.test
import com.composemediafeed.core.navigation.VideoListKey
import com.composemediafeed.core.testing.FakeCreatorRepository
import com.composemediafeed.core.testing.FakeSettingsRepository
import com.composemediafeed.core.testing.FakeVideoRepository
import com.composemediafeed.core.testing.MainDispatcherRule
import com.composemediafeed.core.testing.testCreator
import com.composemediafeed.core.testing.testVideo
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CreatorViewModelsTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    private val nora = testCreator("nora")
    private val creators = FakeCreatorRepository(listOf(nora, testCreator("teo")))
    private val videos = FakeVideoRepository(
        listOf(testVideo("a", nora, saved = true), testVideo("b", nora, saved = true), testVideo("c", testCreator("teo"))),
    )

    @Test
    fun `muestra solo los videos del creador y suma sus me gusta`() = runTest {
        val state = creatorViewModel("nora").state.first { it is CreatorUiState.Ready } as CreatorUiState.Ready
        assertEquals(listOf("a", "b"), state.videos.map { it.id })
        assertEquals(20L, state.totalLikes)
    }

    @Test
    fun `avisa si el creador no existe`() = runTest {
        assertEquals(CreatorUiState.NotFound, creatorViewModel("nadie").state.first { it != CreatorUiState.Loading })
    }

    @Test
    fun `seguir actualiza el creador`() = runTest {
        creatorViewModel("nora").setFollowed(true)
        assertTrue(creators.creators.value.first { it.id == "nora" }.isFollowed)
    }

    @Test
    fun `quitar de guardados no elimina el video de la lista abierta`() = runTest {
        val viewModel = VideoListViewModel(
            VideoListKey(VideoListKey.Source.SAVED, startVideoId = "a"), videos, FakeSettingsRepository(),
        )
        viewModel.state.test {
            var state = awaitItem()
            while (state == null) state = awaitItem()
            assertEquals(listOf("a", "b"), state.videos.map { it.id })
            viewModel.setSaved(state.videos.first(), false)
            val updated = awaitItem()!!
            assertEquals(listOf("a", "b"), updated.videos.map { it.id })
            assertFalse(updated.videos.first().isSaved)
        }
    }

    private fun creatorViewModel(id: String) = CreatorViewModel(id, creators, videos)
}
