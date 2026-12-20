package com.composemediafeed.feature.profile

import com.composemediafeed.core.model.CURRENT_USER_ID
import com.composemediafeed.core.model.Session
import com.composemediafeed.core.testing.FakeCreatorRepository
import com.composemediafeed.core.testing.FakeSessionRepository
import com.composemediafeed.core.testing.FakeVideoRepository
import com.composemediafeed.core.testing.MainDispatcherRule
import com.composemediafeed.core.testing.testCreator
import com.composemediafeed.core.testing.testVideo
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProfileViewModelTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    private val me = testCreator(CURRENT_USER_ID)
    private val sessions = FakeSessionRepository(Session("Ana", "@ana"))
    private val viewModel by lazy {
        ProfileViewModel(
            sessions,
            FakeCreatorRepository(listOf(me, testCreator("nora", followed = true), testCreator("teo"))),
            FakeVideoRepository(listOf(testVideo("mio", me), testVideo("a", saved = true), testVideo("b", liked = true))),
        )
    }

    @Test
    fun `reparte los videos y cuenta los seguidos reales`() = runTest {
        val state = viewModel.state.first { it is ProfileUiState.Ready } as ProfileUiState.Ready
        assertEquals(listOf("mio"), state.published.map { it.id })
        assertEquals(listOf("a"), state.saved.map { it.id })
        assertEquals(listOf("b"), state.liked.map { it.id })
        assertEquals(1L to 10L, state.creator.following to state.receivedLikes)
    }

    @Test
    fun `sin sesion no muestra el perfil`() = runTest {
        sessions.session.value = null
        assertEquals(ProfileUiState.SignedOut, viewModel.state.first { it != ProfileUiState.Loading })
    }
}
