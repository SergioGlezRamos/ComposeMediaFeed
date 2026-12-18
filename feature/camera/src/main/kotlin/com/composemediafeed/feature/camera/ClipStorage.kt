package com.composemediafeed.feature.camera

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Archivos de los vídeos grabados, en el almacenamiento privado de la app. */
interface ClipStorage {
    fun newClip(): File
    fun uriOf(clip: File): String

    /** Guarda el primer fotograma como póster. Devuelve `null` si no se puede leer el vídeo. */
    suspend fun createPoster(clip: File): String?
    suspend fun delete(clip: File)
}

internal class PrivateClipStorage @Inject constructor(@ApplicationContext private val context: Context) : ClipStorage {
    override fun newClip(): File =
        File(File(context.filesDir, "clips").apply { mkdirs() }, "${UUID.randomUUID()}.mp4")

    override fun uriOf(clip: File): String = Uri.fromFile(clip).toString()

    override suspend fun createPoster(clip: File): String? = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(clip.path)
            val frame = retriever.posterFrame() ?: return@withContext null
            val poster = File(clip.parentFile, "${clip.nameWithoutExtension}.jpg")
            poster.outputStream().use { frame.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            uriOf(poster)
        } catch (_: RuntimeException) {
            // MediaMetadataRetriever lanza excepciones genéricas con archivos dañados.
            null
        } finally {
            retriever.release()
        }
    }

    override suspend fun delete(clip: File) {
        withContext(Dispatchers.IO) { clip.delete() }
    }

    private fun MediaMetadataRetriever.posterFrame(): Bitmap? {
        val option = MediaMetadataRetriever.OPTION_CLOSEST_SYNC
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            getScaledFrameAtTime(0, option, POSTER_SIZE, POSTER_SIZE)
        } else {
            getFrameAtTime(0, option)
        }
    }

    private companion object {
        const val POSTER_SIZE = 720
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class CameraModule {
    @Binds abstract fun clipStorage(impl: PrivateClipStorage): ClipStorage
}
