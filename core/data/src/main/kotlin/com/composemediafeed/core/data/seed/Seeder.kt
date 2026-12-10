package com.composemediafeed.core.data.seed

import com.composemediafeed.core.database.CommentDao
import com.composemediafeed.core.database.CreatorDao
import com.composemediafeed.core.database.VideoDao
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Rellena la base de datos la primera vez que alguien pide datos. */
@Singleton
class Seeder @Inject constructor(
    private val videoDao: VideoDao,
    private val creatorDao: CreatorDao,
    private val commentDao: CommentDao,
) {
    private val mutex = Mutex()
    private var done = false

    suspend fun ensureSeeded() = mutex.withLock {
        if (done) return@withLock
        // Va siempre: IGNORE respeta el perfil que ya exista.
        creatorDao.insertAll(SeedData.creators + SeedData.currentUser)
        if (videoDao.count() == 0) {
            val now = System.currentTimeMillis()
            videoDao.insertAll(SeedData.videos(now))
            commentDao.insertAll(SeedData.comments(now))
        }
        done = true
    }
}
