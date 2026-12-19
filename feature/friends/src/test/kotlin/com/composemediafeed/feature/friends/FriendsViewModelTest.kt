package com.composemediafeed.feature.friends

import com.composemediafeed.core.testing.FakeCreatorRepository
import com.composemediafeed.core.testing.MainDispatcherRule
import com.composemediafeed.core.testing.testCreator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FriendsViewModelTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    private val ines = testCreator("inescodifica", name = "Inés Robledo")
    private val teo = testCreator("teo", name = "Teo Arranz")
    private val repository = FakeCreatorRepository(listOf(ines, teo))
    private val viewModel by lazy { FriendsViewModel(repository) }

    @Test
    fun `busca sin tildes ni mayusculas en nombre y usuario`() {
        listOf("ines", "INÉS", "robl", "@inesco", "  ines ").forEach { assertTrue(it, ines.matches(it)) }
        assertFalse(teo.matches("ines"))
        assertTrue(teo.matches(""))
    }

    @Test
    fun `filtra la lista`() = runTest {
        viewModel.setQuery("teo")
        assertEquals(listOf(teo), viewModel.state.first { it.creators != null && it.query == "teo" }.creators)
    }

    @Test
    fun `seguir y dejar de seguir`() {
        viewModel.setFollowed(teo, true)
        assertTrue(repository.creators.value.last().isFollowed)
        viewModel.setFollowed(teo, false)
        assertFalse(repository.creators.value.last().isFollowed)
    }
}
