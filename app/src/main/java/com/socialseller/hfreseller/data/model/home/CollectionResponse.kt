package com.socialseller.hfreseller.data.model.home

data class CollectionResponse(
    val data: List<Collections>
)
data class Collections(
    val id : Int ,
    val name : String ,
    val thumbnail : Thumbnail?
)
