package com.joobin.core.dto.response

import com.joobin.core.domain.ProductOption

data class ProductOptionResponse(
    val id: Long,
    val color: String,
    val size: String,
    val price: Int,
    val soldOut: Boolean,
) {
    companion object {
        fun from(productOption: ProductOption): ProductOptionResponse {
            return ProductOptionResponse(
                id = productOption.id!!,
                color = productOption.color,
                size = productOption.size,
                price = productOption.price,
                soldOut = productOption.quantity == 0
            )
        }
    }
}
