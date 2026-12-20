package com.composemediafeed.feature.settings

import com.composemediafeed.core.model.Session
import com.composemediafeed.core.model.Settings
import com.composemediafeed.core.model.ThemeMode
import com.composemediafeed.core.testing.FakeSessionRepository
import com.composemediafeed.core.testing.FakeSettingsRepository
import com.composemediafeed.core.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    private val settings = FakeSettingsRepository()
    private val sessions = FakeSessionRepository(Session("Ana", "@ana"))
    private val viewModel by lazy { SettingsViewModel(settings, sessions) }

    @Test
    fun `guarda cada ajuste`() {
        viewModel.setThemeMode(ThemeMode.DARK)
        viewModel.setAutoplay(false)
        viewModel.setStartMuted(true)
        assertEquals(Settings(ThemeMode.DARK, autoplay = false, startMuted = true), settings.settings.value)
    }

    @Test
    fun `cierra la sesion`() {
        viewModel.signOut()
        assertNull(sessions.session.value)
    }
}
