package com.composemediafeed.feature.feed

import app.cash.turbine.test
import com.composemediafeed.core.model.Settings
import com.composemediafeed.core.testing.FakeSettingsRepository
import com.composemediafeed.core.testing.FakeVideoRepository
import com.composemediafeed.core.testing.MainDispatcherRule
import com.composemediafeed.core.testing.testCreator
import com.composemediafeed.core.testing.testVideo
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FeedViewModelTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    private val followed = testVideo("a", testCreator("ana", followed = true))
    private val other = testVideo("b", testCreator("bea"))
    private val viewModel by lazy {
        FeedViewModel(
            FakeVideoRepository(listOf(followed, other)),
            FakeSettingsRepository(Settings(autoplay = false, startMuted = true)),
        )
    }

    @Test
    fun `separa los dos feeds y aplica los ajustes`() = runTest {
        viewModel.state.test {
            assertEquals(FeedUiState.Ready(listOf(followed, other), listOf(followed), autoplay = false, muted = true), awaitReady())
        }
    }

    @Test
    fun `dar me gusta y guardar actualiza el video`() = runTest {
        viewModel.state.test {
            awaitReady()
            viewModel.setLiked(other, true)
            assertTrue(awaitReady().forYou.last().isLiked)
            viewModel.setSaved(other, true)
            assertTrue(awaitReady().forYou.last().isSaved)
        }
    }

    private suspend fun app.cash.turbine.ReceiveTurbine<FeedUiState>.awaitReady(): FeedUiState.Ready {
        var item = awaitItem()
        while (item !is FeedUiState.Ready) item = awaitItem()
        return item
    }
}
