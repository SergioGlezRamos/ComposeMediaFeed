package com.composemediafeed.core.data.seed

import com.composemediafeed.core.database.CommentEntity
import com.composemediafeed.core.database.CreatorEntity
import com.composemediafeed.core.database.VideoEntity
import com.composemediafeed.core.model.CURRENT_USER_ID

private const val HOUR = 3_600_000L

/** Contenido de demostración. Los creadores son ficticios y los clips se generaron para este proyecto. */
internal object SeedData {
    val currentUser = CreatorEntity(CURRENT_USER_ID, "@invitado", "Invitado", "", followers = 0, following = 0)

    val creators = listOf(
        CreatorEntity("nora", "@noravidal", "Nora Vidal", "Animación con ondas y ruido.", 48_200, 212),
        CreatorEntity("teo", "@teo.mueve", "Teo Arranz", "Un bucle corto cada semana.", 9_340, 87),
        CreatorEntity("ines", "@inescodifica", "Inés Robledo", "Dibujo con código y papel.", 125_900, 340),
        CreatorEntity("bruno", "@brunonocturno", "Bruno Salas", "Ciudades que no existen.", 1_870, 95),
        CreatorEntity("maia", "@maia.color", "Maia Etxeberria", "Paletas, luz y paciencia.", 67_450, 151),
    )

    fun videos(now: Long): List<VideoEntity> {
        fun video(
            clip: String, creatorId: String, caption: String, sound: String,
            likes: Long, saves: Long, hoursAgo: Long,
        ) = VideoEntity(
            id = clip,
            creatorId = creatorId,
            caption = caption,
            soundTitle = sound,
            mediaUri = "asset:///videos/$clip.mp4",
            posterUri = "file:///android_asset/posters/$clip.webp",
            baseLikes = likes,
            baseSaves = saves,
            commentCount = comments(now).count { it.videoId == clip }.toLong(),
            publishedAt = now - hoursAgo * HOUR,
        )
        return listOf(
            video("waves", "nora", "Cinco ondas desfasadas. Nada más. #bucle #ondas", "Marea baja", 12_480, 930, 3),
            video("orbits", "teo", "¿Cuánto tardan en volver a alinearse? #orbitas", "Giro lento", 2_310, 188, 7),
            video("sunset", "maia", "El mismo atardecer con otra paleta. #color #luz", "Última hora", 41_700, 5_120, 12),
            video("city", "bruno", "Alguien sigue despierto en el cuarto piso. #ciudad", "Turno de noche", 864, 73, 20),
            video("grid", "ines", "Una cuadrícula y un solo seno. #codigocreativo", "Pulso", 98_300, 14_600, 28),
            video("bubbles", "maia", "Para mirar sin pensar en nada. #calma", "Burbujas", 7_905, 640, 49),
            video("rain", "bruno", "Lluvia en ángulo, versión tres. #noche", "Tejado de chapa", 3_120, 255, 75),
            video("spiral", "ines", "137,5 grados y un poco de paciencia. #espiral", "Ángulo áureo", 56_040, 8_210, 120),
        )
    }

    fun comments(now: Long): List<CommentEntity> {
        fun comment(videoId: String, author: String, text: String, likes: Long, hoursAgo: Long) =
            CommentEntity(videoId = videoId, authorName = author, text = text, baseLikes = likes, createdAt = now - hoursAgo * HOUR)
        return listOf(
            comment("waves", "Teo Arranz", "La tercera onda es la que lo cambia todo.", 41, 1),
            comment("waves", "Lucía Peña", "Lo tengo de fondo mientras trabajo.", 18, 2),
            comment("waves", "Iker Soto", "¿Usas la misma frecuencia en todas?", 6, 2),
            comment("orbits", "Inés Robledo", "He contado 42 segundos.", 29, 4),
            comment("orbits", "Maia Etxeberria", "El amarillo queda perfecto ahí.", 12, 5),
            comment("sunset", "Nora Vidal", "Me quedo con esta paleta.", 87, 9),
            comment("sunset", "Pau Ferrer", "Parece el camino a casa de mis abuelos.", 133, 10),
            comment("city", "Lucía Peña", "El del cuarto piso soy yo.", 54, 15),
            comment("grid", "Teo Arranz", "Un solo seno y mira lo que sale.", 210, 22),
            comment("grid", "Iker Soto", "¿Compartes el código?", 95, 25),
            comment("bubbles", "Pau Ferrer", "Funciona. No he pensado en nada.", 33, 40),
            comment("rain", "Nora Vidal", "La versión dos tenía más viento.", 9, 60),
            comment("spiral", "Bruno Salas", "Esto está en todos los girasoles.", 71, 100),
        )
    }
}
