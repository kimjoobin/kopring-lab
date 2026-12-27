package com.joobin.core.dto.response

data class ProductListResponse(
    val id: Long,
    val name: String,
    val price: Int,
    val imageUrl: String,
    val soldOut: Boolean,
)
