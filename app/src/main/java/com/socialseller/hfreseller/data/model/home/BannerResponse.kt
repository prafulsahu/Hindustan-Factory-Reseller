package com.socialseller.hfreseller.data.model.home

data class BannerResponse(
    val data: List<Banner>
)

data class Banner(
    val id: Int,
    val action: String,
    val type: String,
    val data: String,
    val createdAt: String,
    val updatedAt: String,
    val MobileThumbnailId: Int,
    val DesktopThumbnailId: Int,
    val mobile_thumbnail: Thumbnails?,
    val desktop_thumbnail: Thumbnails?
)

data class Thumbnails(
    val id: Int,
    val url: String?
)


