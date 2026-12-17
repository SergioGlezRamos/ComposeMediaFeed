package com.composemediafeed.core.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.composemediafeed.core.data.seed.Seeder
import com.composemediafeed.core.database.CmfDatabase
import com.composemediafeed.core.model.CURRENT_USER_ID
import com.composemediafeed.core.model.Session
import com.composemediafeed.core.model.ThemeMode
import java.io.File
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalRepositoriesTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val db = CmfDatabase.inMemory(context)
    private val storeFile = File(context.cacheDir, "${UUID.randomUUID()}.preferences_pb")
    private val store = PreferenceDataStoreFactory.create { storeFile }
    private val seeder = Seeder(db.videoDao(), db.creatorDao(), db.commentDao())
    private val videos = LocalVideoRepository(db.videoDao(), seeder)
    private val creators = LocalCreatorRepository(db.creatorDao(), seeder)
    private val comments = LocalCommentRepository(db.commentDao(), db.creatorDao(), seeder)
    private val sessions = LocalSessionRepository(store, db.creatorDao())

    @After
    fun tearDown() {
        db.close()
        storeFile.delete()
    }

    @Test
    fun seedsContentOnlyOnce() = runTest {
        val first = videos.forYou().first()
        Seeder(db.videoDao(), db.creatorDao(), db.commentDao()).ensureSeeded()
        assertTrue(first.isNotEmpty())
        assertEquals(first, videos.forYou().first())
    }

    @Test
    fun seededCommentCountsMatchTheirComments() = runTest {
        videos.forYou().first().forEach { video ->
            assertEquals(video.id, video.comments, comments.comments(video.id).first().size.toLong())
        }
    }

    @Test
    fun likingAddsExactlyOne() = runTest {
        val before = videos.forYou().first().first()
        repeat(2) { videos.setLiked(before.id, true) }
        assertEquals(before.likes + 1, videos.liked().first().single().likes)
        videos.setLiked(before.id, false)
        assertEquals(before.likes, videos.forYou().first().first().likes)
    }

    @Test
    fun followingFeedReactsToFollows() = runTest {
        assertTrue(videos.following().first().isEmpty())
        creators.setFollowed("nora", true)
        assertTrue(videos.following().first().all { it.creator.id == "nora" })
    }

    @Test
    fun publishedVideoAppearsInOwnProfile() = runTest {
        videos.publish("file:///clip.mp4", null, "  Prueba ")
        assertEquals("Prueba", videos.byCreator(CURRENT_USER_ID).first().single().caption)
    }

    @Test
    fun signingInRenamesOwnProfileAndKeepsVideos() = runTest {
        videos.publish("file:///clip.mp4", null, "Mío")
        sessions.signIn(Session("Ada", "@ada"))
        comments.add("waves", "Hola")
        assertEquals("Ada", creators.creator(CURRENT_USER_ID).first()?.displayName)
        assertEquals("Ada", comments.comments("waves").first().first().authorName)
        assertEquals(1, videos.byCreator(CURRENT_USER_ID).first().size)
        sessions.signOut()
        assertNull(sessions.session.first())
    }

    @Test
    fun settingsArePersisted() = runTest {
        val settings = LocalSettingsRepository(store)
        settings.setThemeMode(ThemeMode.LIGHT)
        settings.setAutoplay(false)
        val saved = settings.settings.first()
        assertEquals(ThemeMode.LIGHT to false, saved.themeMode to saved.autoplay)
    }
}
