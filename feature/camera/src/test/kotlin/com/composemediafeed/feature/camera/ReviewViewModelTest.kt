package com.composemediafeed.feature.camera

import com.composemediafeed.core.model.Session
import com.composemediafeed.core.testing.FakeSessionRepository
import com.composemediafeed.core.testing.FakeVideoRepository
import com.composemediafeed.core.testing.MainDispatcherRule
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ReviewViewModelTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    private val clip = File("clip.mp4")
    private val storage = FakeClipStorage()
    private val videos = FakeVideoRepository()
    private val sessions = FakeSessionRepository(Session("Ana", "@ana"))
    private val viewModel by lazy { ReviewViewModel(storage, videos, sessions).apply { onRecorded(clip) } }

    @Test
    fun `publica el clip con su poster`() {
        viewModel.setCaption("Hola")
        viewModel.publish()
        val published = videos.videos.value.single()
        assertEquals(listOf("uri:clip.mp4", "poster", "Hola"), listOf(published.mediaUri, published.posterUri, published.caption))
        assertEquals(ReviewUiState.Outcome.PUBLISHED, viewModel.state.value.outcome)
        assertTrue(storage.deleted.isEmpty())
    }

    @Test
    fun `sin sesion conserva el clip y pide iniciarla`() {
        sessions.session.value = null
        viewModel.setCaption("Hola")
        viewModel.publish()
        assertTrue(videos.videos.value.isEmpty())
        val state = viewModel.state.value
        assertEquals(Triple(clip, "Hola", ReviewUiState.Outcome.NEEDS_SIGN_IN), Triple(state.clip, state.caption, state.outcome))
    }

    @Test
    fun `descartar borra el archivo`() {
        viewModel.discard()
        assertEquals(listOf(clip), storage.deleted)
        assertNull(viewModel.state.value.clip)
    }

    @Test
    fun `formatea la duracion`() = assertEquals(listOf("0:00", "0:09", "1:00"), listOf(0L, 9_900L, 60_000L).map(::formatDuration))

    private class FakeClipStorage : ClipStorage {
        val deleted = mutableListOf<File>()
        override fun newClip() = File("clip.mp4")
        override fun uriOf(clip: File) = "uri:${clip.name}"
        override suspend fun createPoster(clip: File) = "poster"
        override suspend fun delete(clip: File) { deleted += clip }
    }
}
