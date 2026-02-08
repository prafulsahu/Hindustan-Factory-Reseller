package com.socialseller.hfreseller.data.model.courses

data class VideoResponse(
    val data: List<Video>
)

data class VideoItem(
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val videoUrl: String
)

data class Video(
    val id: Int,
    val name: String,
    val video_url: String,
    val description: String,
    val createdAt: String,
    val updatedAt: String,
    val ThumbnailId: Int,
    val thumbnail: Thumbnail
)

data class Thumbnail(
    val id: Int,
    val name: String,
    val path: String?,         // nullable
    val url: String,
    val width: Int?,           // nullable
    val height: Int?,          // nullable
    val size: Double?,         // nullable
    val formats: Any?,         // or define more specific format if known
    val createdAt: String,
    val updatedAt: String
)


