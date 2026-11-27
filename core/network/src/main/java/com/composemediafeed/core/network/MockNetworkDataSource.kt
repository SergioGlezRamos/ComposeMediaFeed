package com.composemediafeed.core.network

import com.composemediafeed.core.network.model.NetworkArticle
import com.composemediafeed.core.network.model.NetworkReel
import com.composemediafeed.core.network.model.NetworkResult
import kotlinx.coroutines.delay

class MockNetworkDataSource : ComposeMediaFeedNetworkDataSource {

    private val mockArticles = listOf(
        NetworkArticle(
            id = "art-101",
            title = "Jetpack Compose Multiplatform en 2025: Estado del Arte",
            summary = "Descubre las últimas capacidades y optimizaciones de rendimiento al construir UI reactivas multiplataforma.",
            author = "Elena Rostova",
            imageUrl = "https://images.unsplash.com/photo-1555066931-4365d14bab8c",
            category = "Mobile Dev",
            publishedAt = "2025-02-20T10:30:00Z",
            likesCount = 1420,
            commentsCount = 89
        ),
        NetworkArticle(
            id = "art-102",
            title = "Modelos IA On-Device en Android con LiteRT y Gemini",
            summary = "Cómo integrar inferencia local ultra-rápida y respetuosa con la privacidad del usuario en tus aplicaciones.",
            author = "Carlos Mendoza",
            imageUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe",
            category = "Artificial Intelligence",
            publishedAt = "2025-02-19T14:15:00Z",
            likesCount = 2890,
            commentsCount = 164
        ),
        NetworkArticle(
            id = "art-103",
            title = "Arquitectura de Software Adaptativa para Pantallas Plegables",
            summary = "Patrones de diseño multi-panel y gestión de estados de ventana en teléfonos plegables y tablets.",
            author = "Sofia Chen",
            imageUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5",
            category = "Architecture",
            publishedAt = "2025-02-18T09:00:00Z",
            likesCount = 980,
            commentsCount = 42
        )
    )

    private val mockReels = listOf(
        NetworkReel(
            id = "reel-201",
            title = "Mastering Compose Canvas Animations 🎨",
            videoUrl = "https://sample-videos.com/video123/mp4/720/big_buck_bunny_720p_1mb.mp4",
            thumbnailUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f",
            creatorName = "Alex Developer",
            creatorAvatarUrl = "https://i.pravatar.cc/150?img=11",
            likesCount = 12450,
            sharesCount = 1890,
            durationSeconds = 45
        ),
        NetworkReel(
            id = "reel-202",
            title = "Kotlin Coroutines Flow vs SharedFlow in 60s ⚡",
            videoUrl = "https://sample-videos.com/video123/mp4/720/big_buck_bunny_720p_1mb.mp4",
            thumbnailUrl = "https://images.unsplash.com/photo-1517694712202-14dd9538aa97",
            creatorName = "Code Snippets",
            creatorAvatarUrl = "https://i.pravatar.cc/150?img=33",
            likesCount = 34100,
            sharesCount = 5400,
            durationSeconds = 58
        )
    )

    override suspend fun getFeedArticles(): NetworkResult<List<NetworkArticle>> {
        delay(800)
        return NetworkResult.Success(mockArticles)
    }

    override suspend fun getReels(): NetworkResult<List<NetworkReel>> {
        delay(800)
        return NetworkResult.Success(mockReels)
    }

    override suspend fun getArticleById(id: String): NetworkResult<NetworkArticle> {
        delay(800)
        val article = mockArticles.find { it.id == id }
        return if (article != null) {
            NetworkResult.Success(article)
        } else {
            NetworkResult.Error(code = 404, message = "Artículo no encontrado")
        }
    }
}
