package com.composemediafeed.feature.comments

import com.composemediafeed.core.model.Comment
import com.composemediafeed.core.testing.FakeCommentRepository
import com.composemediafeed.core.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CommentsViewModelTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    private val someoneElses = Comment(1, "waves", "Teo", "Hola", likes = 3, isLiked = false, isMine = false, createdAt = 0)
    private val repository = FakeCommentRepository(listOf(someoneElses))
    private val viewModel by lazy { CommentsViewModel("waves", repository) }

    @Test
    fun `ignora los comentarios en blanco`() {
        viewModel.send("   ")
        assertEquals(listOf(someoneElses), repository.comments.value)
    }

    @Test
    fun `recorta espacios y longitud`() {
        viewModel.send("  " + "a".repeat(MAX_COMMENT_LENGTH + 20))
        assertEquals("a".repeat(MAX_COMMENT_LENGTH), repository.comments.value.last().text)
    }

    @Test
    fun `solo borra comentarios propios`() {
        viewModel.send("Mío")
        viewModel.delete(someoneElses)
        viewModel.delete(repository.comments.value.last())
        assertEquals(listOf(someoneElses), repository.comments.value)
    }

    @Test
    fun `marca me gusta`() {
        viewModel.setLiked(someoneElses, true)
        assertTrue(repository.comments.value.single().isLiked)
    }
}
