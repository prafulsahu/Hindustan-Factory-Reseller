package com.socialseller.hfreseller.data.model.user

data class UpdateUserRequest(
    var name: String?,
    var email: String?,
    var phone: String?,
    var AvatarId: Int?
)
