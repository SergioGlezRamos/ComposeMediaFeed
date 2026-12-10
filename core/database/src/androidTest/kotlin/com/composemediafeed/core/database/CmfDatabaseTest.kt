package com.composemediafeed.core.database

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CmfDatabaseTest {
    private lateinit var db: CmfDatabase

    @Before
    fun setUp() = runTest {
        db = CmfDatabase.inMemory(InstrumentationRegistry.getInstrumentation().targetContext)
        db.creatorDao().insertAll(listOf(creator("a"), creator("b")))
        db.videoDao().insertAll(listOf(video("a1", "a", 1), video("b1", "b", 2)))
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun ordersVideosFromNewestToOldest() = runTest {
        assertEquals(listOf("b1", "a1"), db.videoDao().observeAll().first().map { it.video.id })
    }

    @Test
    fun followedFeedOnlyContainsFollowedCreators() = runTest {
        assertTrue(db.videoDao().observeFollowed().first().isEmpty())
        db.creatorDao().setFollowed("a", true)
        assertEquals(listOf("a1"), db.videoDao().observeFollowed().first().map { it.video.id })
    }

    @Test
    fun updatingACreatorKeepsItsVideos() = runTest {
        db.creatorDao().upsert(creator("a").copy(displayName = "Nuevo"))
        assertEquals("Nuevo", db.videoDao().observeByCreator("a").first().single().creator.displayName)
    }

    @Test
    fun commentCountFollowsOwnComments() = runTest {
        val dao = db.commentDao()
        dao.publish(comment(mine = true))
        assertEquals(6L, commentCount())
        dao.deleteOwnFrom("a1", dao.observe("a1").first().single().id)
        assertEquals(5L, commentCount())
    }

    @Test
    fun cannotDeleteSomeoneElsesComment() = runTest {
        val dao = db.commentDao()
        dao.insertAll(listOf(comment(mine = false)))
        dao.deleteOwnFrom("a1", dao.observe("a1").first().single().id)
        assertEquals(1, dao.observe("a1").first().size)
        assertEquals(5L, commentCount())
    }

    private suspend fun commentCount() = db.videoDao().observeByCreator("a").first().single().video.commentCount

    private fun creator(id: String) = CreatorEntity(id, "@$id", id, "", followers = 0, following = 0)

    private fun video(id: String, creatorId: String, publishedAt: Long) =
        VideoEntity(id, creatorId, "", "", "", null, baseLikes = 0, baseSaves = 0, commentCount = 5, publishedAt)

    private fun comment(mine: Boolean) =
        CommentEntity(videoId = "a1", authorName = "Yo", text = "Hola", baseLikes = 0, createdAt = 0, isMine = mine)
}
