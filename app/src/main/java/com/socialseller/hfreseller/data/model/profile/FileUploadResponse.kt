package com.socialseller.hfreseller.data.model.profile

data class FileUploadResponse(
    val id: Int,
    val name: String,
    val url: String,
    val updatedAt: String,
    val createdAt: String,
    val path: String?,
    val width: Int?,
    val height: Int?,
    val size: Double?,
    val formats: String?
)
